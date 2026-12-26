# SupportDesk API

An AI-assisted **learning project** for Java backend development. A small ticket management system backed by a relational H2 database, with a browser interface that consumes the REST API.

## Stack
- Java 21, Spring Boot 3.5.8, Maven
- Spring Web (REST), Spring Data JPA (repository), Hibernate (ORM)
- H2 relational database (file-based storage)
- Bean Validation, JUnit 5, MockMvc
- Plain HTML, CSS and JavaScript for the demo interface

## Run on your computer

Install Java 21 and Maven 3.9+, then open a terminal in this project folder.

```bash
mvn clean verify
mvn spring-boot:run
```

Visit **http://localhost:8080**. Use "Add sample tickets" (fictional data) to see the dashboard. Data is stored in `data/supportdesk.mv.db` and persists after restarts. To run from the packaged executable instead:

```bash
mvn clean package
java -jar target/supportdesk-api-1.0.0.jar
```

The server listens on loopback only. No cloud deployment, login, or shared database is included.

## API reference

| Method | Route | Result |
|---|---|---|
| GET | /api/tickets | List tickets (200) |
| GET | /api/tickets?q=login&status=OPEN&priority=HIGH | Filter tickets (200) |
| GET | /api/tickets/{id} | Retrieve one ticket (200 or 404) |
| POST | /api/tickets | Create a ticket (201 + Location header) |
| PUT | /api/tickets/{id} | Replace editable ticket fields (200 or 404) |
| DELETE | /api/tickets/{id} | Delete ticket (204 or 404) |
| GET | /api/tickets/stats | Aggregated counts (200) |

Priority values: LOW, MEDIUM, HIGH. Status values: OPEN, IN_PROGRESS, RESOLVED.

### Create a ticket

```bash
curl -i -X POST http://localhost:8080/api/tickets \
  -H "Content-Type: application/json" \
  -d '{"title":"Login issue","description":"Cannot access account","requester":"Demo User","priority":"HIGH","status":"OPEN"}'
```

### Update and delete

Replace 1 with the ID returned by POST.

```bash
curl -i -X PUT http://localhost:8080/api/tickets/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"Login issue","description":"Access restored","requester":"Demo User","priority":"HIGH","status":"RESOLVED"}'
curl -i http://localhost:8080/api/tickets/stats
curl -i -X DELETE http://localhost:8080/api/tickets/1
```

Missing, malformed and invalid request values return HTTP 400; unknown ticket IDs return 404.

## Architecture

```text
Browser / REST client
        |
TicketController (HTTP routes + validation)
        |
TicketService (business logic + transactions)
        |
TicketRepository (Spring Data JPA)
        |
Hibernate ORM -> H2 database
```

- **Ticket**: JPA entity mapped to the tickets table. ID, title, description, requester, priority, status, createdAt, updatedAt.
- **TicketRequest**: record defining the incoming JSON fields; validates required values and field lengths.
- **TicketController**: HTTP API endpoints and status codes.
- **TicketService**: CRUD, transactions, composable query specifications, statistics.
- **TicketRepository**: JpaRepository and JpaSpecificationExecutor; derived count queries.
- **ApiErrorHandler**: consistent client-facing error messages.
- **TicketApiTest**: three integration tests for CRUD, filtering and invalid inputs; uses in-memory H2 so it does not modify demo data.
- **Static UI**: JavaScript sends fetch requests to REST endpoints, with results saved in the database instead of browser localStorage.

## Development approach
Developed with AI assistance as a practical Spring Boot learning project. The code demonstrates a layered REST API, input validation, relational persistence, and integration testing.

### Limitations and next steps
For production, use PostgreSQL, Flyway schema migrations, Spring Security with authentication and authorization, pagination, observability, rate limiting, and more test cases. Do not expose this demo to the public internet with real customer data.

## Continuous integration
The GitHub Actions workflow runs `mvn -B verify` on each push or pull request using Java 21. The integration tests use isolated, in-memory H2 storage.
