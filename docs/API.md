# CoachHub API

All endpoints return UTF-8 JSON when marked as API endpoints.

## Java EE JSON endpoints

### Workout sets

The trainee must be authenticated and have the TRAINEE role.

| Method | URL | Purpose |
|---|---|---|
| GET | `/api/trainee/sets?q=&from=&to=` | List and filter the session trainee's sets |
| POST | `/api/trainee/sets` | Create a set (201; 400 for invalid input) |
| PUT | `/api/trainee/sets?id=ID` | Update a set owned by the session trainee (200; 400 invalid input; 404 missing/not owned) |
| DELETE | `/api/trainee/sets?id=ID` | Delete a set owned by the session trainee (204; 404 missing/not owned) |

POST/PUT body:

```json
{
  "performedOn": "2026-12-18",
  "exerciseName": "Squat",
  "weightKg": 70,
  "reps": 8,
  "rir": 2,
  "unilateral": false,
  "notes": "Good form"
}
```

State-changing Java EE API calls require `X-CSRF-Token` in the header.
Unauthenticated requests receive 401, role failures receive 403, and invalid CSRF tokens receive 403.

### Lookup

| Method | URL | Purpose |
|---|---|---|
| GET | `/api/lookup/exercises?q=squat` | wger exercise suggestions (502 if the upstream service fails) |
| GET | `/api/lookup/foods?q=chicken` | Open Food Facts nutrition suggestions (502 if the upstream service fails) |

Exercise lookup results include `id`, `name`, `muscles`, `equipment`, and `imageUrl`. The detail arrays may be empty and `imageUrl` may be `null` when wger does not provide those values.

### Coach-trainee chat

The caller must be authenticated and be one of the participants on the supplied coaching link. Messages can be sent only while the link is `ACTIVE`; an `ENDED` link allows history reads only.

| Method | URL | Purpose |
|---|---|---|
| GET | `/api/chat/messages?link=LINK_ID&after=LAST_MESSAGE_ID` | Return messages after the supplied message ID (`0` loads the conversation) |
| POST | `/api/chat/messages` | Send a message on an active link (201; 400 invalid input; 403 unauthorized or inactive link) |

POST body:

```json
{
  "linkId": 12,
  "body": "Bonjour, comment s'est passee la seance ?"
}
```

Chat POST requests require `X-CSRF-Token`. Both methods return UTF-8 JSON with a `data` property on success.

## Spring Boot User Service

Base URL: `http://localhost:8081`

| Method | URL | Status |
|---|---|---|
| GET | `/api/users` | 200 |
| GET | `/api/users/{id}` | 200 or 404 |
| POST | `/api/users` | 201 or 400/409 |
| PUT | `/api/users/{id}` | 200 or 400/404/409 |
| DELETE | `/api/users/{id}` | 204 or 404 |

POST/PUT body:

```json
{
  "firstName": "Marie",
  "lastName": "Martin",
  "email": "marie@example.com",
  "role": "TRAINEE"
}
```

The response never contains password information.
