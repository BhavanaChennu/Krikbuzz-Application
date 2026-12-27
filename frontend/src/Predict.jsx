import { useEffect, useState } from 'react'

export default function Predict({ token, seq }) {
    const [open, setOpen] = useState(null)
    const [board, setBoard] = useState([])
    const [message, setMessage] = useState('')
    const headers = { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' }

    async function load() {
        try {
            const get = async path => {
                const r = await fetch(`/api/matches/demo/${path}`, { headers })
                if (!r.ok) throw new Error()
                return r.json()
            }
            setOpen(await get('predictions/open'))
            setBoard((await get('leaderboard')).leaderboard)
        } catch {
            setMessage('Could not load predictions.')
        }
    }
    useEffect(() => { load() }, [seq])
    useEffect(() => { setMessage('') }, [open?.over])

    async function predict(bucket) {
        const res = await fetch('/api/matches/demo/predictions', {
            method: 'POST', headers,
            body: JSON.stringify({ innings: open.innings, over: open.over, bucket }),
        })
        setMessage(res.ok ? `Saved ${bucket} for over ${open.over}` : 'Too late, or already predicted.')
        load()
    }

    if (!open) return <p className="text-slate-400">{message || 'Loading…'}</p>
    return (
        <div className="space-y-3">
            <h2 className="font-bold">Runs in over {open.over}?</h2>
            <div className="grid grid-cols-3 gap-2">
                {['0-5', '6-10', '11+'].map(b => (
                    <button key={b} disabled={!!open.mine} onClick={() => predict(b)}
                            className={`rounded-xl p-4 font-bold ${open.mine === b ? 'bg-emerald-600' : 'bg-slate-800 disabled:opacity-40'}`}>
                        {b}
                    </button>
                ))}
            </div>
            <p role="status" className="text-sm text-slate-400">{message}</p>
            <h2 className="font-bold">Leaderboard</h2>
            {!board.length && <p className="text-slate-400 text-sm">No predictions yet.</p>}
            {board.map((row, i) => (
                <p key={row.userId} className="flex justify-between rounded-xl bg-slate-900 p-3 text-sm">
                    <span>{i + 1}. {row.name}</span><span>{row.points} pts</span>
                </p>
            ))}
        </div>
    )
}