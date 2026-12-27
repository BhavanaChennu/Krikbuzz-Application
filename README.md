# 🏏 Krikbuzz Live – AI-Powered Real-Time Cricket Match Centre

**Krikbuzz Live** is an AI-powered, real-time cricket match centre designed to bring cricket fans together through live score updates, ball-by-ball commentary, match predictions, interactive leaderboards, fan chat and AI-powered match insights.

The application provides an always-live demo cricket match where fans can follow every delivery, participate in predictions, interact with other fans and ask questions about match statistics.

🌐 **Live Application:** https://krikbuzz-live-13ru.onrender.com

---

## 📌 Project Overview

Cricket fans expect instant score updates, accurate match statistics and engaging match experiences.

Krikbuzz Live addresses this by combining real-time communication, persistent data storage and Artificial Intelligence into a single web application.

The platform uses WebSockets to distribute live ball updates to connected users and provides AI-powered features for commentary, match-related questions and chat moderation.

The application includes a continuously running demo match that automatically generates deliveries, allowing users to experience live cricket functionality without requiring an external cricket data provider.

---

## ✨ Key Features

### 1. 🔐 User Authentication and Authorization
- User registration and login.
- Secure authentication using JWT.
- Role-based access control.
- Separate Fan and Admin roles.
- Protected API endpoints.

### 2. 🏏 Real-Time Live Match Centre
- Live cricket scoreboard.
- Automatic ball-by-ball updates.
- Runs, wickets and overs tracking.
- Run rate calculation.
- Live match statistics.
- Continuously running demo match.

### 3. ⚡ WebSocket-Based Communication
- Real-time ball updates.
- Server-to-client broadcasting.
- Sequence-number-based ball tracking.
- Reconnection support.
- Replay of missed deliveries after reconnecting.

### 4. 🎯 Match Predictions
- Predict the total runs in the upcoming over.
- Three prediction categories:
    - 0–5 runs
    - 6–10 runs
    - 11+ runs
- Predictions lock when the over begins.
- Automatic prediction evaluation.
- Points-based scoring system.

### 5. 🏆 Live Leaderboard
- Displays participating fans.
- Tracks prediction scores.
- Awards points for correct predictions.
- Shows user rankings.

### 6. 💬 Interactive Fan Chat
- Real-time communication between fans.
- Match-specific chat.
- Message rate limiting.
- AI-powered content moderation.
- Blocks abusive messages.

### 7. 🤖 AI-Powered Match Intelligence

**AI Commentary**
- Generates contextual commentary for every delivery.
- Uses ball information to generate match-related descriptions.
- Designed to operate independently of the live scoring pipeline.

**Ask the Match**
- Allows users to ask questions about the ongoing match.
- Retrieves answers using stored match information.
- Supports questions about player performance and match statistics.
- Avoids inventing statistics when information is unavailable.

**AI Chat Moderation**
- Analyzes fan messages.
- Identifies inappropriate or abusive content.
- Prevents abusive messages from being published.

---

## 🛠️ Technology Stack

| Layer | Technology |
|---|---|
| Frontend | React.js |
| Build Tool | Vite |
| Styling | CSS |
| Backend | Java |
| Backend Framework | Spring Boot |
| API Architecture | REST APIs |
| Authentication | JWT |
| Real-Time Communication | WebSockets |
| Database | MySQL |
| AI Integration | LLM API (configured provider) |
| Build Tool | Maven |
| Version Control | Git and GitHub |
| Deployment | Render |
| Containerization | Docker |

---

## 🏗️ System Architecture

Krikbuzz Live follows a client-server architecture.

1. **Frontend Layer:** React provides the user interface and communicates with the backend through REST APIs and WebSockets.
2. **Backend Layer:** Spring Boot handles authentication, match management, predictions, chat and AI services.
3. **Real-Time Layer:** WebSocket connections broadcast live cricket deliveries to connected clients.
4. **Database Layer:** MySQL stores users, match deliveries, predictions and chat messages.
5. **AI Layer:** An external LLM API supports commentary generation, match-related question answering and chat moderation.

### Application Flow

```text
             USER
               |
               v
       REACT FRONTEND
               |
        REST APIs / WebSocket
               |
               v
       SPRING BOOT BACKEND
               |
    +----------+----------+
    |          |          |
    v          v          v
  AUTH      MATCH      AI SERVICES
    |       ENGINE     |
    |          |       +-- Commentary
    |          |       +-- Ask the Match
    |          |       +-- Moderation
    |          |
    |          v
    |      WEBSOCKET HUB
    |          |
    |          v
    |     LIVE FANS
    | 
    v
       MYSQL DATABASE
```

---

## 🔄 Real-Time Ball Delivery Mechanism

Krikbuzz Live uses sequence numbers to maintain the correct order of cricket deliveries.

Each generated delivery is assigned an increasing sequence number.

- The backend stores every delivery.
- New deliveries are broadcast through WebSockets.
- Connected clients receive updates in real time.
- When a client reconnects, it provides its last received sequence number.
- The backend retrieves and sends all missed deliveries in sequence order before continuing with live updates.

