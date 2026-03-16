# API Documentation

Base URL: `http://localhost:8080`

## Authentication

### Google OAuth2

- `GET /auth/login/google`  
  Redirects to Google login.

- `GET /auth/callback`  
  OAuth callback. Returns:

```json
{
  "token": "repo_xxx",
  "expires": "24h"
}
```

### Token Refresh

- `POST /auth/token`  
  Requires Authorization header. Returns a new token.

## Repository API

### Download artifact

- `GET /repo/{groupPath}/{artifact}/{version}/{file}`

Headers:

- `Authorization: Bearer <token>` or Basic auth (`token:<token>`)

Example:

```
GET /repo/com/example/auth-lib/1.0.0/auth-lib-1.0.0.jar
```

### Upload artifact

- `PUT /repo/{groupPath}/{artifact}/{version}/{file}`

```
PUT /repo/com/example/auth-lib/1.0.0/auth-lib-1.0.0.jar
```

Headers:

- `Authorization: Bearer <token>` or Basic auth (`token:<token>`)

### Upload POM

- `PUT /repo/{groupPath}/{artifact}/{version}/{artifact}-{version}.pom`

### Maven metadata

- `GET /repo/{groupPath}/{artifact}/maven-metadata.xml`

## Search API

- `GET /search?q=artifact`

Response:

```json
[
  {
    "groupId": "com.example",
    "artifactId": "auth-lib",
    "latestVersion": "1.2.0"
  }
]
```
