# Krikbuzz Live – System Architecture

## 1. Project Overview

**Krikbuzz Live** is an AI-powered, real-time cricket match centre that allows users to follow a simulated India vs Australia T20 match through live scores, ball-by-ball updates, AI-generated commentary, match predictions, and interactive fan chat.

The application combines real-time communication, backend processing, database storage, and AI integration to provide an interactive cricket experience.

> **Important:** The current match is simulated. Player names are used for realism; the displayed scores are not official live cricket scores.

### Main Features

- User registration and login with JWT authentication.
- Live scoreboard with runs, wickets, overs, and run rate.
- Automatic ball-by-ball match simulation.
- Real-time updates using WebSockets.
- Reconnection support with missed-delivery replay.
- Upcoming-over run predictions.
- Points-based prediction leaderboard.
- Real-time fan chat with rate limiting and AI moderation.
- AI-generated ball-by-ball commentary.
- Ask the Match feature for match-related questions.
- Responsive user interface.

---

## 2. Technology Stack

| Layer | Technology |
|---|---|
| Frontend | React, Vite |
| Styling | Tailwind CSS |
| Backend | Java 21, Spring Boot |
| Database | PostgreSQL |
| Database Hosting | Neon |
| Authentication | JWT, BCrypt |
| Real-time Communication | WebSockets |
| AI Integration | Groq API |
| Testing | JUnit, H2, Node.js |
| Build Tool | Maven |
| Deployment | Docker, Render |
| Version Control | Git, GitHub |

---

## 3. High-Level System Architecture

The application follows a frontend-backend architecture.

The React frontend communicates with the Spring Boot backend through REST APIs and WebSockets. PostgreSQL stores application data, while the Groq API provides AI-powered functionality.

```mermaid
flowchart TB
    U[User / Cricket Fan]

    subgraph FRONTEND["Frontend - React + Vite"]
        UI[User Interface]
        AUTH[Authentication]
        SCORE[Live Scoreboard]
        PRED[Prediction Interface]
        CHAT[Fan Chat]
        ASK[Ask the Match]
    end

    subgraph BACKEND["Backend - Java 21 + Spring Boot"]
        API[REST API Controllers]
        SEC[JWT Security]
        SIM[Match Simulator]
        WS[WebSocket Handler]
        PRED_S[Prediction Service]
        CHAT_S[Chat Service]
        AI[AI Services]
    end

    DB[(PostgreSQL - Neon)]
    GROQ[Groq API]

    U --> UI
    UI --> AUTH
    UI --> SCORE
    UI --> PRED
    UI --> CHAT
    UI --> ASK

    AUTH --> API
    SCORE --> API
    PRED --> API
    CHAT --> API
    ASK --> API

    API --> SEC
    API --> PRED_S
    API --> CHAT_S
    API --> AI

    SIM --> DB
    SIM --> WS
    WS <--> SCORE
    WS <--> CHAT

    API <--> DB
    PRED_S <--> DB
    CHAT_S <--> DB
    AI <--> GROQ
    AI --> DB
```

### Architecture Explanation

1. The user interacts with the React frontend.
2. REST APIs handle registration, login, predictions, chat, and match-related requests.
3. JWT authentication protects authorized operations.
4. The match simulator generates deliveries automatically.
5. WebSockets distribute real-time match updates to connected clients.
6. PostgreSQL stores match and application information.
7. Groq API provides AI-powered commentary and match-related responses.

---

## 4. Frontend Architecture

The frontend is developed using React, Vite, and Tailwind CSS.

React manages the user interface and application interactions. Vite provides the development and build environment, while Tailwind CSS is used for responsive styling.

### Frontend Responsibilities

- User registration and login.
- Authentication state management.
- Displaying match information.
- Updating the scoreboard in real time.
- Showing ball-by-ball commentary.
- Submitting predictions.
- Displaying leaderboard information.
- Real-time fan chat.
- Sending questions to the Ask the Match feature.
- Responsive layouts for desktop and mobile devices.

### Frontend Communication

The frontend communicates with the backend through:

