# Exam Platform — Backend

REST API for an **online exam platform**. Admins build a question bank, assemble exams, and share
each published exam through a public link; candidates take the exam in the browser without an
account, under proctoring rules, and admins grade and review the attempts.

The web app (admin panel and exam-taking) is [`exam-fe`](https://github.com/aligulmaliyev/exam-fe).

## Features

- **Admin authentication** – JWT access and refresh tokens; the first admin is created on startup
  from `ADMIN_EMAIL` / `ADMIN_PASSWORD`.
- **Question bank** – eight question types (multiple choice, multi-select, true/false, fill in the
  blank, short answer, essay, matching, ordering) with difficulty levels.
- **Exams** – draft, publish, close, reopen and duplicate; each published exam gets a
  public token for its link.
- **Public attempts** – candidates start an attempt from the public link, save answers as they go,
  and submit; attempts are submitted automatically when time runs out.
- **Proctoring** – the client reports events (leaving fullscreen, switching tabs, copy/paste…) and
  admins see a proctoring report per attempt.
- **Grading** – automatic scoring of objective questions and manual grading of open answers.
- **Dashboard** – statistics for admins.
- **Database migrations** with Liquibase; Actuator health endpoint; OpenAPI docs.

## Tech stack

- Java 21, [Spring Boot 3.2](https://spring.io/projects/spring-boot) (Web, Data JPA, Security,
  Validation, Actuator)
- PostgreSQL, Liquibase
- JJWT, MapStruct, Hypersistence Utils
- springdoc-openapi (Swagger UI)
- Gradle

## Getting started

### With Docker Compose

```bash
cp .env.example .env     # set JWT_SECRET and ADMIN_PASSWORD
docker compose up --build
```

The API runs at `http://localhost:8080/api/v1` and Swagger UI at
`http://localhost:8080/api/v1/swagger-ui.html` (with the `local` profile).

### Locally with Gradle

Requirements: JDK 21 and PostgreSQL.

```bash
cp .env.example .env
docker compose up -d postgres
./gradlew bootRun
```

Settings are read from the environment and from `.env` (via spring-dotenv).

## Configuration

See [`.env.example`](.env.example).

| Variable | Description |
|----------|-------------|
| `SERVER_PORT` | HTTP port (default `8080`) |
| `SPRING_PROFILES_ACTIVE` | `local` (SQL logging, Swagger) or `prod` (Swagger off) |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASS` | PostgreSQL connection |
| `JWT_SECRET` | Secret used to sign tokens (at least 32 bytes) |
| `JWT_EXPIRES_IN`, `JWT_REFRESH_EXPIRES_IN` | Token lifetimes in milliseconds |
| `ADMIN_FRONTEND_URL`, `PUBLIC_FRONTEND_URL` | Allowed CORS origins |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Admin account created on first start |

## Build and test

```bash
./gradlew build          # compile, test and package the JAR
```

## License

[MIT](LICENSE)
