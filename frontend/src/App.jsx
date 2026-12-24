import { useEffect, useRef, useState } from 'react'
import Login from './Login'
import Scorecard from './Scorecard'
import Predict from './Predict'
import Chat from './Chat'
import Ask from './Ask'

const label = b => b.wicket ? 'W' : b.extra === 'wide' ? 'Wd' : b.extra ? 'Nb' : b.runs
const color = b => b.wicket ? 'bg-red-600' : b.runs === 6 ? 'bg-purple-600'
    : b.runs === 4 ? 'bg-emerald-600' : 'bg-slate-700'

function Match({ token, logout }) {
  const [balls, setBalls] = useState([])
  const [online, setOnline] = useState(false)
  const [tab, setTab] = useState('Live')
  const [chats, setChats] = useState([])
  const lastSeq = useRef(0)

  useEffect(() => {
    let ws, timer, stopped = false
    function connect() {
      const scheme = location.protocol === 'https:' ? 'wss' : 'ws'
      ws = new WebSocket(`${scheme}://${location.host}/ws?matchId=demo&since=${lastSeq.current}`)
      ws.onopen = () => setOnline(true)
      ws.onmessage = e => {
        const b = JSON.parse(e.data)
        if (b.type === 'chat') return setChats(old => [...old, b])
        if (b.type !== 'ball' || b.seq <= lastSeq.current) return
        lastSeq.current = b.seq
        setBalls(old => old.length && old[0].innings !== b.innings ? [b] : [...old, b])
      }
      ws.onclose = () => {
        setOnline(false)
        if (!stopped) timer = setTimeout(connect, 1000)
      }
    }
    function start() {
      fetch('/api/matches', { headers: { Authorization: `Bearer ${token}` } })
          .then(r => {
            if (r.status === 401) return logout()
            if (!r.ok) throw r
            return r.json()
          })
          .then(m => {
            if (!m || stopped) return
            lastSeq.current = Math.max(0, m[0].startSeq - 1)
            connect()
          })
          .catch(() => { if (!stopped) timer = setTimeout(start, 3000) })
    }
    start()
    return () => { stopped = true; clearTimeout(timer); ws?.close() }
  }, [])

  const last = balls.at(-1)
  const runs = balls.reduce((n, b) => n + b.runs + b.extraRuns, 0)
  const wickets = balls.filter(b => b.wicket).length
  const legal = balls.filter(b => !b.extra).length
  const rate = legal ? (runs * 6 / legal).toFixed(2) : '0.00'
  const thisOver = balls.filter(b => b.over === last?.over)

  return (
      <main className="min-h-screen bg-slate-950 text-white">
        <div className="mx-auto max-w-md p-4">
          <header className="sticky top-0 bg-slate-950 pb-3">
            <div className="flex justify-between items-center mb-3">
              <h1 className="text-xl font-bold">Krikbuzz <span className="text-emerald-400">Live</span></h1>
              <div className="flex items-center gap-3">
              <span role="status" className={`text-xs px-2 py-1 rounded-full ${online ? 'bg-red-600' : 'bg-amber-600'}`}>
                {online ? '● LIVE' : 'Reconnecting…'}
              </span>
                <button onClick={logout} className="text-sm text-slate-400">Logout</button>
              </div>
            </div>
            <section aria-label="Scoreboard" className="rounded-2xl bg-gradient-to-br from-emerald-700 to-slate-800 p-5">
              <p className="text-sm opacity-80">Simulated match · Innings {last?.innings ?? 1}</p>
              <p className="text-5xl font-bold">{runs}/{wickets}</p>
              <p className="text-sm mt-1">Overs {Math.floor(legal / 6)}.{legal % 6} · Run rate {rate}</p>
            </section>
            <div className="flex flex-wrap gap-2 mt-3" aria-label="This over">
              {thisOver.map(b => (
                  <span key={b.seq} className={`w-9 h-9 rounded-full grid place-items-center text-sm font-bold ${color(b)}`}>
                {label(b)}
              </span>
              ))}
            </div>
            <nav className="flex gap-2 mt-3 overflow-x-auto">
              {['Live', 'Scorecard', 'Predict', 'Chat', 'Ask'].map(t => (
                  <button key={t} onClick={() => setTab(t)} aria-pressed={tab === t}
                          className={`px-4 py-2 rounded-full text-sm ${tab === t ? 'bg-emerald-600' : 'bg-slate-800'}`}>
                    {t}
                  </button>
              ))}
            </nav>
          </header>

          {!last && <p className="text-slate-400">Waiting for the first ball…</p>}

          {tab === 'Live' && (
              <ul className="space-y-2">
                {balls.slice(-30).reverse().map(b => (
                    <li key={b.seq} className="flex gap-3 items-center rounded-xl bg-slate-900 p-3">
                      <span className={`shrink-0 w-9 h-9 rounded-full grid place-items-center font-bold ${color(b)}`}>{label(b)}</span>
                      <div>
                        <p className="text-xs text-slate-400">Over {b.over - 1}.{b.ball}</p>
                        <p className="text-sm">{b.bowler} to {b.batter}</p>
                        <p className="text-sm text-slate-300">{b.commentary}</p>
                      </div>
                    </li>
                ))}
              </ul>
          )}
          {tab === 'Scorecard' && <Scorecard balls={balls} />}
          {tab === 'Predict' && <Predict token={token} seq={last?.seq} />}
          {tab === 'Chat' && <Chat token={token} live={chats} />}
          {tab === 'Ask' && <Ask token={token} />}

          {last && (last.wicket || last.runs >= 4) && (
              <div key={last.seq} className="pop pointer-events-none fixed inset-0 z-10 grid place-items-center text-6xl font-black">
            <span className={`rounded-3xl px-8 py-4 ${color(last)}`}>
              {last.wicket ? 'WICKET!' : last.runs === 6 ? 'SIX!' : 'FOUR!'}
            </span>
              </div>
          )}
        </div>
      </main>
  )
}

export default function App() {
  const [token, setToken] = useState(localStorage.getItem('token'))
  const login = t => { localStorage.setItem('token', t); setToken(t) }
  const logout = () => { localStorage.removeItem('token'); setToken(null) }
  return token ? <Match token={token} logout={logout} /> : <Login onLogin={login} />
}