- **REST APIs:** For authentication, match data, predictions, leaderboard, chat history, and AI questions.
- **WebSockets:** For receiving real-time ball updates and chat messages.

---

## 5. Backend Architecture

The backend is developed using Java 21 and Spring Boot.

It handles business logic, authentication, match simulation, database operations, WebSocket communication, predictions, chat, and AI integration.

### Main Backend Modules

| Module | Responsibility |
|---|---|
| `auth/` | User registration, login, and authentication |
| `match/` | Match information, ball data, and scoreboard-related logic |
| `realtime/` | WebSocket connections and real-time event delivery |
| `simulator/` | Automatic cricket delivery generation |
| `prediction/` | Prediction submission and leaderboard functionality |
| `chat/` | Fan chat and message moderation |
| `ai/` | AI commentary and match-related question processing |

### Backend Processing Flow

1. A request arrives from the frontend.
2. Spring Boot routes it to the appropriate backend component.
3. Authentication and authorization are checked where required.
4. Business logic is executed.
5. Data is retrieved from or stored in PostgreSQL.
6. The backend returns the response or publishes a real-time event.

---

## 6. Database Architecture

**Database: PostgreSQL**

**Database Hosting: Neon**

PostgreSQL is used to store application data and support match-related operations.

### Main Logical Data Areas

- User and authentication information.
- Match information.
- Ball-by-ball delivery information.
- Prediction records.
- Leaderboard-related information.
- Fan chat messages.

The database stores match deliveries with an increasing sequence number (`seq`). This sequence number is important for recovering missed updates when a WebSocket client reconnects.

### Database Design Considerations

- Persistent storage for application data.
- Structured relational data.
- Match-specific delivery records.
- Sequence-based delivery recovery.
- Database-backed match statistics for AI question answering.

> The exact table definitions, column names, primary keys, and foreign-key relationships should match the actual PostgreSQL schema and entity mappings in the repository.

---

## 7. Authentication and Authorization

Krikbuzz Live uses JWT-based authentication and BCrypt password hashing.

### Authentication Process

1. A user submits registration details.
2. The backend securely hashes the password using BCrypt.
3. The user logs in using their credentials.
4. The backend validates the credentials.
5. A JWT is issued after successful authentication.
6. The frontend uses the token when accessing protected APIs.
7. The backend validates the token before allowing protected operations.

```mermaid
sequenceDiagram
    actor User
    participant Frontend
    participant Backend
    participant Database

    User->>Frontend: Enter login credentials
    Frontend->>Backend: POST /api/auth/login
    Backend->>Database: Find user
    Database-->>Backend: User information
    Backend->>Backend: Verify password using BCrypt
    Backend->>Backend: Generate JWT
    Backend-->>Frontend: Authentication response + JWT
    Frontend-->>User: Open authenticated application

    Frontend->>Backend: Request protected API with JWT
    Backend->>Backend: Validate JWT and permissions
    Backend-->>Frontend: Return authorized response
```

### Security Features

- JWT-based authentication.
- BCrypt password hashing.
- Role-based authorization.
- Protected API endpoints.
- Admin-only match simulation endpoint.

---

## 8. Real-Time Match Simulation

The match simulator automatically generates a new cricket delivery every **2 seconds**.

Each generated delivery contains match information such as:

- Batter
- Bowler
- Runs
- Extra runs
- Extra type
- Wicket status
- Over and ball information
- Commentary
- Increasing delivery sequence number

### Simulation Workflow

1. The simulator generates a delivery.
2. Delivery information is processed by the backend.
3. Commentary is generated through the AI commentary functionality.
4. The delivery is published through the real-time communication layer.
5. Connected frontend clients receive the update.
6. The scoreboard displays the latest match information.

```mermaid
flowchart TD
    A[Match Simulator] --> B[Generate Delivery]
    B --> C[Process Runs, Extras and Wicket]
    C --> D[Generate AI Commentary]
    D --> E[Publish Ball Event]
    E --> F[WebSocket Handler]
    F --> G[Connected Clients]
    G --> H[Update Live Scoreboard]
```

