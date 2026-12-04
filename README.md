# ShowTalk Backend

Spring Boot backend for discussing TV programs. Part 1 includes authentication,
program management, comments and like/unlike toggling.

## Implemented features

- Registration and login with BCrypt passwords and signed JWT access tokens.
- Current-user profile, without exposing password hashes.
- Program creation, reading, updating and deletion. Program titles are unique.
- Moderator-only program writes; updates and deletion check program ownership.
- Program pagination and filtering by UPCOMING, LIVE or ARCHIVED status.
- Comments of 1–300 characters; new comments require a live program.
- Paginated comment responses with author username and like count.
- Comment deletion by its author or the moderator who owns the program.
- Like/unlike toggling for the authenticated user.
- Consistent JSON errors for handled application errors and security 401/403 errors.
- PostgreSQL schema and sample data managed by Flyway.
- Configurable CORS, read-only transactions for reads, and service logging.
- Swagger examples and bearer-token authorization.

Bad-word filtering is handled by the frontend, as agreed with the manager.
Backend text validation still rejects blank comments and comments over 300 characters.
Polls, WebSocket/STOMP and Kafka are Part 2 work.

## Local setup

Requires Java 21, Docker with Compose, and Git. Use the included Maven wrapper.

Create a `.env` file in the project root:

```dotenv
POSTGRES_USER=showtalk_user
POSTGRES_PASSWORD=replace-with-your-local-password
```

Use unquoted values because Spring also reads this file as properties.
Keep `.env` and generated private keys out of Git.

The Compose file currently stores database data at
`/Users/jori/myVolume/postgres_data`. On another computer, change this mount
or use the declared `postgres_data` named volume before starting Docker.

```bash
docker compose up -d
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

The API runs at `http://localhost:8080`. PostgreSQL uses port `5432` and the
`showtalk` database. Missing local JWT keys are generated in `.local-keys`.

Flyway runs `V1__init.sql` and `V2__seed_data.sql` on a fresh database.
The seed creates a moderator, two viewers, three programs, comments and likes.
Seed program times are relative to when the migration runs; they are not refreshed
on every startup. Do not edit migrations already applied to a database; use a new
versioned migration for later changes.

## Register, log in and authorize

Register with `POST /api/auth/register`:

```json
{
  "username": "demo_user",
  "email": "demo@example.com",
  "password": "LocalDemo123!"
}
```

New accounts receive the USER role. Both registration and login currently return
`200 OK` with `accessToken` and `user`.

Log in with `POST /api/auth/login`:

```json
{
  "email": "demo@example.com",
  "password": "LocalDemo123!"
}
```

Protected requests need `Authorization: Bearer <accessToken>`.
The password above belongs only to the account you register with that example;
it is not a claim about the seed accounts' password.

For a local moderator account, register an account and promote it in the database:

```bash
docker compose exec db sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB"'
```

```sql
UPDATE app_user SET role = 'MODERATOR' WHERE email = 'demo@example.com';
```

Then log in again to receive a token with moderator authority.
ADMIN is a supported stored role, but it does not automatically receive MODERATOR
permission in the current program endpoints.

## Endpoints

| Method | Endpoint | Access | Success |
|---|---|---|---|
| POST | `/api/auth/register` | Public | 200 |
| POST | `/api/auth/login` | Public | 200 |
| GET | `/api/users/me` | Authenticated | 200 |
| GET | `/api/programs` | Public | 200 |
| GET | `/api/programs/{id}` | Public | 200 |
| POST | `/api/programs` | Moderator | 201 |
| PUT | `/api/programs/{id}` | Program's moderator | 200 |
| DELETE | `/api/programs/{id}` | Program's moderator | 204 |
| POST | `/api/programs/{programId}/comments` | Authenticated; program must be live | 201 |
| GET | `/api/programs/{programId}/comments` | Public | 200 |
| DELETE | `/api/programs/{programId}/comments/{commentId}` | Author or program's moderator | 204 |
| POST | `/api/comments/{commentId}/likes` | Authenticated | 201 when liking; 204 when unliking |

Program pagination example:

```http
GET /api/programs?status=LIVE&page=0&size=20&sort=startTime,asc
```

Page numbers start at 0. Default page size is 20; maximum is 100.
Program status is calculated from its start and end times.
For newest comments first, request an explicit sort:

```http
GET /api/programs/10/comments?page=0&size=20&sort=createdAt,desc
```

## Like/unlike behavior

The same POST endpoint toggles the current user's like. It needs no request body.
The user ID comes from the JWT, not from a client-supplied ID.

A new like returns `201 Created`:

```json
{
  "id": 50,
  "authorId": 3,
  "commentId": 25,
  "createdAt": "2026-12-04T12:00:00Z"
}
```

`authorId` is the user who liked the comment. Calling the endpoint again removes
that user's like and returns `204 No Content` with an empty body. It leaves other
users' likes unchanged. A missing comment returns 404.

This is a toggle, so repeated requests change state each time. Avoid automatic
retries or duplicate submissions. The database prevents duplicate likes for the
same user and comment; simultaneous toggles are not serialized by this change.

## Error responses

Handled errors share these fields:

```json
{
  "timestamp": "2026-12-04T12:00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Authentication required or token invalid",
  "path": "/api/comments/25/likes"
}
```

- 400: invalid input. Field validation errors also contain `fieldErrors`.
- 401: missing/invalid token, or invalid login credentials.
- 403: access denied, such as a USER trying to create a program.
- 404: resource not found. Ownership checks also use 404 in existing program/comment operations.
- 409: duplicate registration/title or posting to a program that is not live.
- 500: unexpected errors; detailed exceptions are logged rather than returned.

Validation example: `"fieldErrors": {"text": ["must not be blank"]}`.

## Swagger

Open `http://localhost:8080/swagger-ui/index.html`.
The raw specification is at `http://localhost:8080/v3/api-docs`.

1. Register or log in to get an access token.
2. Click **Authorize** and paste the token without the `Bearer ` prefix.
3. Expand an endpoint to see examples, responses and required authorization.
4. Use **Try it out**. Adjust program example dates to the period you want to test.

## Tests

Run the full suite with Docker running:

```bash
./mvnw verify
```

The database integration tests and application context test use an isolated
PostgreSQL 16 Testcontainer. Their fixtures clear only that test database.
Mockito is loaded with a startup Java agent configured in `pom.xml`.

To run the checks that do not require Docker:

```bash
./mvnw '-Dtest=*ServiceTest,SecurityErrorHandlerTest,LikeControllerTest,OpenApiDocumentationTest' test
```

Coverage includes service rules, like/unlike responses, security JSON errors,
Swagger generation, and database-backed authentication/program/comment/like APIs.
See [the change guide](docs/backend-changes.md) for the latest validation results
and an explanation of the changed code.
