export default function OverChart({ balls }) {
    const overs = {}
    for (const b of balls) {
        const o = overs[b.over] ??= { runs: 0, wicket: false }
        o.runs += b.runs + b.extraRuns
        if (b.wicket) o.wicket = true
    }
    const max = Math.max(12, ...Object.values(overs).map(o => o.runs))
    return (
        <section className="rounded-2xl bg-white/5 border border-white/10 p-3">
            <h2 className="text-sm font-bold mb-2">Runs per over <span className="text-xs text-red-400">(red = wicket)</span></h2>
            <div className="flex items-end gap-1 h-28">
                {Object.entries(overs).map(([n, o]) => (
                    <div key={n} role="img" aria-label={`Over ${n}: ${o.runs} runs${o.wicket ? ', wicket' : ''}`}
                         className="flex-1 h-full flex flex-col justify-end items-center">
                        <span className="text-[10px]">{o.runs}</span>
                        <div className={`w-full rounded-t ${o.wicket ? 'bg-red-500' : 'bg-emerald-500'}`}
                             style={{ height: `${o.runs / max * 80}%` }} />
                    </div>
                ))}
            </div>
        </section>
    )
}