import { useEffect, useState } from 'react'
import { BarChart3, TrendingUp, Award } from 'lucide-react'
import { api } from '../api'
import { Spinner, PageHeader, StatCard } from '../components/UI'
import {
  AreaChart, Area, BarChart, Bar, XAxis, YAxis, Tooltip,
  ResponsiveContainer, Cell, PieChart, Pie, Legend
} from 'recharts'

const TIP = ({ active, payload, label }) => {
  if (!active || !payload?.length) return null
  return (
    <div className="card-sm text-xs space-y-1">
      <div className="font-mono text-indigo-400 truncate max-w-[140px]">{label}</div>
      {payload.map((p, i) => (
        <div key={i} style={{ color: p.color }}>{p.name}: {p.value}</div>
      ))}
    </div>
  )
}

const COLORS = ['#6366f1','#22c55e','#f59e0b','#ec4899','#06b6d4','#8b5cf6']

export default function Analytics() {
  const [loading, setLoading] = useState(true)
  const [summary, setSummary] = useState({})
  const [stats, setStats]     = useState([])
  const [top, setTop]         = useState([])

  useEffect(() => {
    Promise.all([
      api.getAnalyticsSummary(),
      api.getAllFlagStats(),
      api.getTopFlags(6),
    ]).then(([s, st, t]) => {
      setSummary(s.data)
      setStats(st.data)
      setTop(t.data)
    }).finally(() => setLoading(false))
  }, [])

  if (loading) return <Spinner />

  const barData = stats.map(s => ({
    name: s.flagKey.length > 14 ? s.flagKey.slice(0, 14) + '…' : s.flagKey,
    enabled: s.enabledCount,
    disabled: s.disabledCount,
    rate: s.adoptionRate,
  }))

  const pieData = top.map((f, i) => ({
    name: f.flagKey,
    value: f.evaluationCount,
    fill: COLORS[i % COLORS.length],
  }))

  return (
    <div>
      <PageHeader title="Analytics" sub="Aggregated from MongoDB via analytics-service" />

      {/* Summary stats */}
      <div className="grid grid-cols-3 gap-4 mb-6">
        <StatCard label="Total Evaluations" value={summary.totalEvaluations?.toLocaleString()} icon={BarChart3} color="indigo" />
        <StatCard label="Last 24 Hours"      value={summary.evaluationsLast24h?.toLocaleString()} icon={TrendingUp} color="green" sub="evaluations" />
        <StatCard label="Flag Events"         value={summary.totalFlagEvents?.toLocaleString()} icon={Award} color="amber" sub="lifecycle events" />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-5 mb-5">
        {/* Adoption bar chart */}
        <div className="card">
          <div className="text-sm font-medium text-slate-300 mb-4">Evaluations by Flag</div>
          {barData.length === 0
            ? <div className="text-slate-600 text-sm text-center py-10">No data yet</div>
            : (
              <ResponsiveContainer width="100%" height={200}>
                <BarChart data={barData} barSize={18}>
                  <XAxis dataKey="name" tick={{ fill: '#94a3b8', fontSize: 10 }} axisLine={false} tickLine={false} />
                  <YAxis tick={{ fill: '#64748b', fontSize: 10 }} axisLine={false} tickLine={false} />
                  <Tooltip content={<TIP />} cursor={{ fill: 'rgba(99,102,241,0.08)' }} />
                  <Bar dataKey="enabled" name="Enabled" stackId="a" radius={[0,0,0,0]}>
                    {barData.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}
                  </Bar>
                  <Bar dataKey="disabled" name="Disabled" stackId="a" fill="#1e293b" radius={[4,4,0,0]} />
                </BarChart>
              </ResponsiveContainer>
            )
          }
        </div>

        {/* Pie chart */}
        <div className="card">
          <div className="text-sm font-medium text-slate-300 mb-4">Evaluation Share</div>
          {pieData.length === 0
            ? <div className="text-slate-600 text-sm text-center py-10">No data yet</div>
            : (
              <ResponsiveContainer width="100%" height={200}>
                <PieChart>
                  <Pie data={pieData} cx="50%" cy="50%" innerRadius={55} outerRadius={85}
                    paddingAngle={3} dataKey="value">
                    {pieData.map((entry, i) => <Cell key={i} fill={entry.fill} />)}
                  </Pie>
                  <Tooltip content={<TIP />} />
                  <Legend iconType="circle" iconSize={8}
                    formatter={v => <span className="text-xs text-slate-400">{v}</span>} />
                </PieChart>
              </ResponsiveContainer>
            )
          }
        </div>
      </div>

      {/* Stats table */}
      <div className="card">
        <div className="text-sm font-medium text-slate-300 mb-4">Per-Flag Breakdown</div>
        {stats.length === 0
          ? <div className="text-slate-600 text-sm text-center py-6">No evaluation data</div>
          : (
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="text-xs text-slate-500 border-b border-slate-800">
                    <th className="text-left pb-3 font-medium">Flag Key</th>
                    <th className="text-right pb-3 font-medium">Total</th>
                    <th className="text-right pb-3 font-medium">Enabled</th>
                    <th className="text-right pb-3 font-medium">Disabled</th>
                    <th className="text-right pb-3 font-medium">Adoption</th>
                    <th className="pb-3 w-32"></th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-800">
                  {stats.map((s, i) => (
                    <tr key={s.flagKey} className="hover:bg-slate-800/30 transition-colors">
                      <td className="py-3 font-mono text-indigo-400 text-xs">{s.flagKey}</td>
                      <td className="py-3 text-right text-slate-300">{s.totalEvaluations}</td>
                      <td className="py-3 text-right text-green-400">{s.enabledCount}</td>
                      <td className="py-3 text-right text-red-400">{s.disabledCount}</td>
                      <td className="py-3 text-right font-mono text-amber-400">{s.adoptionRate}%</td>
                      <td className="py-3 pl-4">
                        <div className="h-1.5 bg-slate-800 rounded-full overflow-hidden">
                          <div className="h-full rounded-full transition-all"
                            style={{ width: `${s.adoptionRate}%`, backgroundColor: COLORS[i % COLORS.length] }} />
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )
        }
      </div>
    </div>
  )
}
