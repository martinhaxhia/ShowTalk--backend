# ShowTalk backend changes

Prepared for Jorida Lilollari — 4 December 2026

The requested security responses, like logging, like tests, Swagger examples and
README updates are implemented. The final full test attempt found **121 tests:
59 passed, 62 reported environment errors, and none were skipped**. The 62 errors
come from Docker/Testcontainers startup being blocked in this session, so the
complete suite is **not yet verified as passing**.

Suggested branch: **`feature/backend-part1-completion`**.
The current branch was `feature/likes` when reviewed. No commit or GitHub push
was performed for these changes.

## 1. Checklist

| Requested task | Result |
|---|---|
| Consistent JSON for security-filter 401/403 | Implemented and covered by tests |
| Logging for like/unlike | Added |
| Enable and update like/unlike unit tests | Four active service tests; passing |
| Like/unlike integration tests | Six added; compiled, but Docker startup blocks execution |
| Swagger request/response examples | Added and checked using the generated OpenAPI document |
| Update README | Completed |
| Run the complete test suite | Attempted; not all passing because Docker is inaccessible |
| Explain the changes in a document | This guide |

The missing `CommentNotFoundException` handler was also added. This is necessary
for the new missing-comment test to receive 404 instead of 500.
Bad-word filtering remains the frontend's responsibility, as agreed with the manager.

## 2. Security errors now use one JSON structure

Previously, `GlobalExceptionHandler` formatted controller errors, while Spring
Security used its default responses before a request reached a controller.
That meant the frontend could receive different formats for different errors.

The response fields are now shared:

```json
{
  "timestamp": "2026-12-04T12:00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Authentication required or token invalid",
  "path": "/api/comments/25/likes"
}
```

| File | Purpose |
|---|---|
| `exceptions/ApiErrorBody.java` | Builds the common timestamp, status, error, message and path fields. |
| `config/SecurityErrorHandler.java` | Writes that structure for authentication failures (401) and denied access (403). |
| `config/SecurityConfig.java` | Registers the handler both for resource-server token failures and general security exceptions. |
| `exceptions/GlobalExceptionHandler.java` | Uses the same builder for its existing responses and handles missing comments as 404. |

These paths are under `src/main/java/com/viatech/showTalk/`.

`SecurityErrorHandler` is now a plain class with two methods: `unauthorized`
returns 401 and `forbidden` returns 403. Each method sets the HTTP status,
sets the response type to JSON, builds the error fields and writes them using
`ObjectMapper`.
`SecurityConfig` calls these methods when Spring rejects a request. There are no
implemented interfaces, overridden methods or delegated bearer-handler objects
in this simplified version. The status and JSON message describe the failure.
Method-security failures still use the controller advice, with the same five
fields and an `Access denied` message.

Field validation retains the existing extra `fieldErrors` field. Login failures
keep their `Invalid email or password` message; matching structure does not mean
that every error must have the same message.

## 3. Like/unlike flow and logging

The endpoint is `POST /api/comments/{commentId}/likes`. It has no request body.
The current user's ID comes from the verified JWT.

1. Find the comment and user.
2. Look for a like belonging to that comment and user.
3. If it exists, delete it, log the unlike and return `null` from the service.
4. Otherwise, create a like, set its timestamp, save it and log the like.
5. The controller turns a `null` result into 204; a new like becomes 201 with JSON.

The controller code is:

```java
LikeResponse response =
        likeService.likeComment(commentId, jwt.getClaim("userId"));

if (response == null) {
    return ResponseEntity.noContent().build();
}

return ResponseEntity.status(HttpStatus.CREATED).body(response);
```

The new log statements in `CommentService` are:

```java
log.info("User {} unliked comment {}", userId, commentId);
log.info("User {} liked comment {}", userId, commentId);
```

Only IDs are logged here. The statements run after the repository operation and
before the surrounding transaction commits; they are operational messages, not
a separate audit record proving a committed transaction.

The earlier ternary failed because deletion returns `void`, and the variable was
being used before initialization. The existing `if` branch also prevents a deleted
like from continuing into the save path.

## 4. What the tests check

### Service tests

`service/CommentServiceTest.java` now has four active like tests in place of the
old commented-out tests:

- Creating a like sets the user, comment and timestamp and maps the saved result.
- Unliking deletes the existing like and never saves a new one.
- A missing comment raises `CommentNotFoundException`.
- A missing user raises `UserNotFoundException` before changing any likes.

### HTTP and security checks without Docker

`controller/LikeControllerTest.java` uses MockMvc to send requests through Spring
MVC and the security configuration while mocking the service/database boundary.
It checks 201 with JSON, 204 with an empty body, 404 for missing comments, 401 for
missing and invalid tokens, and 403 for a regular user creating a program.

`config/SecurityErrorHandlerTest.java` directly checks both filter error handlers,
including the five JSON fields for a 401 or 403 response.

These checks validate HTTP/security behavior, but do not replace real database tests.

### Database integration tests

`IntegrationTests/LikeIntegrationTest.java` extends the existing
`BaseIntegrationTest` and follows its RestAssured style. It checks:

