import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import type { PropsWithChildren } from 'react'
import { Navigate, useLocation } from 'react-router-dom'
import type { Agency, Agent } from '../types'
import { mapAgency, mapAgent, supabase } from '../lib/supabase'

export interface AuthUser extends Agent {
  agency: Agency | null
}

interface AuthContextValue {
  user: AuthUser | null
  loading: boolean
  login: (email: string, password: string) => Promise<void>
  signup: (input: {
    agencyName: string
    agencyEmail: string
    agencyPhone: string
    ownerName: string
    ownerEmail: string
    password: string
  }) => Promise<{ requiresEmailConfirmation: boolean }>
  logout: () => Promise<void>
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined)

function getErrorMessage(error: unknown, fallback: string) {
  if (error instanceof Error && error.message) {
    return error.message
  }

  if (typeof error === 'object' && error !== null) {
    const maybeMessage = 'message' in error ? error.message : undefined
    if (typeof maybeMessage === 'string' && maybeMessage) {
      return maybeMessage
    }
  }

  return fallback
}

async function fetchAgencyById(agencyId: string) {
  const { data, error } = await supabase.from('agencies').select('*').eq('id', agencyId).maybeSingle()

  if (error) {
    throw error
  }

  return data ? mapAgency(data) : null
}

async function fetchAgentProfile(userId: string) {
  const { data, error } = await supabase.from('agents').select('*').eq('id', userId).maybeSingle()

  if (error) {
    throw error
  }

  if (!data) {
    return null
  }

  const agent = mapAgent(data)
  const agency = agent.agencyId ? await fetchAgencyById(agent.agencyId) : null
  return { ...agent, agency }
}

function getSubscriptionExpiry() {
  const nextYear = new Date()
  nextYear.setFullYear(nextYear.getFullYear() + 1)
  return nextYear.toISOString()
}

export function AuthProvider({ children }: PropsWithChildren) {
  const [user, setUser] = useState<AuthUser | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    let mounted = true

    const syncUser = async () => {
      try {
        const {
          data: { session },
        } = await supabase.auth.getSession()

        const sessionUser = session?.user
        const currentUser = sessionUser ? await fetchAgentProfile(sessionUser.id) : null
        if (mounted) {
          setUser(currentUser)
        }
      } finally {
        if (mounted) {
          setLoading(false)
        }
      }
    }

    void syncUser()

    const {
      data: { subscription },
    } = supabase.auth.onAuthStateChange((_event, session) => {
      void (async () => {
        const sessionUser = session?.user
        const nextUser = sessionUser ? await fetchAgentProfile(sessionUser.id) : null
        if (mounted) {
          setUser(nextUser)
          setLoading(false)
        }
      })()
    })

    return () => {
      mounted = false
      subscription.unsubscribe()
    }
  }, [])

  const login = useCallback(async (email: string, password: string) => {
    setLoading(true)
    try {
      const {
        data: { user: sessionUser },
        error,
      } = await supabase.auth.signInWithPassword({ email, password })

      if (error) {
        throw error
      }

      if (!sessionUser) {
        throw new Error('Unable to load authenticated user')
      }

      const nextUser = await fetchAgentProfile(sessionUser.id)
      if (!nextUser) {
        throw new Error('No agent profile found for this account')
      }

      setUser(nextUser)
    } finally {
      setLoading(false)
    }
  }, [])

  const signup = useCallback(
    async (input: {
      agencyName: string
      agencyEmail: string
      agencyPhone: string
      ownerName: string
      ownerEmail: string
      password: string
    }) => {
      setLoading(true)
      let createdUserId: string | null = null
      try {
        const {
          data: { user: authUser, session },
          error: signupError,
        } = await supabase.auth.signUp({
          email: input.ownerEmail,
          password: input.password,
          options: {
            data: {
              name: input.ownerName,
            },
          },
        })

        if (signupError) {
          throw signupError
        }

        if (!authUser) {
          throw new Error('Unable to create authentication account')
        }

        createdUserId = authUser.id

        const { data: agencyRow, error: agencyError } = await supabase
          .from('agencies')
          .insert({
            name: input.agencyName,
            email: input.agencyEmail,
            phone: input.agencyPhone,
            subscription_status: 'trial',
            subscription_tier: 'free',
            subscription_expiry: getSubscriptionExpiry(),
          })
          .select()
          .single()

        if (agencyError) {
          throw agencyError
        }

        const agency = mapAgency(agencyRow)

        const { error: agentError } = await supabase.from('agents').insert({
          id: authUser.id,
          agency_id: agency.id,
          name: input.ownerName,
          email: input.ownerEmail,
          role: 'owner',
          is_active: true,
          last_login: session ? new Date().toISOString() : null,
        })

        if (agentError) {
          throw agentError
        }

        if (session) {
          const nextUser = await fetchAgentProfile(authUser.id)
          if (!nextUser) {
            throw new Error('Account created, but the owner profile could not be loaded')
          }
          setUser(nextUser)
        } else {
          setUser(null)
        }

        return {
          requiresEmailConfirmation: !session,
        }
      } catch (error) {
        if (createdUserId) {
          await supabase.auth.signOut()
        }

        throw new Error(getErrorMessage(error, 'Unable to create your account'))
      } finally {
        setLoading(false)
      }
    },
    []
  )

  const logout = useCallback(async () => {
    setLoading(true)
    try {
      const { error } = await supabase.auth.signOut()
      if (error) {
        throw error
      }
      setUser(null)
    } finally {
      setLoading(false)
    }
  }, [])

  const value = useMemo(
    () => ({
      user,
      loading,
      login,
      signup,
      logout,
    }),
    [user, loading, login, signup, logout]
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider')
  }
  return context
}

export function ProtectedRoute({ children }: PropsWithChildren) {
  const { user, loading } = useAuth()
  const location = useLocation()

  if (loading) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-slate-50">
        <div className="rounded-2xl bg-white px-6 py-4 text-sm font-medium text-slate-600 shadow-card">
          Loading UmrahCalc Admin...
        </div>
      </div>
    )
  }

  if (!user) {
    return <Navigate to="/login" replace state={{ from: location }} />
  }

  return <>{children}</>
}
