# BlogNest

**BlogNest** is a fullstack blog platform built for Kyrgyzstan. It supports three languages (Kyrgyz, Russian, English) and lets users publish posts, follow favorite authors, and read a personal feed. This is a diploma project.

## Features

- **JWT authentication** — register and login with a secure token (no sessions)
- **Post management** — create, edit, and delete posts
- **Comments** — discuss posts
- **Likes** — like any post
- **Search** — find posts by name
- **Language filter** — read posts in KY, RU, or EN
- **Reading time** — estimated reading time is shown for every post
- **Author analytics** — view count, like count, and average reading time per author
- **Follow authors and My Feed** — follow writers and read posts only from them
- **Swagger API docs** — interactive REST API documentation
- **Dark design** — modern dark UI

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot |
| Security | Spring Security + JWT |
| Database | Spring Data JPA, MySQL |
| Frontend | Angular, TypeScript |

## Project Structure

```
Blog-Server/
├── blogServer/                  # Spring Boot backend
│   └── src/main/java/com/codeNurbek/blogserver/
│       ├── config/              # OpenAPI (Swagger) configuration
│       ├── controller/          # REST controllers (Auth, Post, Comment, Follow)
│       ├── dto/                 # request/response objects
│       ├── entity/              # JPA entities (User, Post, Comment, Follow)
│       ├── repository/          # Spring Data JPA repositories
│       ├── security/            # JWT filter, SecurityConfig, JwtUtil
│       └── service/             # business logic
└── blogWeb/                     # Angular frontend
    └── src/app/
        ├── components/          # shared components (author-follow)
        ├── model/               # TypeScript models (post, follow, analytics)
        ├── pages/               # pages (feed, login, register, create-post,
        │                        #   edit-post, view-post, view-all, search,
        │                        #   author-profile, analytics)
        ├── service/             # API services, auth guard and interceptor
        └── util/                # reading-time helper
```

## How to Run

### 1. Database

Create a MySQL database named `blog_server` on `localhost:3306`.

### 2. Backend secrets

Create the file `blogServer/src/main/resources/application-local.properties` (it is git-ignored) and put your own values there:

```properties
spring.datasource.password=your-mysql-password
app.jwt.secret=your-long-random-jwt-secret
```

Do not commit real secrets to git.

### 3. Start the backend

```bash
cd blogServer
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

The backend starts on port **8080**. Swagger UI: http://localhost:8080/swagger-ui.html

### 4. Start the frontend

```bash
cd blogWeb
npm install
npm start
```

Open http://localhost:4200 in your browser.

## API Overview

| Group | Base path | Description | Auth required |
|---|---|---|---|
| Auth | `/api/auth` | Register and login, returns JWT token | No |
| Posts | `/api/post` | Create/edit/delete posts, likes, search, language filter, feed, analytics | Partly (reading is public, writing needs JWT) |
| Comments | `/api/comments` | Create and read comments | Partly (reading is public, writing needs JWT) |
| Follows | `/api/follows` | Follow/unfollow authors, check follow status | Yes |

Full interactive documentation is available in Swagger UI after starting the backend.

## Author

**Nurbek Mamasaliev** — Computer Engineering, COMSE-23