1. Creating a like and increasing the database count.
2. Removing only the current user's like while preserving another user's like.
3. Liking, unliking and liking again.
4. Returning 404 for a missing comment without changing stored likes.
5. Rejecting a missing token without changing stored likes.
6. Rejecting an invalid token without deleting an existing like.

The existing `ProgramIntegrationTest` also checks the JSON fields in its 403 case.
All these tests compile. Their database assertions still need a successful Docker run.

### Swagger checks

`config/OpenApiDocumentationTest.java` generates the real `/v3/api-docs` document
with mocked repositories. It verifies the like response schema, empty 204 response,
bearer authentication, public program listing and request/response examples.
The checks also confirm that the custom error documentation has been removed.

## 5. Swagger and README

`config/OpenApiConfig.java` now contains only the bearer-token security scheme
needed for Swagger's Authorize button. The custom error schema and reusable
error-response documentation were removed at your request.

DTOs now have `@Schema(example = "...")` annotations. Controllers have operation
summaries, documented success responses and security requirements on
protected endpoints. These annotations document the API; they do not change
business validation or grant permissions. Removing Swagger error documentation
does not remove the actual JSON error handlers.

Open Swagger at `http://localhost:8080/swagger-ui/index.html` after starting the app.
Use **Authorize**, paste a real access token, then open an endpoint and select
**Try it out**. Example program dates must be adjusted when testing a live program.

The README now covers the current endpoints, setup, roles, seed behavior,
pagination, like/unlike responses, errors, Swagger and test commands. It also
records the frontend responsibility for bad-word filtering and keeps Part 2
polls/WebSocket/Kafka separate.

## 6. Test results and remaining verification

Final attempt: 4 December 2026, Java 21.0.6, Maven `verify`.

| Test class | Tests | Result |
|---|---:|---|
| UserServiceTest | 7 | Passed |
| ProgramServiceTest | 23 | Passed |
| CommentServiceTest | 19 | Passed |
| SecurityErrorHandlerTest | 2 | Passed |
| LikeControllerTest | 6 | Passed |
| OpenApiDocumentationTest | 2 | Passed |
| AuthenticationIntegrationTest | 9 | Docker startup blocked |
| ProgramIntegrationTest | 22 | Docker startup blocked |
| CommentIntegrationTest | 19 | Docker startup blocked |
| UserIntegrationTest | 5 | Docker startup blocked |
| LikeIntegrationTest | 6 | Docker startup blocked |
| ShowTalkApplicationTests | 1 | Docker startup blocked |
| **Total** | **121** | **59 passed; 62 environment errors** |

The full run has zero assertion failures and zero skipped tests, but it still
returns BUILD FAILURE because the database-dependent test contexts cannot start.
The root issue is `Operation not permitted` when connecting to Docker sockets,
followed by `Could not find a valid Docker environment`.

Mockito originally also failed because it could not attach its agent dynamically.
`pom.xml` now loads the Mockito agent at JVM startup through Maven Surefire. The
49 service tests and the other 10 checks subsequently passed in the final run.

To run everything on your computer with Java 21 and Docker Desktop running:

```bash
./mvnw verify
```

To run only the checks that do not need Docker:

```bash
./mvnw '-Dtest=*ServiceTest,SecurityErrorHandlerTest,LikeControllerTest,OpenApiDocumentationTest' test
```

The restricted-session run used an offline, writable copy of the Maven dependency
cache. You do not need that temporary cache path for a normal local run.

Testcontainers creates a separate PostgreSQL 16 database. Do not replace its
connection with your development database: integration setup clears fixture data.
A successful Docker-backed run is required before marking the full-suite item done.

## 7. Branch name and commit preparation

Use **`feature/backend-part1-completion`** for the recent changes as a group.
It covers more than likes: security responses, tests and documentation are included.

Create the branch from your current checkout:

```bash
git checkout -b feature/backend-part1-completion
```

Uncommitted changes stay in the working tree when creating this branch. This does
not fetch or merge newer changes from `dev`; review your base branch before opening
a pull request.

Suggested commit message:

```text
Complete Part 1 backend errors, like tests and API documentation
```

Before committing:

1. Run `git status` and review `git diff`. There were existing uncommitted changes
   before this task, including migrations and other backend work.
2. Run the full test suite with Docker and resolve any actual test failures.
3. In IntelliJ's Commit window, select the intended files, including new Java test
   and configuration files and `docs/backend-changes.md`.
4. Keep `.env`, private keys, logs and `target/` out of the commit.
5. Commit using the message above. Push when you are ready.

No branch was created, no commit was made and nothing was pushed by this task.

## 8. Scope to keep in mind

- The endpoint toggles on every POST. Duplicate requests can undo a previous like.
- The existing database unique constraint prevents duplicate user/comment likes.
  Concurrent toggles are not serialized; this change does not claim concurrency guarantees.
- Existing schema/seed edits already in the working tree were not rewritten as part
  of this task. Database migration history still depends on the database you run against.
- All requested implementation items are complete; full database-backed verification
  remains pending a Docker-enabled run.
