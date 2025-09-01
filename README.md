# Haven

A self-hostable community platform where people can share ideas, discuss them in threaded comments, and stay in sync in real time.

## Features

- **Auth** — Email/password registration or one-click OAuth via GitHub and Google (JWT-based, stateless)
- **Posts & Feed** — Create posts, browse a chronological feed, delete your own posts
- **Nested comments** — Threaded replies up to any depth, with per-comment like counts
- **Likes** — Like/unlike posts and comments; counts update immediately
- **Real-time updates** — WebSocket (STOMP over SockJS) pushes new notifications to connected clients without polling
- **Full-text search** — Post titles and bodies indexed in OpenSearch; fuzzy matching with relevance scoring
- **Notifications** — In-app notification feed with unread badge; optional web push for offline users (VAPID)
- **Self-hostable** — All config via environment variables; DB schema managed with Liquibase; ships as a Docker Compose stack

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Spring Boot 3, Spring Security, Spring WebSocket (STOMP) |
| Database | MySQL 8 + Liquibase migrations |
| Cache | Redis |
| Search | OpenSearch 2 |
| Frontend | Vue 3 / Nuxt 3 (SSR), Pinia, Tailwind CSS |
| Auth | JWT + OAuth2 (GitHub, Google) |
| Notifications | WebSocket + Web Push (VAPID) |
| Deploy | Docker Compose |

## Project Structure

```
haven/
├── backend/          # Spring Boot API
│   ├── src/main/java/com/haven/
│   │   ├── config/       # Security, WebSocket, Redis, OpenSearch config
│   │   ├── controller/   # REST endpoints
│   │   ├── dto/          # Request/response objects
│   │   ├── model/        # JPA entities
│   │   ├── repository/   # Spring Data repositories
│   │   ├── security/     # JWT util, filter, OAuth2 handler
│   │   └── service/      # Business logic
│   └── src/main/resources/
│       ├── application.yml
│       └── db/changelog/ # Liquibase changesets
├── frontend/         # Nuxt 3 app
│   ├── pages/        # Route pages
│   ├── components/   # Reusable UI components
│   ├── composables/  # API helpers, WebSocket, post/comment logic
│   └── stores/       # Pinia stores (auth, notifications)
├── docker-compose.yml
├── .env.example
└── README.md
```

## Setup

### Prerequisites

- Java 17+, Maven 3.8+ (or use the Docker path)
- Node.js 20+
- Docker & Docker Compose (for the full stack)

### Quick start with Docker Compose

```bash
# 1. Copy and fill in your env file
cp .env.example .env
# Edit .env — at minimum set JWT_SECRET and OAuth credentials

# 2. Start everything
docker compose up --build

# Frontend: http://localhost:3000
# Backend API: http://localhost:8080
```

### Running locally (without Docker)

Start MySQL, Redis, and OpenSearch, then:

```bash
# Backend
cd backend
cp ../(.env.example) ../.env   # point vars at local services
mvn spring-boot:run

# Frontend (separate terminal)
cd frontend
npm install
npm run dev
```

### Generating VAPID keys (optional, for web push)

```bash
npx web-push generate-vapid-keys
```

Set `VAPID_PUBLIC_KEY`, `VAPID_PRIVATE_KEY`, and `VAPID_SUBJECT` in your `.env`.

### OAuth app setup

- **GitHub**: Settings → Developer settings → OAuth Apps → New OAuth App  
  Callback URL: `http://localhost:8080/login/oauth2/code/github`

- **Google**: console.cloud.google.com → Credentials → OAuth 2.0 Client  
  Redirect URI: `http://localhost:8080/login/oauth2/code/google`

## API Overview

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/api/auth/register` | — | Register with email/password |
| POST | `/api/auth/login` | — | Login, receive JWT |
| GET | `/api/auth/me` | ✓ | Current user info |
| GET | `/api/posts` | optional | Paginated feed |
| POST | `/api/posts` | ✓ | Create post |
| GET | `/api/posts/:id` | optional | Single post |
| DELETE | `/api/posts/:id` | ✓ | Delete own post |
| POST | `/api/posts/:id/like` | ✓ | Toggle like |
| GET | `/api/posts/:id/comments` | optional | Threaded comments |
| POST | `/api/posts/:id/comments` | ✓ | Add comment/reply |
| POST | `/api/posts/:id/comments/:cid/like` | ✓ | Toggle comment like |
| GET | `/api/search?q=…` | — | Full-text search |
| GET | `/api/notifications` | ✓ | Notification list |
| GET | `/api/notifications/unread-count` | ✓ | Unread badge count |
| POST | `/api/notifications/mark-read` | ✓ | Mark all read |
| POST | `/api/notifications/push-subscription` | ✓ | Register push sub |

## License

MIT
