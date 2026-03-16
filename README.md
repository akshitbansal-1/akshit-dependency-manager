# Repo Server

Production-ready dependency repository server with Maven-compatible layout for Gradle and sbt.

## Features

- Maven repository layout (`/repo/{group}/{artifact}/{version}/{file}`)
- Upload and download artifacts (JAR/POM)
- Maven metadata discovery
- Google OAuth2 login + JWT tokens
- Token authentication (Bearer or Gradle Basic auth with username `token`)
- PostgreSQL metadata storage
- S3-compatible artifact storage (MinIO)
- Rate limiting and immutable artifacts
- Optional Maven Central proxy caching

## Quick Start (Docker)

```bash
cd repo-server
gradle wrapper --gradle-version 8.8
./gradlew bootJar
docker-compose up --build
```

Service endpoints:

- Repository: `http://localhost:8080/repo`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- MinIO Console: `http://localhost:9001`

## Google OAuth2

Set these environment variables in `docker-compose.yml` or your shell:

- `GOOGLE_CLIENT_ID`
- `GOOGLE_CLIENT_SECRET`
- `JWT_SECRET` (used to sign tokens)

Login flow:

1. Open `http://localhost:8080/auth/login/google`
2. After Google login, you'll receive a JSON response with `token` and `expires`.

## Token Authentication

Use the JWT from `/auth/login/google` for all repository requests.

### Bearer token

```
Authorization: Bearer <token>
```

### Gradle Basic auth

Gradle sends Basic auth with username `token` and password `<token>`.

## Publish Artifacts

Use the provided CLI:

```bash
export REPO_TOKEN=<token>
./scripts/repoctl publish \
  --group com.example \
  --artifact auth-lib \
  --version 1.0.0 \
  --file auth-lib-1.0.0.jar
```

## Gradle Setup

```gradle
repositories {
    maven {
        url = uri("http://localhost:8080/repo")
        credentials {
            username = "token"
            password = System.getenv("REPO_TOKEN")
        }
    }
}
```

## sbt Setup

```scala
resolvers += "internal" at "http://localhost:8080/repo"
```

## Optional Maven Central Proxy

Enable proxy caching with:

```
PROXY_ENABLED=true
PROXY_BASE_URL=https://repo1.maven.org/maven2
```

## Development

```bash
gradle bootRun
```

Database migrations are in `migrations/` and `src/main/resources/db/migration/`.

## API Documentation

See `docs/api.md`.
