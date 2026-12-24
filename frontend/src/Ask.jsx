import { useState } from 'react'

export default function Ask({ token }) {
    const [question, setQuestion] = useState('')
    const [answer, setAnswer] = useState('')

    async function ask(q) {
        setAnswer('Thinking…')
        try {
            const r = await fetch('/api/matches/demo/ask', {
                method: 'POST',
                headers: { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' },
                body: JSON.stringify({ question: q }),
            })
            if (!r.ok) throw new Error()
            setAnswer((await r.json()).answer)
        } catch {
            setAnswer('Could not get an answer. Try again.')
        }
    }

    return (
        <div className="space-y-3">
            <div className="flex flex-wrap gap-2">
                {['Who is the top scorer?', 'What is the score?', 'Who has most wickets?'].map(q => (
                    <button key={q} onClick={() => ask(q)} className="rounded-full bg-slate-800 px-3 py-2 text-sm">{q}</button>
                ))}
            </div>
            <form onSubmit={e => { e.preventDefault(); ask(question) }} className="flex gap-2">
                <input value={question} onChange={e => setQuestion(e.target.value)} required maxLength={200}
                       aria-label="Question" placeholder="Ask the match…" className="flex-1 rounded-xl bg-slate-800 p-3" />
                <button className="rounded-xl bg-emerald-600 px-4 font-bold">Ask</button>
            </form>
            <p role="status" className="rounded-xl bg-slate-900 p-3">{answer || 'Ask about this innings.'}</p>
        </div>
    )
}