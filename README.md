# Trek V2 – Reddit Intelligence Platform

A production-grade full-stack application for searching, ranking, caching, and bookmarking Reddit content. Built to demonstrate end-to-end engineering skills for SWE internship roles.

---

## Tech Stack

| Layer      | Technology                                      |
|------------|-------------------------------------------------|
| Backend    | Java 21, Spring Boot 3, Spring Security, JWT    |
| Database   | MySQL 8, Spring Data JPA, Hibernate             |
| Frontend   | React 18, Tailwind CSS, Recharts, Axios         |
| DevOps     | Docker, Docker Compose, Nginx                   |
| Docs       | Swagger / OpenAPI 3                             |
| Testing    | JUnit 5, Mockito                                |

---

## Architecture

```
┌─────────────┐     HTTP      ┌─────────────────────────────────────────┐
│   Browser   │ ◄──────────► │            Nginx (port 3000)             │
│  React SPA  │               │  serves static build + proxies /api/*   │
└─────────────┘               └──────────────┬──────────────────────────┘
                                             │
                                             ▼
                               ┌─────────────────────────┐
                               │   Spring Boot (port 8080) │
                               │                           │
                               │  ┌─────────────────────┐ │
                               │  │  JWT Auth Filter     │ │
                               │  └────────┬────────────┘ │
                               │           │               │
                               │  ┌────────▼────────────┐ │
                               │  │     Controllers      │ │
                               │  │  Auth / Search /     │ │
                               │  │  Bookmarks / Admin   │ │
                               │  └────────┬────────────┘ │
                               │           │               │
                               │  ┌────────▼────────────┐ │
                               │  │      Services        │ │
                               │  │                      │ │
                               │  │  ┌───────────────┐   │ │
                               │  │  │  SearchTrie   │   │ │   ← O(k) autocomplete
                               │  │  │  (custom)     │   │ │
                               │  │  ├───────────────┤   │ │
                               │  │  │  LRU Cache    │   │ │   ← O(1) get/put
                               │  │  │  (LinkedHash) │   │ │
                               │  │  ├───────────────┤   │ │
                               │  │  │  RankingEngine│   │ │   ← Priority Queue
                               │  │  │  (MaxHeap)    │   │ │
                               │  │  └───────────────┘   │ │
                               │  └────────┬────────────┘ │
                               │           │               │
                               │  ┌────────▼────────────┐ │
                               │  │   Reddit Public API  │ │   ← fallback on cache miss
                               │  └─────────────────────┘ │
                               └───────────┬───────────────┘
                                           │
                                           ▼
                               ┌─────────────────────────┐
                               │        MySQL 8           │
                               │  users / roles /         │
                               │  bookmarks /             │
                               │  search_history /        │
                               │  trending_keywords /     │
                               │  refresh_tokens          │
                               └─────────────────────────┘
```

---

## Data Structures Implemented

### Trie (Prefix Tree) — `SearchTrie.java`
- **Insert** O(k), **Search** O(k), **Prefix** O(k + n)
- Stores all user search terms for real-time autocomplete
- Frequency-aware: higher-frequency terms appear first in suggestions

### LRU Cache — `RedditLRUCache.java`
- Backed by `LinkedHashMap` with `accessOrder=true`
- O(1) get and put
- Tracks: hits, misses, evictions, hit ratio
- Configurable capacity via env var `CACHE_SIZE`

### Priority Queue (Max Heap) — `RankingEngine.java`
- Ranks posts by: `(upvotes × 0.5) + (comments × 0.3) + (recency × 0.2)`
- Recency decays over time; posts <1h old get full recency score
- O(n log n) for n posts

### HashMap Analytics
- `TrendingKeyword` table acts as a persistent frequency map
- Top 10 keywords queried with `GROUP BY` + aggregation
- Per-user search history stored for recommendations

---

## Features

- **JWT Authentication** — access + refresh tokens, BCrypt passwords, role-based access
- **Reddit Search Engine** — keyword / subreddit / author search via Reddit public API
- **Trie Autocomplete** — live suggestions as you type (prefix search)
- **LRU Cache** — avoids repeat Reddit API calls; metrics shown in admin
- **Ranking Engine** — weighted score sorts results by quality + freshness
- **Bookmarks** — save, view, remove posts; persisted per user
- **Search History** — per-user history; drives recommendation engine
- **Recommendations** — related keywords and subreddits from search history
- **Admin Dashboard** — users, searches, bookmarks, cache stats, charts
- **Swagger UI** — full API docs at `/swagger-ui.html`

---

## Quick Start

### Prerequisites
- Docker & Docker Compose
- (Optional) Reddit API credentials from https://www.reddit.com/prefs/apps

