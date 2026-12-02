import { useEffect, useState } from 'react'
import { Flag, Zap, BarChart3, Bell, TrendingUp, Activity } from 'lucide-react'
import { api } from '../api'
import { StatCard, Spinner } from '../components/UI'
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, Cell } from 'recharts'

const CustomTooltip = ({ active, payload, label }) => {
  if (active && payload?.length) {
    return (
      <div className="card-sm text-xs">
        <div className="font-mono text-indigo-400">{label}</div>
        <div className="text-white mt-1">{payload[0].value} evals</div>
        <div className="text-green-400">{payload[1]?.value}% adoption</div>
      </div>
    )
  }
  return null
}

export default function Dashboard() {
  const [loading, setLoading] = useState(true)
  const [data, setData]       = useState({})

  useEffect(() => {
    Promise.all([
      api.getFlags(),
      api.getAnalyticsSummary(),
      api.getNotifSummary(),
      api.getTopFlags(6),
    ]).then(([flags, analytics, notifs, top]) => {
      setData({
        totalFlags:   flags.data.length,
        activeFlags:  flags.data.filter(f => f.enabled).length,
        totalEvals:   analytics.data.totalEvaluations,
        evals24h:     analytics.data.evaluationsLast24h,
        unread:       notifs.data.unreadCount,
        topFlags:     top.data,
      })
    }).catch(() => {}).finally(() => setLoading(false))
  }, [])

  if (loading) return <Spinner />

  const chartData = data.topFlags?.map(f => ({
    name: f.flagKey.length > 12 ? f.flagKey.slice(0, 12) + '…' : f.flagKey,
    evals: f.evaluationCount,
    adoption: f.adoptionRate,
  })) || []

  return (
    <div>
      <div className="mb-6">
        <h1 className="text-xl font-semibold text-white">Dashboard</h1>
        <p className="text-slate-500 text-sm mt-1">System overview — real-time from all 4 services</p>
      </div>

      {/* Stat cards */}
      <div className="grid grid-cols-2 xl:grid-cols-4 gap-4 mb-6">
        <StatCard label="Total Flags"      value={data.totalFlags}  icon={Flag}      color="indigo" />
        <StatCard label="Active Flags"     value={data.activeFlags} icon={Activity}  color="green"  />
        <StatCard label="Total Evals"      value={data.totalEvals}  icon={BarChart3} color="amber"
                  sub={`${data.evals24h} in last 24h`} />
        <StatCard label="Unread Alerts"    value={data.unread}      icon={Bell}      color={data.unread > 0 ? 'red' : 'indigo'} />
      </div>

      {/* Chart */}
      <div className="card">
        <div className="flex items-center gap-2 mb-5">
          <TrendingUp size={16} className="text-indigo-400" />
          <span className="text-sm font-medium text-slate-300">Top Flags by Evaluations</span>
        </div>
        {chartData.length === 0 ? (
          <div className="text-center py-10 text-slate-600 text-sm">No evaluation data yet</div>
        ) : (
          <ResponsiveContainer width="100%" height={220}>
            <BarChart data={chartData} barGap={4}>
              <XAxis dataKey="name" tick={{ fill: '#94a3b8', fontSize: 11 }} axisLine={false} tickLine={false} />
              <YAxis yAxisId="evals" tick={{ fill: '#94a3b8', fontSize: 11 }} axisLine={false} tickLine={false} />
              <YAxis yAxisId="rate" orientation="right" tick={{ fill: '#94a3b8', fontSize: 11 }} axisLine={false} tickLine={false} domain={[0, 100]} />
              <Tooltip content={<CustomTooltip />} cursor={{ fill: 'rgba(99,102,241,0.08)' }} />
              <Bar yAxisId="evals" dataKey="evals" radius={[4, 4, 0, 0]}>
                {chartData.map((_, i) => (
                  <Cell key={i} fill={i % 2 === 0 ? '#6366f1' : '#818cf8'} />
                ))}
              </Bar>
              <Bar yAxisId="rate" dataKey="adoption" radius={[4, 4, 0, 0]} fill="#22c55e" opacity={0.7} />
            </BarChart>
          </ResponsiveContainer>
        )}
        <div className="flex gap-4 mt-3 text-xs text-slate-500">
          <span className="flex items-center gap-1.5"><span className="w-2.5 h-2.5 rounded-sm bg-indigo-500 inline-block" />Evaluations</span>
          <span className="flex items-center gap-1.5"><span className="w-2.5 h-2.5 rounded-sm bg-green-500 inline-block" />Adoption %</span>
        </div>
      </div>
    </div>
  )
}
