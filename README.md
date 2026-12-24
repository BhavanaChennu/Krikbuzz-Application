# Krikbuzz Live
A real-time simulated cricket match centre with AI.

Live link: (add after deployment)

## Stack
Java 21, Spring Boot, WebSocket, PostgreSQL, React, Tailwind, Groq

## Run locally
1. Create a PostgreSQL database named `krikbuzz`.
2. Set `DB_PASSWORD`, `JWT_SECRET` (32+ characters) and `GROQ_API_KEY`.
3. Run `KrikbuzzApplication` (port 8083).
4. In `frontend`: `npm install` then `npm run dev`.

## How it works
- Reconnect: the client sends its last `seq`; missed balls are queued before live ones.
- No invented stats: Java calculates every number; the AI only classifies the question.
- Predictions: only the next over is open. 10 points for the right bucket, 3 for the adjacent one.

## Limits at large scale
One server holds all sockets, rate limits are in memory, and publishing is synchronized.
Next steps would be Redis pub/sub and more instances.