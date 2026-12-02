import { useEffect, useState } from 'react'
import { Plus, Pencil, Trash2, ChevronRight, X, Flag } from 'lucide-react'
import { api } from '../api'
import { Toggle, Spinner, EmptyState, PageHeader } from '../components/UI'

function FlagModal({ flag, onClose, onSave }) {
  const [form, setForm] = useState(flag || { flagKey: '', name: '', description: '', enabled: false, rolloutPercentage: 0 })
  const [saving, setSaving] = useState(false)
  const [err, setErr] = useState(null)

  const set = (k, v) => setForm(f => ({ ...f, [k]: v }))

  const submit = async (e) => {
    e.preventDefault(); setSaving(true); setErr(null)
    try {
      flag ? await api.updateFlag(flag.flagKey, form) : await api.createFlag(form)
      onSave()
    } catch (e) {
      setErr(e.response?.data?.message || e.message)
    } finally { setSaving(false) }
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm">
      <div className="card w-full max-w-md mx-4">
        <div className="flex items-center justify-between mb-5">
          <h2 className="font-semibold text-white">{flag ? 'Edit Flag' : 'New Feature Flag'}</h2>
          <button onClick={onClose} className="text-slate-500 hover:text-slate-300 transition-colors"><X size={16} /></button>
        </div>
        <form onSubmit={submit} className="space-y-4">
          <div>
            <label className="text-xs text-slate-400 mb-1 block font-medium">Flag Key</label>
            <input className="input font-mono text-sm" placeholder="ai-code-review" value={form.flagKey}
              onChange={e => set('flagKey', e.target.value)} disabled={!!flag} required />
          </div>
          <div>
            <label className="text-xs text-slate-400 mb-1 block font-medium">Name</label>
            <input className="input" placeholder="AI Code Review" value={form.name}
              onChange={e => set('name', e.target.value)} required />
          </div>
          <div>
            <label className="text-xs text-slate-400 mb-1 block font-medium">Description</label>
            <input className="input" placeholder="Optional description" value={form.description || ''}
              onChange={e => set('description', e.target.value)} />
          </div>
          <div className="flex items-center gap-6">
            <div className="flex-1">
              <label className="text-xs text-slate-400 mb-1 block font-medium">Rollout %</label>
              <div className="flex items-center gap-3">
                <input type="range" min="0" max="100" value={form.rolloutPercentage}
                  onChange={e => set('rolloutPercentage', Number(e.target.value))}
                  className="flex-1 accent-indigo-500" />
                <span className="text-sm font-mono text-indigo-400 w-10 text-right">{form.rolloutPercentage}%</span>
              </div>
            </div>
            <div className="flex items-center gap-2 mt-4">
              <Toggle checked={form.enabled} onChange={v => set('enabled', v)} />
              <span className="text-xs text-slate-400">{form.enabled ? 'Enabled' : 'Disabled'}</span>
            </div>
          </div>
          {err && <div className="text-xs text-red-400 bg-red-500/10 border border-red-500/20 rounded-lg px-3 py-2">{err}</div>}
          <div className="flex gap-3 pt-1">
            <button type="button" onClick={onClose} className="btn-secondary flex-1">Cancel</button>
            <button type="submit" className="btn-primary flex-1" disabled={saving}>{saving ? 'Saving…' : 'Save Flag'}</button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default function Flags() {
  const [flags, setFlags]   = useState([])
  const [loading, setLoading] = useState(true)
  const [modal, setModal]   = useState(null) // null | 'new' | flag object
  const [deleting, setDeleting] = useState(null)

  const load = () => api.getFlags().then(r => setFlags(r.data)).finally(() => setLoading(false))
  useEffect(() => { load() }, [])

  const toggle = async (flag) => {
    await api.toggleFlag(flag.flagKey)
    load()
  }

  const del = async (flag) => {
    if (!confirm(`Delete flag "${flag.flagKey}"?`)) return
    setDeleting(flag.flagKey)
    await api.deleteFlag(flag.flagKey).finally(() => setDeleting(null))
    load()
  }

  if (loading) return <Spinner />

  return (
    <div>
      <PageHeader
        title="Feature Flags"
        sub={`${flags.length} flags · ${flags.filter(f => f.enabled).length} active`}
        action={
          <button onClick={() => setModal('new')} className="btn-primary flex items-center gap-2">
            <Plus size={15} /> New Flag
          </button>
        }
      />

      {flags.length === 0
        ? <EmptyState icon={Flag} title="No flags yet" sub="Create your first feature flag" />
        : (
          <div className="space-y-2">
            {flags.map(flag => (
              <div key={flag.flagKey}
                className="card-sm flex items-center gap-4 hover:border-slate-600/50 transition-colors group">
                {/* Key + name */}
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2">
                    <span className="font-mono text-sm text-indigo-400">{flag.flagKey}</span>
                    {flag.enabled
                      ? <span className="badge-green">enabled</span>
                      : <span className="badge-gray">disabled</span>}
                  </div>
                  <div className="text-xs text-slate-400 mt-0.5 truncate">{flag.name}</div>
                  {flag.description && <div className="text-xs text-slate-600 mt-0.5 truncate">{flag.description}</div>}
                </div>

                {/* Rollout bar */}
                <div className="hidden md:flex items-center gap-2 w-28">
                  <div className="flex-1 h-1.5 bg-slate-800 rounded-full overflow-hidden">
                    <div className="h-full bg-indigo-500 rounded-full transition-all"
                      style={{ width: `${flag.rolloutPercentage}%` }} />
                  </div>
                  <span className="text-xs font-mono text-slate-500 w-8 text-right">{flag.rolloutPercentage}%</span>
                </div>

                {/* Toggle */}
                <Toggle checked={flag.enabled} onChange={() => toggle(flag)} />

                {/* Actions */}
                <div className="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                  <button onClick={() => setModal(flag)}
                    className="p-1.5 rounded-lg hover:bg-slate-700/60 text-slate-500 hover:text-slate-300 transition-colors">
                    <Pencil size={14} />
                  </button>
                  <button onClick={() => del(flag)} disabled={deleting === flag.flagKey}
                    className="p-1.5 rounded-lg hover:bg-red-500/10 text-slate-500 hover:text-red-400 transition-colors">
                    <Trash2 size={14} />
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}

      {modal && (
        <FlagModal
          flag={modal === 'new' ? null : modal}
          onClose={() => setModal(null)}
          onSave={() => { setModal(null); load() }}
        />
      )}
    </div>
  )
}