The simulator provides continuous match activity without depending on an external live cricket data provider.

---

## 9. WebSocket Architecture

WebSockets are used to provide real-time communication between the backend and frontend.

Unlike repeated HTTP polling, WebSockets maintain a persistent connection that allows the backend to push updates to connected clients.

### WebSocket Endpoint

`/ws?matchId=demo&since=0`

### Real-Time Events

The application distributes:

- Ball-by-ball match updates.
- Live chat messages.

### Reconnection and Missed Delivery Recovery

Krikbuzz Live includes sequence-based recovery.

Every ball event contains an increasing `seq` value.

When a client disconnects and reconnects:

1. The frontend remembers the last received sequence number.
2. The client reconnects with its last received sequence.
3. The backend retrieves deliveries after that sequence.
4. Missed deliveries are replayed in order.
5. The client continues receiving new live events.

```mermaid
sequenceDiagram
    participant Client
    participant WebSocket
    participant Backend
    participant Database

    Client->>WebSocket: Connect with matchId and since=100
    WebSocket->>Backend: Establish connection
    Backend->>Database: Retrieve deliveries after seq 100
    Database-->>Backend: Missed deliveries
    Backend-->>Client: Replay missed deliveries in order
    Backend-->>Client: Continue live ball events
    Note over Client,Backend: Client can recover missed updates after reconnection
```

This mechanism improves continuity when a user's internet connection is temporarily interrupted.

---

## 10. AI Integration Architecture

Krikbuzz Live integrates the Groq API for AI-powered functionality.

### AI Features

**1. AI Ball-by-Ball Commentary**

The application generates contextual commentary for simulated cricket deliveries. Commentary processing is asynchronous so that AI response generation does not unnecessarily block live match updates.

**2. Ask the Match**

Users can ask match-related questions. The backend uses stored match statistics to provide relevant answers through AI integration.

### AI Processing Flow

```mermaid
flowchart TD
    A[Match Event or User Question] --> B[AI Backend Module]
    B --> C{Request Type}
    C -->|Ball Commentary| D[Prepare Delivery Context]
    C -->|Ask the Match| E[Retrieve Match Statistics]
    D --> F[Groq API]
    E --> F
    F --> G[Generate AI Response]
    G --> H[Return or Publish Response]
```

AI functionality is used to improve user interaction and provide contextual match information.

---

## 11. Prediction and Leaderboard Architecture

Krikbuzz Live includes a prediction feature that allows users to predict the runs scored in an upcoming over.

### Prediction Workflow

1. The user selects a prediction option.
2. The frontend sends the prediction to the backend.
3. The backend validates the request.
4. The prediction is stored in PostgreSQL.
5. The application processes prediction results.
6. Points are reflected in the leaderboard.

### Leaderboard

The leaderboard displays user rankings based on prediction points.

The backend provides match-specific leaderboard information through the REST API.

---

## 12. Fan Chat Architecture

The fan chat feature allows users to interact during the match.

### Features

- Sending and receiving chat messages.
- Real-time message delivery through WebSockets.
- Chat history retrieval.
- Message rate limiting.
- AI-based message moderation.

### Chat Workflow

1. The user submits a chat message.
2. The backend validates and processes the message.
3. Rate limiting and moderation checks are applied.
4. Accepted messages are stored.
5. Chat updates are distributed to connected users through WebSockets.

---

## 13. REST API Architecture

The backend exposes REST APIs for application functionality.

### Authentication APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/signup` | Register a user |
| POST | `/api/auth/login` | Authenticate a user |

### Match APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Health check |
| GET | `/api/matches` | Retrieve matches |
| GET | `/api/matches/{id}/balls?since={seq}` | Retrieve ball deliveries |
| POST | `/api/matches/{id}/simulate` | Trigger match simulation (admin only) |

### Prediction APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/matches/{id}/predictions/open` | Retrieve open predictions |
| POST | `/api/matches/{id}/predictions` | Submit a prediction |
| GET | `/api/matches/{id}/leaderboard` | Retrieve leaderboard |

