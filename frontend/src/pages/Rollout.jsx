import { useEffect, useState } from 'react'
import { Zap, Play, Users, CheckCircle, XCircle } from 'lucide-react'
import { api } from '../api'
import { Spinner, PageHeader } from '../components/UI'

function ResultBadge({ enabled, reason }) {
  return enabled
    ? <span className="badge-green flex items-center gap-1"><CheckCircle size={11} /> Enabled · {reason}</span>
    : <span className="badge-red flex items-center gap-1"><XCircle size={11} /> Disabled · {reason}</span>
}

export default function Rollout() {
  const [flags, setFlags]   = useState([])
  const [flagKey, setFlagKey] = useState('')
  const [userId, setUserId]   = useState('user-001')
  const [result, setResult]   = useState(null)
  const [loading, setLoading] = useState(false)
  const [bulkResults, setBulkResults] = useState([])
  const [bulkRunning, setBulkRunning] = useState(false)

  useEffect(() => {
    api.getFlags().then(r => { setFlags(r.data); if (r.data[0]) setFlagKey(r.data[0].flagKey) })
  }, [])

  const evaluate = async () => {
    if (!flagKey || !userId) return
    setLoading(true); setResult(null)
    try {
      const r = await api.evaluate(flagKey, userId)
      setResult(r.data)
    } catch (e) {
      setResult({ error: e.response?.data?.message || 'Error' })
    } finally { setLoading(false) }
  }

  const bulkTest = async () => {
    if (!flagKey) return
    setBulkRunning(true); setBulkResults([])
    const users = Array.from({ length: 10 }, (_, i) => `user-${String(i + 1).padStart(3, '0')}`)
    const results = []
    for (const uid of users) {
      try {
        const r = await api.evaluate(flagKey, uid)
        results.push({ userId: uid, ...r.data })
      } catch { results.push({ userId: uid, error: true }) }
    }
    setBulkResults(results)
    setBulkRunning(false)
  }

  const enabledCount = bulkResults.filter(r => r.enabled).length

  return (
    <div>
      <PageHeader
        title="Rollout Tester"
        sub="Test SHA-256 deterministic user bucketing against the rollout-service"
      />

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
        {/* Single evaluation */}
        <div className="card">
          <div className="flex items-center gap-2 mb-5">
            <Zap size={16} className="text-indigo-400" />
            <span className="text-sm font-medium text-slate-300">Single Evaluation</span>
          </div>

          <div className="space-y-3">
            <div>
              <label className="text-xs text-slate-400 mb-1 block">Feature Flag</label>
              <select className="input" value={flagKey} onChange={e => setFlagKey(e.target.value)}>
                {flags.map(f => (
                  <option key={f.flagKey} value={f.flagKey}>
                    {f.flagKey} ({f.rolloutPercentage}%)
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="text-xs text-slate-400 mb-1 block">User ID</label>
              <input className="input font-mono" placeholder="user-001" value={userId}
                onChange={e => setUserId(e.target.value)} />
            </div>
            <button onClick={evaluate} disabled={loading || !flagKey}
              className="btn-primary w-full flex items-center justify-center gap-2">
              <Play size={14} /> {loading ? 'Evaluating…' : 'Evaluate'}
            </button>
          </div>

          {result && (
            <div className="mt-4 bg-[#0a0f1a] border border-slate-700/50 rounded-lg p-4 space-y-2">
              {result.error
                ? <div className="text-red-400 text-sm">{result.error}</div>
                : <>
                    <div className="flex items-center justify-between">
                      <span className="text-xs text-slate-500">Result</span>
                      <ResultBadge enabled={result.enabled} reason={result.reason} />
                    </div>
                    <div className="flex items-center justify-between">
                      <span className="text-xs text-slate-500">Circuit Breaker</span>
                      <span className={`text-xs font-mono ${result.circuitBreakerState === 'CLOSED' ? 'text-green-400' : 'text-red-400'}`}>
                        {result.circuitBreakerState}
                      </span>
                    </div>
                    <div className="flex items-center justify-between">
                      <span className="text-xs text-slate-500">User</span>
                      <span className="text-xs font-mono text-slate-300">{result.userId}</span>
                    </div>
                  </>
              }
            </div>
          )}
        </div>

        {/* Bulk 10-user test */}
        <div className="card">
          <div className="flex items-center justify-between mb-5">
            <div className="flex items-center gap-2">
              <Users size={16} className="text-indigo-400" />
              <span className="text-sm font-medium text-slate-300">Bulk Test (10 users)</span>
            </div>
            {bulkResults.length > 0 && (
              <span className="text-xs text-slate-400">
                <span className="text-green-400 font-medium">{enabledCount}</span>/10 enabled
                <span className="text-slate-600 ml-1">({(enabledCount * 10).toFixed(0)}%)</span>
              </span>
            )}
          </div>

          <button onClick={bulkTest} disabled={bulkRunning || !flagKey}
            className="btn-primary w-full flex items-center justify-center gap-2 mb-4">
            <Play size={14} /> {bulkRunning ? 'Testing…' : `Test "${flagKey}" for 10 users`}
          </button>

          {bulkResults.length > 0 && (
            <div className="space-y-1.5">
              {bulkResults.map(r => (
                <div key={r.userId}
                  className="flex items-center justify-between px-3 py-2 rounded-lg bg-[#0a0f1a] border border-slate-800">
                  <span className="font-mono text-xs text-slate-400">{r.userId}</span>
                  {r.error
                    ? <span className="text-xs text-red-400">error</span>
                    : <ResultBadge enabled={r.enabled} reason={r.reason} />
                  }
                </div>
              ))}
              {/* Distribution bar */}
              <div className="mt-3 h-2 bg-slate-800 rounded-full overflow-hidden">
                <div className="h-full bg-green-500 rounded-full transition-all duration-500"
                  style={{ width: `${enabledCount * 10}%` }} />
              </div>
              <div className="text-xs text-slate-600 text-center">Actual distribution: {enabledCount * 10}%</div>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
