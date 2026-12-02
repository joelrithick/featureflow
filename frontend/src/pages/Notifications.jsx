import { useEffect, useState } from 'react'
import { Bell, BellOff, CheckCheck, Info, AlertTriangle, AlertOctagon } from 'lucide-react'
import { api } from '../api'
import { Spinner, PageHeader, EmptyState } from '../components/UI'

const SEVERITY_CONFIG = {
  INFO:     { icon: Info,          cls: 'text-indigo-400', bg: 'border-l-indigo-500' },
  WARNING:  { icon: AlertTriangle, cls: 'text-amber-400',  bg: 'border-l-amber-500'  },
  CRITICAL: { icon: AlertOctagon,  cls: 'text-red-400',    bg: 'border-l-red-500'    },
}

const EVENT_BADGE = {
  'flag.created':  'badge-blue',
  'flag.enabled':  'badge-green',
  'flag.disabled': 'badge-red',
  'flag.updated':  'badge-yellow',
}

function NotifCard({ n, onRead }) {
  const cfg = SEVERITY_CONFIG[n.severity] || SEVERITY_CONFIG.INFO
  const Icon = cfg.icon
  return (
    <div className={`card-sm flex gap-3 border-l-2 ${cfg.bg} ${n.read ? 'opacity-50' : ''} hover:border-slate-600/50 transition-all`}>
      <Icon size={16} className={`${cfg.cls} mt-0.5 shrink-0`} />
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2 flex-wrap">
          <span className="text-sm font-medium text-slate-200">{n.title}</span>
          <span className={EVENT_BADGE[n.eventType] || 'badge-gray'}>{n.eventType}</span>
          {!n.read && <span className="w-1.5 h-1.5 rounded-full bg-indigo-400 inline-block" />}
        </div>
        <div className="text-xs text-slate-400 mt-1">{n.message}</div>
        <div className="flex items-center gap-3 mt-2">
          <span className="font-mono text-[10px] text-slate-600">{n.flagKey}</span>
          <span className="text-[10px] text-slate-700">
            {new Date(n.createdAt).toLocaleString()}
          </span>
        </div>
      </div>
      {!n.read && (
        <button onClick={() => onRead(n.id)}
          className="shrink-0 p-1.5 rounded-lg hover:bg-slate-700/60 text-slate-600 hover:text-slate-300 transition-colors"
          title="Mark read">
          <CheckCheck size={13} />
        </button>
      )}
    </div>
  )
}

export default function Notifications() {
  const [notifs, setNotifs] = useState([])
  const [summary, setSummary] = useState({})
  const [loading, setLoading] = useState(true)
  const [filter, setFilter]   = useState('all') // all | unread

  const load = () => Promise.all([
    api.getNotifications(),
    api.getNotifSummary(),
  ]).then(([n, s]) => {
    setNotifs(n.data)
    setSummary(s.data)
  }).finally(() => setLoading(false))

  useEffect(() => { load() }, [])

  const markRead = async (id) => {
    await api.markRead(id)
    load()
  }

  const markAllRead = async () => {
    await api.markAllRead()
    load()
  }

  if (loading) return <Spinner />

  const visible = filter === 'unread' ? notifs.filter(n => !n.read) : notifs

  return (
    <div>
      <PageHeader
        title="Notifications"
        sub={`${summary.totalNotifications} total · ${summary.unreadCount} unread`}
        action={
          summary.unreadCount > 0 && (
            <button onClick={markAllRead} className="btn-secondary flex items-center gap-2 text-sm">
              <CheckCheck size={14} /> Mark all read
            </button>
          )
        }
      />

      {/* Filter tabs */}
      <div className="flex gap-1 mb-5 bg-[#0d1424] border border-slate-700/50 rounded-lg p-1 w-fit">
        {[
          { key: 'all',    label: `All (${summary.totalNotifications || 0})` },
          { key: 'unread', label: `Unread (${summary.unreadCount || 0})` },
        ].map(tab => (
          <button key={tab.key} onClick={() => setFilter(tab.key)}
            className={`px-4 py-1.5 rounded-md text-sm font-medium transition-all ${
              filter === tab.key
                ? 'bg-indigo-600 text-white'
                : 'text-slate-400 hover:text-slate-200'
            }`}>
            {tab.label}
          </button>
        ))}
      </div>

      {visible.length === 0 ? (
        <EmptyState
          icon={filter === 'unread' ? BellOff : Bell}
          title={filter === 'unread' ? 'All caught up!' : 'No notifications yet'}
          sub={filter === 'unread' ? 'No unread notifications' : 'Flag events will appear here'}
        />
      ) : (
        <div className="space-y-2">
          {visible.map(n => (
            <NotifCard key={n.id} n={n} onRead={markRead} />
          ))}
        </div>
      )}
    </div>
  )
}
