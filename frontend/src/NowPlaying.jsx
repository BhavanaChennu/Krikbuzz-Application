import Avatar from './Avatar'

export default function NowPlaying({ balls }) {
    const last = balls.at(-1)
    if (!last) return null
    const bat = balls.filter(b => b.batter === last.batter)
    const bowl = balls.filter(b => b.bowler === last.bowler)
    const legal = bowl.filter(b => !b.extra).length

    const rows = [
        ['Batter', last.batter, `${bat.reduce((n, b) => n + b.runs, 0)} (${bat.filter(b => b.extra !== 'wide').length})`,
            `4s ${bat.filter(b => b.runs === 4).length} · 6s ${bat.filter(b => b.runs === 6).length}`],
        ['Bowler', last.bowler, `${bowl.filter(b => b.wicket).length}/${bowl.reduce((n, b) => n + b.runs + b.extraRuns, 0)}`,
            `${Math.floor(legal / 6)}.${legal % 6} overs`],
    ]
    return (
        <section aria-label="Last ball players" className="grid grid-cols-2 gap-2">
            {rows.map(([role, name, main, sub]) => (
                <div key={role} className="rounded-2xl bg-white/5 border border-white/10 p-3 text-center">
                    <div className="flex justify-center mb-2"><Avatar name={name} /></div>
                    <p className="text-xs text-slate-400">{role}</p>
                    <p className="text-sm font-semibold truncate">{name}</p>
                    <p className="text-2xl font-bold text-emerald-400">{main}</p>
                    <p className="text-xs text-slate-400">{sub}</p>
                </div>
            ))}
        </section>
    )
}