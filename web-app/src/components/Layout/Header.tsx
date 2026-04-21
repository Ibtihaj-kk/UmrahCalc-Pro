import { useMemo } from 'react'
import { User } from 'lucide-react'
import { useAuth } from '../../contexts/AuthContext'

export function Header() {
  const { user } = useAuth()

  const greeting = useMemo(() => {
    const hour = new Date().getHours()
    if (hour < 12) return 'Good morning'
    if (hour < 17) return 'Good afternoon'
    return 'Good evening'
  }, [])

  return (
    <header className="flex items-center justify-between border-b border-slate-200 bg-white px-8 py-5">
      <div>
        <p className="text-sm font-medium text-slate-500">{greeting},</p>
        <h2 className="mt-1 text-xl font-semibold text-slate-900">{user?.name ?? 'Welcome back'}</h2>
      </div>

      <div className="flex items-center gap-3">
        <div className="text-right">
          <p className="text-sm font-semibold text-slate-900">{user?.role === 'OWNER' ? 'Owner' : 'Agent'}</p>
          <p className="text-xs text-slate-500">{user?.email}</p>
        </div>
        <div className="flex h-10 w-10 items-center justify-center rounded-full bg-primary-50 text-primary-800 ring-1 ring-primary-100">
          <User className="h-5 w-5" />
        </div>
      </div>
    </header>
  )
}
