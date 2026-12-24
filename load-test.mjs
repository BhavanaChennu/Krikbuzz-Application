const base = process.argv[2] || 'ws://localhost:8083'
const seen = new Map()
let open = 0
for (let i = 0; i < 50; i++) {
    const ws = new WebSocket(`${base}/ws?matchId=demo&since=999999999`)
    ws.onopen = () => open++
    ws.onmessage = e => {
        const m = JSON.parse(e.data)
        if (m.type !== 'ball' || open < 50) return
        seen.set(m.seq, [...(seen.get(m.seq) || []), Date.now()])
    }
}
setTimeout(() => {
    const rows = [...seen.values()].slice(1, -1)
    console.log('connected', open, 'balls', rows.length,
        'missed by someone', rows.filter(t => t.length < 50).length,
        'max gap ms', Math.max(0, ...rows.map(t => Math.max(...t) - Math.min(...t))))
    process.exit()
}, 30000)