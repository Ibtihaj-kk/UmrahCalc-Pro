import {
  BadgePercent,
  Building2,
  CarFront,
  FileText,
  LayoutDashboard,
  LogOut,
  Settings,
  Users,
} from 'lucide-react'
import { NavLink } from 'react-router-dom'
import { useAuth } from '../../contexts/AuthContext'

const navItems = [
  { to: '/', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/hotels', label: 'Hotels', icon: Building2 },
  { to: '/transport', label: 'Transport', icon: CarFront },
  { to: '/visa-ziyarat', label: 'Visa & Ziyarat', icon: BadgePercent },
  { to: '/quotes', label: 'Quotes', icon: FileText },
  { to: '/agents', label: 'Agents', icon: Users },
  { to: '/settings', label: 'Settings', icon: Settings },
] as const

export function Sidebar() {
  const { logout, user } = useAuth()

  return (
    <aside className="flex min-h-screen w-64 flex-col bg-primary-900 px-5 py-6 text-white">
      <div className="mb-8">
        <p className="text-xs font-semibold uppercase tracking-[0.3em] text-primary-200">UmrahCalc Pro</p>
        <h1 className="mt-2 text-2xl font-bold">Agency Admin</h1>
        <p className="mt-2 text-sm text-primary-100">{user?.role === 'OWNER' ? 'Owner access' : 'Staff access'}</p>
      </div>

      <nav className="flex-1 space-y-1">
        {navItems.map(({ to, label, icon: Icon }) => (
          <NavLink
            key={to}
            to={to}
            end={to === '/'}
            className={({ isActive }) =>
              [
                'flex items-center gap-3 rounded-xl px-4 py-3 text-sm font-medium transition',
                isActive
                  ? 'bg-primary-700 text-white shadow-lg shadow-primary-950/20'
                  : 'text-primary-100 hover:bg-primary-800 hover:text-white',
              ].join(' ')
            }
          >
            <Icon className="h-5 w-5" />
            <span>{label}</span>
          </NavLink>
        ))}
      </nav>

      <button
        type="button"
        onClick={() => void logout()}
        className="mt-6 flex items-center gap-3 rounded-xl border border-primary-700 px-4 py-3 text-sm font-medium text-primary-100 transition hover:bg-primary-800 hover:text-white"
      >
        <LogOut className="h-5 w-5" />
        <span>Logout</span>
      </button>
    </aside>
  )
}
