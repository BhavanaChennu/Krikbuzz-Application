import { useState } from 'react'

export default function Login({ onLogin }) {
    const [signup, setSignup] = useState(false)
    const [error, setError] = useState('')
    const [busy, setBusy] = useState(false)

    async function submit(e) {
        e.preventDefault()
        setBusy(true); setError('')
        try {
            const res = await fetch(`/api/auth/${signup ? 'signup' : 'login'}`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(Object.fromEntries(new FormData(e.target))),
            })
            if (!res.ok) throw new Error(res.status === 409 ? 'This email is already registered. Please log in or use another.'
                : signup ? 'Signup failed. Check your details.' : 'Wrong email or password.')
            onLogin((await res.json()).token)
        } catch (err) {
            setError(err.message)
        } finally {
            setBusy(false)
        }
    }

    const input = 'w-full rounded-xl bg-white/10 p-3'
    return (
        <main className="min-h-screen text-white grid lg:grid-cols-2 gap-8 items-center p-6 lg:px-24">
            <section className="space-y-4">
                <p className="text-7xl" aria-hidden="true">🏏🏟️</p>
                <h1 className="text-5xl font-extrabold">Krikbuzz <span className="text-emerald-400">Live</span></h1>
                <p className="text-xl">India vs Australia · T20 simulated match</p>
                {['⚡ Ball-by-ball live score', '🎯 Predict the next over and top the leaderboard',
                    '💬 Chat with fans', '🤖 Ask the match anything about the innings'].map(t => (
                    <p key={t} className="rounded-xl bg-white/10 p-3">{t}</p>
                ))}
            </section>
            <form onSubmit={submit} className="w-full max-w-md mx-auto space-y-3 rounded-3xl border border-white/20 bg-white/5 p-8">
                <h2 className="text-2xl font-bold">{signup ? 'Create your cricket fan account' : 'Welcome back, fan!'}</h2>
                <p className="text-sm text-slate-300">{signup ? 'Join to predict, chat and follow every ball.' : 'Log in to watch the live match.'}</p>
                {signup && <input name="name" aria-label="Name" placeholder="Name" required className={input} />}
                <input name="email" type="email" aria-label="Email" placeholder="Email" required className={input} />
                <input name="password" type="password" aria-label="Password" placeholder="Password (6+ characters)" minLength={6} required className={input} />
                {error && <p role="alert" className="text-red-400 text-sm">{error}</p>}
                <button disabled={busy} className="w-full rounded-xl bg-emerald-600 p-3 font-bold">
                    {busy ? 'Please wait…' : signup ? 'Create account' : 'Log in'}
                </button>
                <button type="button" onClick={() => { setSignup(!signup); setError('') }} className="w-full text-sm text-slate-300">
                    {signup ? 'Have an account? Log in' : 'New here? Sign up'}
                </button>
            </form>
        </main>
    )
}