### 1. Clone and configure

```bash
git clone <your-repo-url> trek-v2
cd trek-v2
cp .env.example .env
# edit .env if needed
```

### 2. Start with Docker Compose

```bash
docker compose up --build
```

| Service   | URL                                    |
|-----------|----------------------------------------|
| Frontend  | http://localhost:3000                  |
| Backend   | http://localhost:8080                  |
| Swagger   | http://localhost:8080/swagger-ui.html  |
| MySQL     | localhost:3306 / db: trekv2            |

### 3. Default credentials

```
Admin:  username=admin   password=admin123
```

---

## Local Development (without Docker)

### Backend
```bash
cd backend
# Start MySQL locally, then:
mvn spring-boot:run
```

### Frontend
```bash
cd frontend
npm install
npm start      # runs on http://localhost:3000
```

---

## API Overview

```
POST   /api/auth/register          Register new user
POST   /api/auth/login             Login → JWT tokens
POST   /api/auth/refresh           Refresh access token
POST   /api/auth/logout            Invalidate refresh token

GET    /api/search?keyword=...     Search Reddit (cached + ranked)
GET    /api/search/suggestions     Trie autocomplete
GET    /api/search/history         User search history
GET    /api/search/recommendations Personalized recommendations

GET    /api/bookmarks              List user bookmarks
POST   /api/bookmarks              Add bookmark
DELETE /api/bookmarks/{postId}     Remove bookmark
GET    /api/bookmarks/{postId}/check Is bookmarked?

GET    /api/admin/dashboard        Admin metrics (ROLE_ADMIN only)
```

Full docs: http://localhost:8080/swagger-ui.html

---

## Running Tests

```bash
cd backend
mvn test
```

Tests cover:
- `SearchTrieTest` — insert, search, prefix, delete, frequency, edge cases
- `RedditLRUCacheTest` — LRU eviction, hit/miss counters, clear, invalidate
- `RankingEngineTest` — upvote/recency ranking, score assignment

---

## Database Schema

```
users            id, username, email, password, enabled, created_at
roles            id, name (ROLE_USER | ROLE_ADMIN)
user_roles       user_id, role_id
refresh_tokens   id, user_id, token, expiry_date
bookmarks        id, user_id, reddit_post_id, post_title, subreddit, ...
search_history   id, user_id, keyword, subreddit, author, search_type, result_count, searched_at
trending_keywords id, keyword, search_count, last_searched
```

---

## Project Structure

```
trek-v2/
├── backend/
│   ├── src/main/java/com/trek/
│   │   ├── config/          SecurityConfig, SwaggerConfig, DataSeeder, WebClientConfig
│   │   ├── controller/      AuthController, SearchController, BookmarkController, AdminController
│   │   ├── dto/             request/response DTOs
│   │   ├── entity/          User, Role, Bookmark, SearchHistory, TrendingKeyword, RefreshToken
│   │   ├── exception/       GlobalExceptionHandler, custom exceptions
│   │   ├── repository/      JPA repositories
│   │   ├── security/        JwtUtils, JwtAuthFilter, UserDetailsImpl
│   │   ├── service/impl/    AuthService, SearchService, BookmarkService, AdminService, RedditApiService
│   │   └── util/
│   │       ├── trie/        SearchTrie, TrieNode
│   │       ├── cache/       RedditLRUCache
│   │       └── ranking/     RankingEngine
│   └── src/test/java/com/trek/util/
│       ├── SearchTrieTest, RedditLRUCacheTest, RankingEngineTest
├── frontend/
│   └── src/
│       ├── components/      Layout, SearchBar, PostCard
│       ├── context/         AuthContext
│       ├── pages/           LoginPage, RegisterPage, SearchPage, BookmarksPage, AdminPage
│       └── services/        api.js (Axios)
├── docker-compose.yml
└── .env.example
```

---

## Resume Talking Points

- Implemented **custom Trie** data structure from scratch for O(k) autocomplete — no external library
- Built **LRU Cache** using `LinkedHashMap` with `accessOrder=true`; tracked hit ratio and evictions
- Designed **ranking algorithm** using Java's `PriorityQueue` (max-heap) with weighted scoring
- Built **REST API** with Spring Boot 3, JWT authentication, refresh tokens, and role-based access control
- Integrated Reddit's public API with reactive `WebClient`, caching, and fallback handling
- Designed **normalized MySQL schema** with proper JPA relationships and lazy loading
- Containerized entire stack (backend, frontend, MySQL) using Docker Compose
- Implemented **analytics** — search frequency tracking via HashMap + persistent trending keywords table
