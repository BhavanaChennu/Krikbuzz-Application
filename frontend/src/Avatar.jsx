export default function Avatar({ name, size = 'w-12 h-12' }) {
    const hue = [...name].reduce((n, c) => n + c.charCodeAt(0) * 7, 0) % 360
    const jersey = `hsl(${hue} 75% 45%)`
    return (
        <svg viewBox="0 0 64 64" aria-hidden="true" className={`${size} shrink-0 rounded-full ring-2 ring-white/40`}
             style={{ background: `hsl(${hue} 60% 20%)` }}>
            <path d="M8 64 Q10 40 32 40 Q54 40 56 64Z" fill={jersey} />
            <path d="M25 40 L32 48 L39 40Z" fill="#fff" />
            <circle cx="32" cy="27" r="13" fill="#c68a62" />
            <path d="M18 25 Q19 9 32 9 Q45 9 46 25 Z" fill={jersey} />
            <rect x="30" y="22" width="21" height="4" rx="2" fill={jersey} />
            <circle cx="27" cy="30" r="1.6" fill="#222" /><circle cx="37" cy="30" r="1.6" fill="#222" />
            <path d="M27 35 Q32 38 37 35" stroke="#5a3525" strokeWidth="1.5" fill="none" />
            <text x="32" y="60" textAnchor="middle" fontSize="11" fontWeight="800" fill="#fff">
                {name.split(' ').map(w => w[0]).join('')}
            </text>
        </svg>
    )
}