# CoachHub User Service

Separate Spring Boot microservice exposing MongoDB-backed user CRUD.

## Requirements

- Java 17
- Maven
- MongoDB or MongoDB Atlas

## Start locally

```bash
cd user-service
export MONGODB_URI='mongodb://localhost:27017/coachhub_users'
export MONGODB_DATABASE='coachhub_users'
mvn spring-boot:run
```

The service listens on `http://localhost:8081`.

## Atlas

Set `MONGODB_URI` to the Atlas connection string. Never commit credentials.

## Endpoints

- `GET /api/users`
- `GET /api/users/{id}`
- `POST /api/users`
- `PUT /api/users/{id}`
- `DELETE /api/users/{id}`

Request JSON:

```json
{
  "firstName": "Marie",
  "lastName": "Martin",
  "email": "marie@example.com",
  "role": "TRAINEE"
}
```
