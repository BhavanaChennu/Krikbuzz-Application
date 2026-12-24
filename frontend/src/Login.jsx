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
            if (!res.ok) throw new Error(signup ? 'Signup failed. Check your details.' : 'Wrong email or password.')
            onLogin((await res.json()).token)
        } catch (err) {
            setError(err.message)
        } finally {
            setBusy(false)
        }
    }

    const input = 'w-full rounded-xl bg-slate-800 p-3'
    return (
        <main className="min-h-screen bg-slate-950 text-white grid place-items-center p-4">
            <form onSubmit={submit} className="w-full max-w-sm space-y-3">
                <h1 className="text-3xl font-bold">Krikbuzz <span className="text-emerald-400">Live</span></h1>
                {signup && <input name="name" aria-label="Name" placeholder="Name" required className={input} />}
                <input name="email" type="email" aria-label="Email" placeholder="Email" required className={input} />
                <input name="password" type="password" aria-label="Password" placeholder="Password (6+ characters)" minLength={6} required className={input} />
                {error && <p role="alert" className="text-red-400 text-sm">{error}</p>}
                <button disabled={busy} className="w-full rounded-xl bg-emerald-600 p-3 font-bold">
                    {busy ? 'Please wait…' : signup ? 'Create account' : 'Log in'}
                </button>
                <button type="button" onClick={() => setSignup(!signup)} className="text-sm text-slate-400">
                    {signup ? 'Have an account? Log in' : 'New here? Sign up'}
                </button>
            </form>
        </main>
    )
}