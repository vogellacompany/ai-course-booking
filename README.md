# Course booking

Example application of the vogella training "Eclipse IDE with AI Tools".
Participants book places in training courses with a limited number of places.

Spring Boot 4.2, Java 25, Maven, Spring Data JPA with an in-memory H2 database.

## Run

```bash
mvn spring-boot:run
```

## REST interface

| Request | Result |
|---|---|
| `GET /api/courses` | All courses with their free places |
| `GET /api/courses/{id}` | One course |
| `GET /api/courses/{id}/bookings` | The participants of a course |
| `POST /api/courses/{id}/bookings` | Book a place, body `{"participantName": "...", "email": "..."}` |

A full course answers with 409, a second booking with the same email address too.

## Test

```bash
mvn test
```
