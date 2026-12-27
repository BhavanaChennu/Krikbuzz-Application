export default function Hero({ last, runs, wickets, legal, rate, children }) {
    return (
        <section aria-label="Scoreboard"
                 className={`overflow-hidden rounded-3xl border border-white/20 shadow-2xl shadow-blue-900/60 bg-slate-950 ${last?.wicket ? 'shake' : ''}`}>
            <svg viewBox="0 0 400 130" aria-hidden="true" className="w-full block">
                <rect width="400" height="130" fill="#0b1650" />
                {[40, 360].map(x => (
                    <g key={x}>
                        <circle cx={x} cy="22" r="34" fill="#fff" opacity=".12" />
                        <rect x={x - 2} y="24" width="4" height="70" fill="#64748b" />
                        <rect x={x - 18} y="12" width="36" height="14" rx="3" fill="#fef9c3" />
                    </g>
                ))}
                <path d="M0 80 Q200 30 400 80 V130 H0Z" fill="#312e81" />
                {Array.from({ length: 60 }, (_, i) => (
                    <circle key={i} cx={i * 67 % 400} cy={72 + i * 13 % 20} r="2" fill={`hsl(${i * 47} 90% 70%)`} />
                ))}
                <ellipse cx="200" cy="140" rx="260" ry="50" fill="#15803d" />
                <ellipse cx="200" cy="140" rx="180" ry="36" fill="#16a34a" />
                <path d="M185 100 H215 L232 130 H168Z" fill="#e7c98f" />
                <circle cx="200" cy="55" r="9" fill="#dc2626" />
                <path d="M194 49 Q200 55 194 62" stroke="#fff" fill="none" />
            </svg>
            <div className="p-5">
                <p className="text-lg font-extrabold">🇮🇳 India vs Australia 🇦🇺</p>
                <p className="text-xs text-slate-300">T20 · Simulated · {new Date().toDateString()}</p>
                <p className="text-xs uppercase tracking-widest text-sky-300 mt-2">
                    {(last?.innings ?? 1) % 2 ? 'India' : 'Australia'} batting · Match {Math.ceil((last?.innings ?? 1) / 2)}
                </p>
                <p className="text-6xl font-extrabold bg-gradient-to-r from-white to-amber-300 bg-clip-text text-transparent">
                    {runs}<span className="text-3xl">/{wickets}</span>
                </p>
                <div className="flex justify-between text-sm mb-2">
                    <span>Overs {Math.floor(legal / 6)}.{legal % 6} / 20</span><span>Run rate {rate}</span>
                </div>
                <div className="h-2 rounded-full bg-white/15">
                    <div className="h-full rounded-full bg-gradient-to-r from-emerald-400 to-amber-300 transition-all" style={{ width: `${legal / 120 * 100}%` }} />
                </div>
                <div className="flex flex-wrap gap-2 mt-4" aria-label="This over">{children}</div>
            </div>
        </section>
    )
}