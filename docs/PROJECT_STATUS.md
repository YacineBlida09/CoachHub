# CoachHub Project Status

| Area | Status | Evidence |
|---|---|---|
| Java EE application | Implemented | `src/main/java/dz/appdist/coachhub` |
| MVC and DAO/JDBC | Implemented | controller, service, DAO and JDBC packages |
| Authentication and roles | Implemented | login/register, AuthFilter and RoleFilter |
| MariaDB schema | Implemented | `sql/schema.sql` |
| Demo seed | Implemented | `sql/seed.sql` |
| Trainee workout CRUD | Implemented | WorkoutSetServlet and WorkoutSetService |
| Trainee meal CRUD | Implemented | MealEntryServlet and MealEntryService |
| Coach functionality | Existing/verify in Eclipse | CoachDashboardServlet and coaching-link DAOs |
| Messaging | Existing model/DAO; needs runtime verification | Message model and MessageDAODBImpl |
| External food lookup | Implemented | OpenFoodFactsClient and FoodLookupServlet |
| External exercise lookup | Implemented | WgerExerciseClient and ExerciseLookupServlet |
| Java EE workout JSON API | Implemented | TraineeWorkoutApiServlet |
| Spring Boot microservice | Implemented | `user-service` |
| MongoDB Atlas configuration | Code complete; credentials unavailable | `application.properties.example` |
| Spring service tests | Added, not run in this host | `UserServiceTest.java` |
| Java EE runtime tests | Require Eclipse/Tomcat/MariaDB | no credentials or server available |

Remaining manual setup: create MariaDB, configure `db.properties`, load SQL, configure MongoDB/Atlas, build and run in Eclipse/Maven.
