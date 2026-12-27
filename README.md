# 🏏 Krikbuzz Live – AI-Powered Real-Time Cricket Match Centre

Krikbuzz Live is an AI-powered cricket match centre where fans can follow a simulated India vs Australia T20 match ball by ball, predict the next over, interact through live chat and ask AI-powered questions about match statistics.

🌐 **Live Application:** https://krikbuzz-live-13ru.onrender.com

💻 **GitHub Repository:** https://github.com/BhavanaChennu/Krikbuzz-Application

> **Note:** The cricket match is simulated. Player names are used for realism, and the scores are not real. The application uses free hosting, so the first visit may take a minute or two to load.

## ✨ Features

- **Authentication:** User registration, login, JWT authentication and role-based access control.
- **Live Scoreboard:** Real-time runs, wickets, overs, run rate and ball-by-ball updates.
- **Match Simulation:** Automatically generates a new delivery every 2 seconds.
- **WebSocket Communication:** Live updates, automatic reconnection and replay of missed deliveries.
- **Match Predictions:** Predict the runs scored in the upcoming over.
- **Leaderboard:** Points-based scoring and fan rankings.
- **Fan Chat:** Real-time messaging with rate limiting and AI moderation.
- **AI Commentary:** Generates contextual commentary for every delivery without blocking live updates.
- **Ask the Match:** Answers match-related questions using stored statistics.
- **Responsive UI:** Mobile-friendly navigation, desktop layout and match animations.

## 🛠️ Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React, Vite, Tailwind CSS |
| Backend | Java 21, Spring Boot |
| Database | PostgreSQL, Neon |
| Authentication | JWT, BCrypt |
| Real-time Communication | WebSockets |
| AI Integration | Groq API |
| Testing | JUnit, H2, Node.js |
| Build Tool | Maven |
| Deployment | Docker, Render |
| Version Control | Git, GitHub |

## 🏗️ Architecture

```text
React Frontend
      |
      | REST APIs
      v
Spring Boot Backend
      |
      +------ PostgreSQL Database
      |
      +------ Groq AI API
      |
      +------ WebSocket Hub
                    |
                    v
              Connected Fans

Match Simulator
      |
      v
Save Ball → Broadcast Live Update
```

The React frontend communicates with the Spring Boot backend through REST APIs and WebSockets. PostgreSQL stores application data, while Groq provides AI-powered functionality.

## 📁 Project Structure

```text
Krikbuzz-Application/
│
├── Dockerfile
├── load-test.mjs
│
├── frontend/
│   └── src/
│
└── krikbuzz/
    └── src/main/java/com/krikbuzz/krikbuzz/
        ├── auth/
        ├── match/
        ├── realtime/
        ├── simulator/
        ├── prediction/
        ├── chat/
        └── ai/
```

## 🔌 API Endpoints

All endpoints except health, signup and login require JWT Bearer authentication.

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Application health check |
| POST | `/api/auth/signup` | Register a user |
| POST | `/api/auth/login` | User login |
| GET | `/api/matches` | Get available matches |
| GET | `/api/matches/{id}/balls?since={seq}` | Get ball updates |
| GET | `/api/matches/{id}/predictions/open` | Get open prediction |
| POST | `/api/matches/{id}/predictions` | Submit prediction |
| GET | `/api/matches/{id}/leaderboard` | Get leaderboard |
| GET | `/api/matches/{id}/chat` | Get recent chat messages |
| POST | `/api/matches/{id}/chat` | Send chat message |
| POST | `/api/matches/{id}/ask` | Ask AI about the match |
| POST | `/api/matches/{id}/simulate` | Admin-only ball simulation |

### WebSocket

```text
/ws?matchId=demo&since=0
```

Every ball contains an increasing sequence number (`seq`). Chat messages are also delivered through the WebSocket connection.

### API Response Codes

| Status | Description |
|---|---|
| 401 | Unauthorized or invalid authentication |
| 403 | Admin access required |
| 409 | Duplicate or locked prediction |
| 422 | Chat message blocked |
| 429 | Rate limit exceeded |

## ⚙️ How It Works

### Real-Time Updates and Reconnection

Every delivery receives an increasing sequence number. When a fan reconnects, the application uses the last received sequence number to retrieve missed deliveries and deliver them in order before continuing with live updates.

### AI-Powered Match Intelligence

- Commentary is generated asynchronously using ball information.
- Match-related questions use stored statistics.
- Answers containing unsupported numerical information are rejected.
- AI fallback mechanisms help handle provider failures and rate limits.
- Chat moderation blocks inappropriate messages.

### Prediction Scoring

| Result | Points |
|---|---:|
| Correct prediction bucket | 10 |
| Adjacent bucket | 3 |
| Incorrect prediction | 0 |

Predictions are locked when the over starts and evaluated after the over finishes.

## 🚀 Run Locally

### Prerequisites

- Java 21
- Node.js 22.12+
- PostgreSQL
- Maven
- Groq API key

### 1. Clone the Repository

```bash
git clone https://github.com/BhavanaChennu/Krikbuzz-Application.git

cd Krikbuzz-Application
```

### 2. Configure PostgreSQL

Create a database named `krikbuzz` and configure the following environment variables:

| Variable | Description |
|---|---|
| `DB_URL` | PostgreSQL JDBC URL |
| `DB_USER` | Database username |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET` | JWT signing secret (32+ characters) |
| `GROQ_API_KEY` | Groq API key |
| `PORT` | Backend port (default: 8083) |
| `GROQ_MODEL` | AI model configuration |

### 3. Start the Backend

```bash
cd krikbuzz

.\mvnw.cmd spring-boot:run
```

### 4. Start the Frontend

Open another terminal:

```bash
cd frontend

npm install

npm run dev
```

The frontend runs at `http://localhost:5173` by default.

## 🧪 Testing

Run backend tests:

```bash
cd krikbuzz

.\mvnw.cmd test
```

The project includes tests for scoreboard calculations, authentication, protected APIs, admin authorization, chat moderation and rate limiting.

### WebSocket Load Testing

A Node.js load-testing script simulates 50 concurrent WebSocket clients.

```bash
node load-test.mjs ws://localhost:8083
```

For production:

```bash
node load-test.mjs wss://krikbuzz-live-13ru.onrender.com
```

## ☁️ Deployment

The application is deployed on Render using Docker, with PostgreSQL hosted on Neon.

Deployment steps:

1. Create a PostgreSQL database on Neon.
2. Connect the GitHub repository to Render.
3. Configure the required environment variables.
4. Build and deploy using the Dockerfile.
5. Verify the deployed application and API endpoints.

The Docker build compiles the React frontend and packages it with the Spring Boot backend into a single deployable application.

## ⚠️ Known Limitations

- Currently supports one continuously simulated demo match.
- AI responses depend on available API quotas.
- Free hosting may sleep when inactive.
- WebSocket connections and rate limits are maintained by a single backend instance.
- Large-scale deployment would require Redis Pub/Sub, shared rate limiting and additional backend instances.

## 🔮 Future Enhancements

- Redis-based WebSocket scaling.
- AI-generated innings summaries.
- Push notifications for wickets.
- Offline scorecard using PWA.
- Voice-based Ask the Match.
- Support for multiple live matches.

## 👩‍💻 Developed by

**Bhavana Chennu**

GitHub: https://github.com/BhavanaChennu

*Making cricket more interactive, intelligent and engaging!* 🏏