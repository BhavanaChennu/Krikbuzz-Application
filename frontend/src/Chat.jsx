import { useEffect, useState } from 'react'

export default function Chat({ token, live }) {
    const [history, setHistory] = useState([])
    const [text, setText] = useState('')
    const [error, setError] = useState('')
    const headers = { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' }

    useEffect(() => {
        fetch('/api/matches/demo/chat', { headers })
            .then(r => { if (!r.ok) throw r; return r.json() })
            .then(setHistory)
            .catch(() => setError('Could not load chat.'))
    }, [])

    async function send(e) {
        e.preventDefault()
        const res = await fetch('/api/matches/demo/chat', { method: 'POST', headers, body: JSON.stringify({ text }) })
            .catch(() => null)
        if (res?.ok) { setText(''); setError('') }
        else setError(res?.status === 422 ? 'Message blocked: keep it friendly.'
            : res?.status === 429 ? 'Slow down: 5 messages per 10 seconds.' : 'Could not send.')
    }

    const all = [...new Map([...history, ...live].map(m => [m.id, m])).values()]
    return (
        <div className="space-y-2">
            <form onSubmit={send} className="flex gap-2">
                <input value={text} onChange={e => setText(e.target.value)} maxLength={200} required
                       aria-label="Message" placeholder="Cheer for your team…" className="flex-1 rounded-xl bg-slate-800 p-3" />
                <button className="rounded-xl bg-emerald-600 px-4 font-bold">Send</button>
            </form>
            {error && <p role="alert" className="text-sm text-amber-400">{error}</p>}
            {!all.length && <p className="text-slate-400 text-sm">No messages yet. Say hello!</p>}
            {all.slice().reverse().map(m => (
                <p key={m.id} className="rounded-xl bg-slate-900 p-3 text-sm"><b className="text-emerald-400">{m.name}</b> {m.text}</p>
            ))}
        </div>
    )
}