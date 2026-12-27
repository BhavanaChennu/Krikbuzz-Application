import { useEffect, useRef, useState } from 'react'
import Login from './Login'
import Scorecard from './Scorecard'
import Predict from './Predict'
import Chat from './Chat'
import Ask from './Ask'
import Avatar from './Avatar'
import NowPlaying from './NowPlaying'
import OverChart from './OverChart'
import Hero from './Hero'

const label = b => b.wicket ? 'W' : b.extra === 'wide' ? 'Wd' : b.extra ? 'Nb' : b.runs
const color = b => b.wicket ? 'bg-red-600' : b.runs === 6 ? 'bg-purple-600'
    : b.runs === 4 ? 'bg-emerald-600' : 'bg-slate-700'
const TABS = [['Live', '🔴'], ['Scorecard', '📊'], ['Predict', '🎯'], ['Chat', '💬'], ['Ask', '🤖']]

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
  const wide = window.innerWidth >= 1280   // chat gets its own column

  const tabButtons = style => TABS.filter(([t]) => !(wide && t === 'Chat')).map(([t, icon]) => (
      <button key={t} onClick={() => setTab(t)} aria-pressed={tab === t} className={style(tab === t)}>
        <span aria-hidden="true" className="block text-xl">{icon}</span>{t}
      </button>
  ))

  return (
      <main className="min-h-screen text-white pb-24 lg:pb-6">
        <div className="mx-auto max-w-md lg:max-w-[1700px] p-4 space-y-3">
          <header className="flex justify-between items-center">
            <h1 className="text-2xl font-extrabold italic">🏏 Krikbuzz <span className="text-emerald-400">Live</span></h1>
            <div className="flex items-center gap-3">
            <span role="status" className={`text-xs px-2 py-1 rounded-full ${online ? 'bg-red-600 animate-pulse' : 'bg-amber-600'}`}>
              {online ? '● LIVE' : 'Reconnecting…'}
            </span>
              <button onClick={logout} className="text-sm text-slate-300">Logout</button>
            </div>
          </header>

          <div className="space-y-3 lg:space-y-0 lg:grid lg:grid-cols-2 xl:grid-cols-3 lg:gap-6 lg:items-start">
            {/* left: score and players */}
            <div className="space-y-3">
              <Hero key={last?.wicket ? last.seq : 'score'} last={last} runs={runs} wickets={wickets} legal={legal} rate={rate}>
                {thisOver.map(b => (
                    <span key={b.seq} className={`w-9 h-9 rounded-full grid place-items-center text-sm font-bold shadow-lg ${color(b)}`}>{label(b)}</span>
                ))}
              </Hero>
              <div className="hidden lg:block space-y-3">
                <NowPlaying balls={balls} />
                <OverChart balls={balls} />
              </div>
            </div>

            {/* middle: tabs */}
            <div className="space-y-3">
              <nav className="hidden lg:grid grid-flow-col auto-cols-fr gap-2">
                {tabButtons(active => `rounded-xl py-2 text-sm ${active ? 'bg-emerald-600' : 'bg-slate-800'}`)}
              </nav>

              {!last && <p className="text-slate-400">Waiting for the first ball…</p>}

              {tab === 'Live' && (
                  <>
                    <div className="lg:hidden"><NowPlaying balls={balls} /></div>
                    <ul className="space-y-2">
                      {balls.slice(-30).reverse().map(b => (
                          <li key={b.seq} className={`flex gap-3 items-center rounded-2xl border p-3 ${b.wicket ? 'border-red-500/50 bg-red-950/40' : 'border-white/10 bg-white/5'}`}>
                            <Avatar name={b.batter} size="w-10 h-10" />
                            <div className="flex-1">
                              <p className="text-xs text-slate-400">Over {b.over - 1}.{b.ball} · {b.bowler} to {b.batter}</p>
                              <p className="text-sm">{b.commentary}</p>
                            </div>
                            <span className={`shrink-0 w-9 h-9 rounded-full grid place-items-center font-bold ${color(b)}`}>{label(b)}</span>
                          </li>
                      ))}
                    </ul>
                  </>
              )}
              {tab === 'Scorecard' && (
                  <>
                    <div className="lg:hidden"><OverChart balls={balls} /></div>
                    <Scorecard balls={balls} />
                  </>
              )}
              {tab === 'Predict' && <Predict token={token} seq={last?.seq} />}
              {tab === 'Chat' && <Chat token={token} live={chats} />}
              {tab === 'Ask' && <Ask token={token} />}
            </div>

            {/* right: chat on large screens */}
            {wide && (
                <aside>
                  <h2 className="font-bold mb-2">💬 Fan chat</h2>
                  <Chat token={token} live={chats} />
                </aside>
            )}
          </div>
        </div>

        <nav className="lg:hidden fixed bottom-0 inset-x-0 bg-slate-950/95 border-t border-white/10">
          <div className="mx-auto max-w-md grid grid-cols-5">
            {tabButtons(active => `py-2 text-xs ${active ? 'text-emerald-400 font-bold' : 'text-slate-400'}`)}
          </div>
        </nav>

        {last && (last.wicket || last.runs >= 4) && (
            <div key={last.seq} className="pointer-events-none fixed inset-0 z-10 overflow-hidden">
              <div className="pop absolute inset-0 grid place-items-center text-6xl font-extrabold">
            <span className={`rounded-3xl px-8 py-4 ${color(last)}`}>
              {last.wicket ? 'WICKET!' : last.runs === 6 ? 'SIX!' : 'FOUR!'}
            </span>
              </div>
              {last.runs === 6 && Array.from({ length: 40 }, (_, i) => (
                  <span key={i} className="confetti" style={{ left: `${i * 37 % 100}%`,
                    background: `hsl(${i * 47} 90% 60%)`, animationDelay: `${i % 8 * 0.08}s` }} />
              ))}
            </div>
        )}
      </main>
  )
}

export default function App() {
  const [token, setToken] = useState(localStorage.getItem('token'))
  const login = t => { localStorage.setItem('token', t); setToken(t) }
  const logout = () => { localStorage.removeItem('token'); setToken(null) }
  return token ? <Match token={token} logout={logout} /> : <Login onLogin={login} />
}