This mechanism helps prevent missed ball updates during temporary network interruptions.

---

## 📊 Prediction Scoring System

Users predict the total runs scored in the upcoming over.

| Prediction Result | Points |
|---|---:|
| Exact bucket match | 10 |
| Adjacent bucket | 3 |
| Incorrect prediction | 0 |

Predictions are accepted before the over begins and locked when the over starts.

After the over finishes, predictions are evaluated and leaderboard scores are updated.

---

## 🔌 API Documentation

The application exposes REST endpoints for authentication, match information, predictions, leaderboard, chat and AI interactions.

### Health Check

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Check application health |

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/signup` | Register a new user |
| POST | `/api/auth/login` | Authenticate an existing user |

**Signup Request:**

```json
{
  "name": "John",
  "email": "john@example.com",
  "password": "Password@123"
}
```

**Login Request:**

```json
{
  "email": "john@example.com",
  "password": "Password@123"
}
```

### Match APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/matches` | Retrieve available matches |
| GET | `/api/matches/{id}/balls?since={seq}` | Retrieve deliveries after a sequence number |
| POST | `/api/matches/{id}/simulate` | Trigger match simulation (Admin only) |

### Prediction APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/matches/{id}/predictions` | Submit a prediction |
| GET | `/api/matches/{id}/leaderboard` | Retrieve prediction rankings |

**Prediction Request:**

```json
{
  "innings": 1,
  "over": 5,
  "bucket": "6-10"
}
```

### Fan Chat APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/matches/{id}/chat` | Send a chat message |

**Chat Request:**

```json
{
  "text": "What a fantastic shot!"
}
```

### AI Match Assistant

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/matches/{id}/ask` | Ask questions about the match |

**Request:**

```json
{
  "question": "Who is the top scorer?"
}
```

**Response:**

```json
{
  "answer": "The top scorer is determined from the stored match statistics."
}
```

### WebSocket Connection

```text
/ws?matchId=demo&since=0
```

WebSocket messages contain the ball event type and its sequence number.

---

## 💻 Local Installation and Setup

### Prerequisites

Install the following tools:

- Java Development Kit (JDK 21)
- Node.js and npm
- Maven
- MySQL Server
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/BhavanaChennu/Krikbuzz-App.git
```

```bash
cd Krikbuzz-App
```

### 2. Configure the Database

Create a MySQL database:

```sql
CREATE DATABASE krikbuzz;
```

Configure your database connection in the Spring Boot application configuration.

Set the required database URL, username and password.

### 3. Configure Environment Variables

Configure the credentials required by your application, including:

- Database credentials.
- JWT secret.
- AI provider API key.
- Any other application-specific configuration.

Never commit API keys, passwords or other secrets to GitHub.

Use the environment variable names expected by your application's configuration.

### 4. Start the Backend

Navigate to the backend directory:

```bash
cd krikbuzz
```

Build the application:

```bash
mvn clean install
```

Run the Spring Boot application:

```bash
mvn spring-boot:run
```

### 5. Start the Frontend

Open another terminal:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Start the development server:

```bash
npm run dev
```

The frontend and backend will now be available through their configured local development URLs.

---

## 🚀 Deployment

Krikbuzz Live is deployed using Render.

The deployment uses Docker to build and package the application.

The deployment process includes:

1. Fetching the latest source code from GitHub.
2. Installing frontend dependencies.
3. Building the React frontend.
4. Compiling the Spring Boot backend using Maven.
5. Packaging the application into a Docker image.
6. Deploying the application through Render.

**Live URL:** https://krikbuzz-live-13ru.onrender.com

---

## 🧪 Testing and Validation

The application should be validated across the following areas:

- User registration and login.
- JWT authentication and role authorization.
- Match simulation and score calculations.
- Ball sequence-number generation.
- WebSocket broadcasting.
- Reconnection and missed-ball replay.
- Prediction locking and scoring.
- Leaderboard updates.
- Chat rate limiting and AI moderation.
- AI commentary generation.
- Match-related question answering.
- Responsive user interface.
- API error handling.

---

## 🔮 Future Enhancements

- Redis Pub/Sub for horizontal WebSocket scaling.
- Push notifications for wickets and important match events.
- Progressive Web App (PWA) support.
- Offline scorecard access.
- Voice-based Ask the Match assistant.
- AI-generated innings summaries and match highlights.
- Integration with external live cricket data providers.
- Improved scalability for large numbers of concurrent users.

---

## 🎯 Project Objective

The primary objective of Krikbuzz Live is to demonstrate how modern full-stack development, real-time communication and Artificial Intelligence can be integrated to create an interactive sports application.

The project demonstrates practical knowledge of:

- Full-stack application development.
- REST API development.
- Secure authentication and authorization.
- WebSocket-based real-time systems.
- Database design and persistence.
- AI API integration.
- Error handling and application testing.
- Cloud deployment and Docker.

---

## 👩 Author

GitHub: https://github.com/BhavanaChennu/Krikbuzz-Application

*A smarter, faster and more interactive way to experience cricket.* 🏏