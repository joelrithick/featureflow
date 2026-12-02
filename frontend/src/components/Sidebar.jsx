import { NavLink } from 'react-router-dom'
import { LayoutDashboard, Flag, Zap, BarChart3, Bell } from 'lucide-react'

const nav = [
  { to: '/',              label: 'Dashboard',    icon: LayoutDashboard },
  { to: '/flags',         label: 'Feature Flags', icon: Flag },
  { to: '/rollout',       label: 'Rollout Tester', icon: Zap },
  { to: '/analytics',     label: 'Analytics',    icon: BarChart3 },
  { to: '/notifications', label: 'Notifications', icon: Bell },
]

export default function Sidebar() {
  return (
    <aside className="w-60 min-h-screen bg-[#0d1424] border-r border-slate-700/50 flex flex-col">
      {/* Logo */}
      <div className="px-5 py-5 border-b border-slate-700/50">
        <div className="flex items-center gap-2.5">
          <div className="w-8 h-8 rounded-lg bg-indigo-600 flex items-center justify-center">
            <Zap size={16} className="text-white" />
          </div>
          <div>
            <div className="font-semibold text-white text-sm leading-none">FeatureFlow</div>
            <div className="text-[10px] text-slate-500 mt-0.5">Feature Flag Platform</div>
          </div>
        </div>
      </div>

      {/* Nav */}
      <nav className="flex-1 px-3 py-4 space-y-1">
        {nav.map(({ to, label, icon: Icon }) => (
          <NavLink
            key={to}
            to={to}
            end={to === '/'}
            className={({ isActive }) =>
              `flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-all duration-150 ${
                isActive
                  ? 'bg-indigo-600/20 text-indigo-400 border border-indigo-500/20'
                  : 'text-slate-400 hover:text-slate-200 hover:bg-slate-800/60'
              }`
            }
          >
            <Icon size={16} />
            {label}
          </NavLink>
        ))}
      </nav>

      {/* Footer */}
      <div className="px-5 py-4 border-t border-slate-700/50">
        <div className="text-[11px] text-slate-600">BITS Pilani WILP • 2026</div>
        <div className="text-[10px] text-slate-700 mt-0.5">Scalable Services — Assignment 2</div>
      </div>
    </aside>
  )
}
