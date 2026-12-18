# CoachHub

CoachHub is a university Jakarta EE coaching platform. Trainees track workouts and meals; coaches manage coaching relationships and view linked trainee progress.

## Technology

- Java 17 / Jakarta Servlet 6
- JSP, JSTL 3.0
- MariaDB and JDBC `PreparedStatement`
- BCrypt
- Gson
- Spring Boot 3.3 / Spring Web / Spring Data MongoDB
- MongoDB Atlas or local MongoDB
- Open Food Facts and wger public APIs

## Project structure

- `src/main/java/dz/appdist/coachhub`: Java EE application
- `src/main/webapp/WEB-INF/views`: protected JSP views
- `src/main/webapp/assets`: CSS and JavaScript
- `sql/schema.sql`: fresh-database schema
- `sql/seed.sql`: demo data
- `user-service`: independent Spring Boot User microservice
- `docs/API.md`: REST endpoint documentation
- `docs/PROJECT_STATUS.md`: requirement checklist
- `docs/coachhub.postman_collection.json`: Postman collection

## Java EE setup

1. Start MariaDB manually.
2. Create an application user and database.
3. Run `sql/schema.sql` on a fresh database.
4. Run `sql/seed.sql` once for demo data.
5. Copy `src/main/webapp/WEB-INF/db.properties.example` to `db.properties`.
6. Configure MariaDB credentials in `db.properties` or environment variables.
7. Deploy the Eclipse Dynamic Web Project to Tomcat 10.1.61.

Example environment variables:

```bash
DB_URL=jdbc:mariadb://localhost:3306/coachhub
DB_USER=coachhub
DB_PASSWORD=replace_me
```

Demo accounts after `seed.sql`:

- Coach: `coach@coachhub.fr`
- Trainee: `marie@coachhub.fr`
- Trainee: `pierre@coachhub.fr`
- Password: `password123`

Open:

```text
http://localhost:8080/coachhub/
```

## Spring Boot User Service

The service is independent from Tomcat and Java EE:

```bash
cd user-service
export MONGODB_URI='mongodb://localhost:27017/coachhub_users'
export MONGODB_DATABASE='coachhub_users'
export SERVER_PORT=8081
mvn spring-boot:run
```

For MongoDB Atlas:

1. Create an Atlas project and cluster.
2. Create a database user with read/write access.
3. Allow the required network access.
4. Copy the Atlas connection string.
5. Set `MONGODB_URI` to that value.
6. Set `MONGODB_DATABASE=coachhub_users`.

Never commit the Atlas URI or credentials.

## External API integration

Open Food Facts is used for meal prefill. wger is used for exercise-name suggestions.
Both integrations run on the server with three-second timeouts.
Browser JavaScript calls the CoachHub lookup endpoints and never calls third parties directly.

## Communication between applications

The Java EE application remains the main authenticated web application.
The Spring Boot User Service is independently demonstrable and exposes MongoDB-backed user CRUD.
They can communicate over HTTP/JSON in the future or remain separate, as no password or session synchronization is required.

## Test limitations

MariaDB and MongoDB credentials may not exist in this host environment.
Eclipse/Tomcat and MongoDB Atlas therefore need manual verification.
