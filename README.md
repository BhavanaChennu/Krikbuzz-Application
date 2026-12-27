# 🏏 Krikbuzz Live

Krikbuzz Live is an AI-powered, real-time cricket match application that allows fans to follow live scores, receive ball-by-ball updates, predict match outcomes, interact through fan chat and ask AI-powered questions about the match.

## Features

- User registration and login with JWT authentication.
- Live cricket scoreboard with runs, wickets, overs and run rate.
- Real-time ball-by-ball updates using WebSockets.
- Automatic demo match simulation.
- Over-based predictions and scoring.
- Live prediction leaderboard.
- Real-time fan chat with AI moderation.
- AI-generated cricket commentary.
- Ask the Match – AI-powered match question answering.

## Technology Stack

- **Frontend:** React.js, Vite, CSS
- **Backend:** Java, Spring Boot
- **Database:** PostgreSQL
- **Authentication:** JWT
- **Real-time Communication:** WebSockets
- **AI Integration:** LLM API
- **Build Tool:** Maven
- **Deployment:** Render, Docker
- **Version Control:** Git, GitHub

## Architecture

React Frontend → Spring Boot REST APIs / WebSockets → PostgreSQL Database and AI Services.

## Live Application

https://krikbuzz-live-13ru.onrender.com

## Run Locally

**Backend:**
```bash
cd krikbuzz
mvn spring-boot:run
```

**Frontend:**
```bash
cd frontend
npm install
npm run dev
```

Configure your PostgreSQL credentials, JWT secret and AI API key before starting the application.

## Developer

**Bhavana Chennu**

B.Tech – Computer Science and Engineering

GitHub: https://github.com/BhavanaChennu

---

Built with ❤️ for cricket fans. 🏏