### Chat and AI APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/matches/{id}/chat` | Retrieve chat history |
| POST | `/api/matches/{id}/chat` | Submit a chat message |
| POST | `/api/matches/{id}/ask` | Ask a match-related question |

### Important HTTP Status Codes

| Status Code | Meaning |
|---|---|
| 401 | Unauthorized or invalid authentication |
| 403 | Admin access required |
| 409 | Duplicate or locked prediction |
| 422 | Chat message blocked |
| 429 | Rate limit exceeded |

All APIs other than the health check and signup/login require JWT authentication.

---

## 14. Testing Architecture

Testing is performed using JUnit, H2, and Node.js-based testing utilities.

### Testing Areas

- Authentication functionality.
- Protected API access.
- Admin authorization.
- Match and scoreboard logic.
- Prediction functionality.
- Chat moderation.
- Rate limiting.
- Real-time communication and delivery recovery.

### Load Testing

The project includes a Node.js load-testing script:

`load-test.mjs`

It is used to test WebSocket connections with multiple concurrent clients.

---

## 15. Deployment Architecture

The application is deployed using Docker and Render, with Neon PostgreSQL as the hosted database.

### Deployment Components

| Component | Platform |
|---|---|
| Application Hosting | Render |
| Containerization | Docker |
| Database Hosting | Neon PostgreSQL |
| Source Code | GitHub |

### Deployment Workflow

1. The source code is maintained in GitHub.
2. Docker builds the frontend and backend application.
3. The React frontend is built using Vite.
4. The Spring Boot backend is packaged into the deployable application.
5. The Docker image is deployed on Render.
6. The backend connects to the Neon PostgreSQL database.

```mermaid
flowchart TD
    A[GitHub Repository] --> B[Docker Build]
    B --> C[Build React Frontend]
    C --> D[Build Spring Boot Backend]
    D --> E[Package Application]
    E --> F[Deploy on Render]
    F --> G[Application Running]
    G <--> H[(Neon PostgreSQL)]
    G <--> I[Groq API]
    G <--> J[Frontend Users]
```

### Live Project

- **Application:** https://krikbuzz-live-13ru.onrender.com
- **GitHub:** https://github.com/BhavanaChennu/Krikbuzz-Application

Note: Render's free hosting may take a short time to wake up after inactivity.

---

## 16. Scalability and Performance Considerations

The current implementation is designed as a functional project deployment.

For larger-scale usage, additional infrastructure improvements would be required.

### Current Considerations

- WebSocket connections are managed by the backend.
- Match updates are delivered through persistent connections.
- Sequence-based replay helps recover missed deliveries.
- AI commentary is processed asynchronously.
- Chat requests are rate-limited.

### Future Scalability Improvements

- Redis Pub/Sub for distributing real-time events across multiple backend instances.
- Shared rate limiting for distributed deployments.
- Multiple backend instances behind a load balancer.
- Improved database indexing and query optimization.
- Caching frequently accessed match information.

---

## 17. Limitations and Future Enhancements

### Current Limitations

- The current match is simulated rather than connected to official live cricket feeds.
- The application currently focuses on a demo match.
- AI functionality depends on external API availability and usage limits.
- Free hosting may introduce cold-start delays.

### Planned Enhancements

1. Support multiple live and upcoming matches.
2. Integrate a reliable external cricket data provider.
3. Add advanced player and team statistics.
4. Generate AI-powered innings summaries.
5. Introduce wicket and match notifications.
6. Add voice-based Ask the Match functionality.
7. Improve scalability using Redis-based event distribution.
8. Explore Progressive Web App support.

---

## 18. Conclusion

Krikbuzz Live demonstrates how a modern full-stack application can combine Java Spring Boot, React, PostgreSQL, WebSockets, and AI integration to deliver an interactive real-time cricket experience.

The project brings together authentication, automated match simulation, real-time communication, prediction systems, fan interaction, and AI-powered features in one application.

Its architecture also provides a foundation for future improvements such as multiple match support, external cricket data integration, and scalable real-time infrastructure.