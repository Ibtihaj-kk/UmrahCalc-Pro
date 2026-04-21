import { useEffect, useMemo, useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { format, parseISO } from 'date-fns'
import { Pencil, Plus, Trash2, X } from 'lucide-react'
import type { Agent, AgentRole } from '../types'
import { useAuth } from '../contexts/AuthContext'
import { mapAgent, supabase } from '../lib/supabase'

const agentSchema = z.object({
  name: z.string().min(2, 'Name is required'),
  email: z.string().email('Enter a valid email'),
  role: z.enum(['OWNER', 'AGENT']),
})

type AgentFormValues = z.infer<typeof agentSchema>

const initialValues: AgentFormValues = {
  name: '',
  email: '',
  role: 'AGENT',
}

function AgentModal({
  agent,
  onClose,
  onSave,
  isPending,
}: {
  agent: Agent | null
  onClose: () => void
  onSave: (values: AgentFormValues) => Promise<void>
  isPending: boolean
}) {
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<AgentFormValues>({
    resolver: zodResolver(agentSchema),
    defaultValues: initialValues,
  })

  useEffect(() => {
    reset(
      agent
        ? {
            name: agent.name,
            email: agent.email,
            role: agent.role as AgentRole,
          }
        : initialValues
    )
  }, [agent, reset])

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/50 px-4">
      <div className="w-full max-w-lg rounded-3xl bg-white p-6 shadow-2xl">
        <div className="mb-6 flex items-center justify-between">
          <div>
            <h3 className="text-xl font-semibold text-slate-900">{agent ? 'Edit Agent' : 'Add Agent'}</h3>
            <p className="mt-1 text-sm text-slate-500">Manage agency staff access for the admin dashboard.</p>
          </div>
          <button type="button" onClick={onClose} className="rounded-full p-2 text-slate-500 hover:bg-slate-100">
            <X className="h-5 w-5" />
          </button>
        </div>

        <form className="space-y-5" onSubmit={handleSubmit(onSave)}>
          <div>
            <label className="mb-2 block text-sm font-medium text-slate-700">Name</label>
            <input
              {...register('name')}
              className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
            />
            {errors.name ? <p className="mt-2 text-sm text-rose-600">{errors.name.message}</p> : null}
          </div>

          <div>
            <label className="mb-2 block text-sm font-medium text-slate-700">Email</label>
            <input
              type="email"
              {...register('email')}
              className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
            />
            {errors.email ? <p className="mt-2 text-sm text-rose-600">{errors.email.message}</p> : null}
          </div>

          <div>
            <label className="mb-2 block text-sm font-medium text-slate-700">Role</label>
            <select
              {...register('role')}
              className="w-full rounded-xl border border-slate-200 px-4 py-3 text-sm outline-none focus:border-primary-500 focus:ring-4 focus:ring-primary-100"
            >
              <option value="OWNER">Owner</option>
              <option value="AGENT">Agent</option>
            </select>
          </div>

          <div className="flex justify-end gap-3">
            <button
              type="button"
              onClick={onClose}
              className="rounded-xl border border-slate-200 px-4 py-3 text-sm font-medium text-slate-700 transition hover:bg-slate-50"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isPending}
              className="rounded-xl bg-primary-700 px-4 py-3 text-sm font-semibold text-white transition hover:bg-primary-800 disabled:cursor-not-allowed disabled:opacity-70"
            >
              {isPending ? 'Saving...' : 'Save Agent'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default function Agents() {
  const { user } = useAuth()
  const [isOpen, setIsOpen] = useState(false)
  const [editingAgent, setEditingAgent] = useState<Agent | null>(null)
  const queryClient = useQueryClient()
  const agencyId = user?.agencyId

  const agentsQuery = useQuery({
    queryKey: ['agents', agencyId],
    enabled: Boolean(agencyId),
    queryFn: async () => {
      const { data, error } = await supabase.from('agents').select('*').eq('agency_id', agencyId)

      if (error) {
        throw error
      }

      return (data ?? []).map(mapAgent)
    },
  })

  const addMutation = useMutation({
    mutationFn: async (values: AgentFormValues) => {
      const { data, error } = await supabase
        .from('agents')
        .insert({
          agency_id: agencyId,
          name: values.name,
          email: values.email,
          role: values.role,
          is_active: true,
        })
        .select()
        .single()

      if (error) {
        throw error
      }

      return mapAgent(data)
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['agents', agencyId] })
      setIsOpen(false)
      setEditingAgent(null)
    },
  })

  const updateMutation = useMutation({
    mutationFn: async ({ id, values }: { id: string; values: AgentFormValues }) => {
      const { data, error } = await supabase
        .from('agents')
        .update({
          name: values.name,
          email: values.email,
          role: values.role,
        })
        .eq('id', id)
        .select()
        .single()

      if (error) {
        throw error
      }

      return mapAgent(data)
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['agents', agencyId] })
      setIsOpen(false)
      setEditingAgent(null)
    },
  })

  const deleteMutation = useMutation({
    mutationFn: async (id: string) => {
      const { error } = await supabase.from('agents').delete().eq('id', id)

      if (error) {
        throw error
      }
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['agents', agencyId] })
    },
  })

  const sortedAgents = useMemo(
    () => [...(agentsQuery.data ?? [])].sort((a, b) => a.role.localeCompare(b.role) || a.name.localeCompare(b.name)),
    [agentsQuery.data]
  )

  const handleSave = async (values: AgentFormValues) => {
    if (editingAgent) {
      await updateMutation.mutateAsync({ id: editingAgent.id, values })
      return
    }
    await addMutation.mutateAsync(values)
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-4 rounded-3xl border border-slate-200 bg-white p-6 shadow-card sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h2 className="text-2xl font-bold text-slate-900">Agents</h2>
          <p className="mt-1 text-sm text-slate-500">Add, edit, and remove staff accounts for your agency.</p>
        </div>
        <button
          type="button"
          onClick={() => {
            setEditingAgent(null)
            setIsOpen(true)
          }}
          className="inline-flex items-center justify-center gap-2 rounded-xl bg-primary-700 px-4 py-3 text-sm font-semibold text-white transition hover:bg-primary-800"
        >
          <Plus className="h-4 w-4" />
          Add Agent
        </button>
      </div>

      <div className="overflow-hidden rounded-3xl border border-slate-200 bg-white shadow-card">
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-slate-200">
            <thead className="bg-slate-50">
              <tr>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">Name</th>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">Email</th>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">Role</th>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">Last Login</th>
                <th className="px-6 py-4 text-left text-xs font-semibold uppercase tracking-wider text-slate-500">Status</th>
                <th className="px-6 py-4 text-right text-xs font-semibold uppercase tracking-wider text-slate-500">Actions</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {sortedAgents.map((agent) => (
                <tr key={agent.id} className="hover:bg-slate-50">
                  <td className="px-6 py-4 text-sm font-medium text-slate-900">{agent.name}</td>
                  <td className="px-6 py-4 text-sm text-slate-600">{agent.email}</td>
                  <td className="px-6 py-4">
                    <span
                      className={[
                        'inline-flex rounded-full px-3 py-1 text-xs font-semibold',
                        agent.role === 'OWNER' ? 'bg-amber-100 text-amber-700' : 'bg-slate-200 text-slate-700',
                      ].join(' ')}
                    >
                      {agent.role === 'OWNER' ? 'Owner' : 'Agent'}
                    </span>
                  </td>
                  <td className="px-6 py-4 text-sm text-slate-600">
                    {agent.lastLogin ? format(parseISO(agent.lastLogin), 'dd MMM yyyy, hh:mm a') : 'Never'}
                  </td>
                  <td className="px-6 py-4">
                    <span
                      className={[
                        'inline-flex rounded-full px-3 py-1 text-xs font-semibold',
                        agent.isActive ? 'bg-emerald-100 text-emerald-700' : 'bg-slate-200 text-slate-700',
                      ].join(' ')}
                    >
                      {agent.isActive ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                  <td className="px-6 py-4">
                    <div className="flex justify-end gap-2">
                      <button
                        type="button"
                        onClick={() => {
                          setEditingAgent(agent)
                          setIsOpen(true)
                        }}
                        className="rounded-xl border border-slate-200 p-2 text-slate-600 transition hover:bg-slate-50"
                      >
                        <Pencil className="h-4 w-4" />
                      </button>
                      <button
                        type="button"
                        onClick={() => {
                          if (window.confirm(`Delete ${agent.name}?`)) {
                            void deleteMutation.mutateAsync(agent.id)
                          }
                        }}
                        className="rounded-xl border border-rose-200 p-2 text-rose-600 transition hover:bg-rose-50"
                      >
                        <Trash2 className="h-4 w-4" />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {!sortedAgents.length ? (
                <tr>
                  <td colSpan={6} className="px-6 py-10 text-center text-sm text-slate-500">
                    No agents found.
                  </td>
                </tr>
              ) : null}
            </tbody>
          </table>
        </div>
      </div>

      {isOpen ? (
        <AgentModal
          agent={editingAgent}
          onClose={() => {
            setIsOpen(false)
            setEditingAgent(null)
          }}
          onSave={handleSave}
          isPending={addMutation.isPending || updateMutation.isPending}
        />
      ) : null}
    </div>
  )
}
