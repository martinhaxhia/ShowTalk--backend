# ShowTalk Backend

Spring Boot backend for ShowTalk, a platform for discussing TV programs.

Currently implemented:
- Registration and login with JWT authentication.
- Current-user endpoint.
- Program creation, reading, updating and deletion.
- Program pagination and filtering by status.
- Moderator authorization for program writes.

Comments, likes, bad-word validation, and complete error handling
are still in progress. Real-time features and polls belong to Part 2.

## Prerequisites

- Java 21
- Docker with Docker Compose
- Git

Use the included Maven wrapper; a separate Maven installation is not required.

## Local setup

### 1. Configure the database credentials

Create a `.env` file in the project root:

```dotenv
POSTGRES_USER=showtalk_user
POSTGRES_PASSWORD=replace-with-your-local-password
```

Replace the example password with your own local value.
Use unquoted values because Spring also reads this file as properties.

| Variable | Purpose |
|---|---|
| POSTGRES_USER | PostgreSQL username |
| POSTGRES_PASSWORD | PostgreSQL password |

The database name is `showtalk`, and the local port is `5432`.

Keep `.env` and generated JWT private keys out of Git.

### 2. Start PostgreSQL

```bash
docker compose up -d
docker compose ps
```

The current Compose file uses a machine-specific storage path:
`/Users/jori/myVolume/postgres_data`.

Before running on another computer, adapt that mount or replace it
with the declared `postgres_data` named volume.

### 3. Start the backend

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

The application reads the root `.env` file.
Flyway applies database migrations from
`src/main/resources/db/migration`.

Base URL:

```text
http://localhost:8080
```

Local JWT keys are generated in `.local-keys` when missing.

## Register and get a token

Send:

```http
POST /api/auth/register
Content-Type: application/json
```

Example body using local test credentials:

```json
{
  "username": "demo_user",
  "email": "demo@example.com",
  "password": "local-demo-password"
}
```

New accounts receive the USER role.

To log in:

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "email": "demo@example.com",
  "password": "local-demo-password"
}
```

The response contains `accessToken` and user details.

For protected requests, send:

```http
Authorization: Bearer <accessToken>
```

In Postman, select Authorization → Bearer Token and paste only
the token value.


For now, register a local test account. To test moderator endpoints,
promote that account in the local database, then log in again:

```bash
docker compose exec db sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB"'
```

```sql
UPDATE app_user
SET role = 'MODERATOR'
WHERE email = 'demo@example.com';
```

Exit the database console with `\q`.

## Available endpoints

| Method | Endpoint | Access |
|---|---|---|
| POST | /api/auth/register | Public |
| POST | /api/auth/login | Public |
| GET | /api/users/me | Authenticated |
| GET | /api/programs | Public |
| GET | /api/programs/{id} | Public |
| POST | /api/programs | Moderator |
| PUT | /api/programs/{id} | Moderator |
| DELETE | /api/programs/{id} | Moderator |

### Pagination and status filtering

Example:

```http
GET /api/programs?status=LIVE&page=0&size=20
```

- Page numbers start at 0.
- Default page size: 20.
- Maximum page size: 100.
- Supported statuses: UPCOMING, LIVE, ARCHIVED.
- Status is calculated from the program's start and end times.

## Tests

Run:

```bash
./mvnw verify
```

Docker must be running for tests that use Testcontainers.

The complete Part 1 test coverage is still in progress.



