export default function Scorecard({ balls }) {
    if (!balls.length) return <p className="text-slate-400">No balls yet.</p>

    const bat = {}, bowl = {}
    for (const b of balls) {
        const p = bat[b.batter] ??= { runs: 0, faced: 0, out: false }
        p.runs += b.runs
        if (b.extra !== 'wide') p.faced++
        if (b.wicket) p.out = true
        const q = bowl[b.bowler] ??= { legal: 0, runs: 0, wickets: 0 }
        q.runs += b.runs + b.extraRuns
        if (!b.extra) q.legal++
        if (b.wicket) q.wickets++
    }
    const row = 'flex justify-between rounded-xl bg-slate-900 p-3 text-sm'
    return (
        <div className="space-y-2">
            <h2 className="font-bold">Batting</h2>
            {Object.entries(bat).map(([name, p]) => (
                <p key={name} className={row}><span>{name}{!p.out && ' *'}</span><span>{p.runs} ({p.faced})</span></p>
            ))}
            <h2 className="font-bold pt-2">Bowling</h2>
            {Object.entries(bowl).map(([name, q]) => (
                <p key={name} className={row}><span>{name}</span><span>{q.wickets}/{q.runs} ({Math.floor(q.legal / 6)}.{q.legal % 6})</span></p>
            ))}
        </div>
    )
}