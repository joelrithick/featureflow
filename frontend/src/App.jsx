import { BrowserRouter, Routes, Route } from 'react-router-dom'
import Sidebar from './components/Sidebar'
import Dashboard     from './pages/Dashboard'
import Flags         from './pages/Flags'
import Rollout       from './pages/Rollout'
import Analytics     from './pages/Analytics'
import Notifications from './pages/Notifications'

export default function App() {
  return (
    <BrowserRouter>
      <div className="flex min-h-screen">
        <Sidebar />
        <main className="flex-1 overflow-y-auto">
          <div className="max-w-5xl mx-auto px-6 py-7">
            <Routes>
              <Route path="/"              element={<Dashboard />} />
              <Route path="/flags"         element={<Flags />} />
              <Route path="/rollout"       element={<Rollout />} />
              <Route path="/analytics"     element={<Analytics />} />
              <Route path="/notifications" element={<Notifications />} />
            </Routes>
          </div>
        </main>
      </div>
    </BrowserRouter>
  )
}
