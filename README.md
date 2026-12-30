# Helpdesk API

[![CI](https://github.com/Higur1/backend-helpdesk/actions/workflows/ci.yml/badge.svg)](https://github.com/Higur1/backend-helpdesk/actions/workflows/ci.yml)

REST API for a helpdesk system where customers open tickets, technicians work on them and an admin governs accounts. Access is controlled per role on every endpoint and authentication is stateless with JWT.

This is the backend. The Angular frontend lives in [front-helpdesk](https://github.com/Higur1/front-helpdesk).

## What the project has

- **Accounts by invitation**: an admin pre-registers a company email and the person completes their account from a single use link, always as CUSTOMER. Password reset and email change work the same way, with the token stored only as a hash.
- **Roles that match the job**: customers see and open only their own tickets, technicians attend tickets and read active customers, and only an admin creates technicians, grants ADMIN, deactivates and reactivates accounts. The server defines the profile, never the request body.
- **Ticket rules**: category, priority and status, a due date from the priority with an overdue flag, a comment timeline on every ticket, customers editing title and observation only while the ticket is open, closed tickets that cannot be reopened or commented on, and deactivated people rejected as customer or technician.
- **Listings on the server**: pagination, sorting and search by name or title, with CPF masked in every response.
- **Protection on account endpoints**: rate limit on login and the public account flows, CORS restricted to configured origins, and deactivated users blocked at login and on existing tokens.
- **Ready to run**: Docker Compose with MySQL, Redis and Mailpit, prod profile reading everything from environment variables, Flyway migrations owning the production schema, seed only on an empty database, a public health check and interactive API documentation with Swagger.
- **Tests**: 280 automated tests, including an integration test of the role matrix through the real security chain, running in GitHub Actions on every push and pull request.

## Requirements

### Functional

- Account by invitation: an admin pre-registers a company email and the person completes the account from a single use link, always as CUSTOMER.
- Login with email and password, returning a JWT, and an endpoint with the logged in person.
- Password reset and email change by emailed single use link, with confirmation at the new address.
- Admin creates technicians, grants ADMIN, deactivates and reactivates accounts, and corrects CPF.
- Technician reads active customers, sees the ticket queue and attends tickets, changing status, priority and category.
- Customer opens tickets in their own name, follows only their own, and edits title and observation while the ticket is open.
- Ticket with title, observation, customer, technician, priority, status, category, opening and closing dates, a due date from the priority and a comment timeline.
- Listings paged and searchable on the server, with deactivated people visible to admins only.
- Example data on an empty database, so the demo works without manual setup.

### Non-functional

- Security: passwords with BCrypt, tokens stored only as hashes, role checked on every endpoint, CORS restricted to configured origins, rate limit on login and public account flows, CPF masked in responses and no answer that reveals whether an email is registered.
- Availability of the demo: health check for the platform, seed that never duplicates data on restart, and cache failure that degrades to the database instead of an error.
- Configuration: everything that changes between environments comes from environment variables, with local defaults only for development.
- Portability: the whole stack runs from one Docker Compose file, and the API reads its port from `PORT` for hosting platforms.
- Quality: automated tests over business rules, controllers, security, migrations and the role matrix, running in CI on every change, with Dependabot watching dependencies. Logs carry a request id for tracing, and people and tickets have audit timestamps with optimistic locking.
- Known trade-offs: old stack out of support and an in memory rate limit that fits a single instance.

## Technologies

| Area | Technology |
|---|---|
| Language | Java 11 |
| Framework | Spring Boot 2.3.12 |
| Security | Spring Security and JWT (jjwt 0.7.0), HS512 |
| Persistence | Spring Data JPA and Hibernate |
| Database | MySQL 8 in `dev` and `prod`, H2 in memory in `test` |
| Cache | Redis, through Spring Cache, on the technician summary |
| Migrations | Flyway, production schema validated against them |
| API docs | OpenAPI and Swagger UI, through springdoc |
| Health | Spring Boot Actuator, health endpoint only |
| Containers | Docker and Docker Compose |
| Email | Spring Mail over SMTP, Mailpit locally |
| Validation | Bean Validation, including CPF validation |
| Build | Maven, wrapper included |
| Tests | JUnit 5, Mockito, MockMvc and TestRestTemplate |
| Coverage | JaCoCo |
| CI | GitHub Actions, with Dependabot watching dependencies |

## Architecture

```
resources/     REST controllers, delegate to services
service/       Business rules, including account flows and mail
repository/    Spring Data JPA interfaces
domain/        Entities, DTOs, enums, mappers and validators
security/      JWT filters, token helpers and user details
config/        Security, cache, OpenAPI and profile configuration
```

- **Request and response DTOs**: input is validated on the DTO and responses never expose the entity, the password or the full CPF.
- **Manual mappers**: entity to DTO conversion is explicit code, easy to follow and to test.
- **Enums stored as numbers**: `Profile`, `Status`, `Priority` and `Category` are integers in the database and enums at the application edge.

### Domain model

```
Person (abstract, JOINED inheritance)
├── Technician    specialty, phone, assigned tickets
└── Customer      department, phone, workplace, opened tickets

Ticket
├── Customer      who opened it
├── Technician    who attends it
├── Priority      LOW, MEDIUM or HIGH
├── Status        OPEN, PROCEEDING or CLOSED
├── Category      ACCESS, HARDWARE, SOFTWARE, NETWORK or OTHER
└── TicketComment timeline entries, author and text
```

### Roles

| Role | Code | Spring Security authority |
|---|---|---|
| ADMIN | 0 | `ROLE_ADMIN` |
| CUSTOMER | 1 | `ROLE_CUSTOMER` |
| TECHNICIAN | 2 | `ROLE_TECHNICIAN` |

## Authentication

1. `POST /login` with email and password returns the JWT in the `Authorization: Bearer <token>` header.
2. Following requests send that header and the authorization filter validates signature and expiration.
3. Invalid credentials return `401`. A valid token without the required role returns `403`, and so does a deactivated account.

Password is never an editable profile field. Changing it goes through the emailed reset link, the same flow used by whoever forgot it.

### Account flows

```mermaid
sequenceDiagram
    participant Admin
    participant API
    participant Mail
    participant Customer
    Admin->>API: POST /customers/invites with company email
    API->>Mail: invite link with single use token
    Customer->>API: POST /auth/accept-invite with token and profile data
    API-->>Customer: account created as CUSTOMER
    Customer->>API: POST /auth/forgot-password
    API->>Mail: reset link, token stored only as hash
    Customer->>API: POST /auth/reset-password with token and new password
```

The same shape covers email change: the request is made logged in, the confirmation link goes to the new address, the old address gets a notice, and the login only changes after the click.

## Endpoints

### Account

| Method | Route | Access | Description |
|---|---|---|---|
| POST | `/login` | Public | Authenticate and return the JWT |
| GET | `/auth/me` | Logged in | The logged in person, without password or CPF |
| POST | `/auth/forgot-password` | Public | Email a reset link, always `204` |
| POST | `/auth/reset-password` | Public | Set a new password from the link token |
| POST | `/auth/accept-invite` | Public | Complete a customer account from the invite token |
| POST | `/auth/change-email` | Logged in | Request an email change, confirmed at the new address |
| POST | `/auth/confirm-email-change` | Public | Confirm the email change from the link token |
| GET | `/actuator/health` | Public | Health check, no details exposed |
| GET | `/swagger-ui.html` | Public | Interactive API documentation, endpoints still check roles |

### Customers

| Method | Route | Roles | Description |
|---|---|---|---|
| GET | `/customers` | ADMIN, TECHNICIAN | Paged list, `active` and `search` parameters |
| GET | `/customers/{id}` | ADMIN, TECHNICIAN | One customer |
| POST | `/customers` | ADMIN | Create a customer |
| POST | `/customers/invites` | ADMIN | Invite a customer by company email |
| PUT | `/customers/{id}` | ADMIN | Update name, department, phone and workplace |
| PATCH | `/customers/{id}/reactivate` | ADMIN | Reactivate a deactivated customer |
| PATCH | `/customers/{id}/cpf` | ADMIN | Correct a CPF |
| DELETE | `/customers/{id}` | ADMIN | Deactivate, blocked with open tickets |

Technicians asking for `?active=false` get `403`. Deactivated customers are visible to admins only.

### Technicians

| Method | Route | Roles | Description |
|---|---|---|---|
| GET | `/technicians` | ADMIN | Paged list, `active` and `search` parameters |
| GET | `/technicians/summary` | ADMIN, TECHNICIAN, CUSTOMER | Active technicians with id and name only |
| GET | `/technicians/{id}` | ADMIN | One technician |
| POST | `/technicians` | ADMIN | Create a technician |
| PUT | `/technicians/{id}` | ADMIN | Update name, specialty, phone and profiles |
| PATCH | `/technicians/{id}/reactivate` | ADMIN | Reactivate a deactivated technician |
| PATCH | `/technicians/{id}/cpf` | ADMIN | Correct a CPF |
| DELETE | `/technicians/{id}` | ADMIN | Deactivate, blocked with open tickets |

### Tickets

| Method | Route | Roles | Description |
|---|---|---|---|
| GET | `/tickets` | ADMIN, TECHNICIAN, CUSTOMER | Paged list, `search` by title. Customers see only their own |
| GET | `/tickets/{id}` | ADMIN, TECHNICIAN, CUSTOMER | One ticket. Another customer's ticket answers `404` |
| POST | `/tickets` | ADMIN, TECHNICIAN, CUSTOMER | Open a ticket. For customers, the owner is always themselves |
| PATCH | `/tickets/{id}` | CUSTOMER | Edit title and observation while open |
| PUT | `/tickets/{id}` | ADMIN, TECHNICIAN | Full update by the team |
| POST | `/tickets/{id}/comments` | ADMIN, TECHNICIAN, CUSTOMER | Comment on the ticket. Customers only on their own, closed tickets refuse |
| GET | `/tickets/{id}/comments` | ADMIN, TECHNICIAN, CUSTOMER | Comment timeline, oldest first |

Closing a ticket fills `closedAt`. A closed ticket cannot be reopened. Every ticket is born with a `dueAt` from its priority, HIGH in 1 day, MEDIUM in 3 and LOW in 7, and answers carry an `overdue` flag.

Listings accept `page`, `size` and `sort`, defaulting to 20 per page sorted by id, and answer with a page object holding `content` and totals.

## Trying it with curl

With the Compose stack up:

```bash
# Login as the example admin, token comes back in the Authorization header
curl -i -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"email":"higor@mail.com","password":"123"}'

# List tickets, paged and searchable
curl "http://localhost:8080/tickets?search=printer&page=0&size=20" \
  -H "Authorization: Bearer <token>"

# Open a ticket as the example customer
curl -X POST http://localhost:8080/tickets \
  -H "Authorization: Bearer <customer token>" \
  -H "Content-Type: application/json" \
  -d '{"title":"Printer not working","observation":"Third floor printer","priority":"HIGH","status":"OPEN","category":"HARDWARE","technicianId":2}'
```

## Business rules

- **CPF and email are identity**: unique, normalized before storage and lookup, and absent from the common update. Email changes only with confirmation at the new address and CPF only through admin correction.
- **Deactivation instead of deletion**: with open or proceeding tickets it is blocked. Otherwise the person is deactivated, cannot log in, disappears from listings and selects, and can be reactivated by an admin.
- **Single use tokens**: invite, password reset and email change tokens are random, short lived, stored only as SHA-256 hashes and invalidated when a new one is issued or used.
- **No account enumeration**: forgot password answers the same whether the email exists or not, and token errors are generic.
- **Duplicate race**: creation runs in a transaction and a uniqueness violation from the database answers `409`.

## Errors

Every exception goes through one handler and returns the same JSON shape:

```json
{
  "timestamp": "2026-12-23T01:58:00",
  "status": 404,
  "error": "Object Not Found",
  "message": "Object Not Found!",
  "path": "/customers/99"
}
```

Validation failures return `400` with the invalid fields and their messages.

## Running it

### Docker Compose

The whole backend stack, MySQL, Redis, Mailpit and the API:

```bash
docker compose up --build
```

The API answers at `http://localhost:8080`, the health check at `http://localhost:8080/actuator/health` and the Mailpit inbox, where invite and reset emails land, at `http://localhost:8025`. Local defaults cover every variable, so no `.env` file is needed to try it. Copy `.env.example` to `.env` to change any value.

### Test profile, no external setup

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=test
```

Runs on in memory H2 with the example data. The H2 console is at `http://localhost:8080/h2-console` and is public only in this profile.

### Environment variables

Every variable the application reads is listed in `.env.example`, with local example values: port, database, JWT secret and expiration, CORS origins, frontend URL for email links, SMTP settings and Redis address. In production the `prod` profile reads the database from `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` and the port from `PORT`.

## Tests

```bash
./mvnw test
```

280 tests across services, validators, controllers, security filters, DTO validation, repositories, the Flyway migration and the role matrix integration test. The JaCoCo report lands in `target/site/jacoco/index.html`. Every push and pull request to `master` runs the full suite in GitHub Actions.

## Example data

On an empty database the seed creates 12 technicians, 12 customers and 10 tickets. Restarting never reseeds.

| Email | Password | Roles |
|---|---|---|
| `higor@mail.com` | `123` | ADMIN and TECHNICIAN |
| `linus@mail.com` | `234` | TECHNICIAN |
| `torvalds@mail.com` | `abc` | CUSTOMER |

These credentials are public on purpose, so anyone can try the demo. Treat its database as disposable.

## Design decisions

- **Invite instead of open signup.** This is an internal company system, so only emails the company recognizes become accounts. Open registration fits a public product, not a helpdesk.
- **The server defines the profile.** A customer is born CUSTOMER, a technician is born TECHNICIAN and only an admin grants ADMIN. The request body never carries power.
- **Deactivate instead of delete.** Tickets are history. Removing the person would break that history, so accounts are deactivated, blocked from login and hidden from listings, and can come back.
- **Email and CPF are identity, not profile fields.** They leave the common update. Email changes with confirmation at the new address, because whoever controls the email controls password recovery. CPF is corrected only by an admin.
- **Tokens stored only as hashes.** Invite, reset and email change tokens exist in plain text only inside the email. A database leak does not hand out working links.
- **Same answer for unknown emails.** Forgot password always returns `204`, so the endpoint cannot be used to discover registered emails.
- **Cache that can fail.** Redis holds the technician summary behind the select options, evicted whenever a technician changes, and if it is down the read falls back to the database with a warning instead of an error. Paged listings are not cached, since page, search and sort combinations would mostly miss.
- **Migrations own the production schema.** Flyway creates it and Hibernate only validates, so a schema change is a reviewed file, never a side effect of starting the application.

## Known limitations

- The stack is old: Spring Boot 2.3, jjwt 0.7.0 and Java 11 are out of support. Fine for a portfolio demo, not for real production data.
- The rate limit counter lives in memory, which fits a single instance. More instances would need the shared Redis.
- The frontend still needs its account screens and the paged listing shape.

## Author

**Higor Hungria**, backend developer focused on Java and Spring Boot.

- GitHub: [github.com/Higur1](https://github.com/Higur1)
- LinkedIn: [linkedin.com/in/higorhungria](https://www.linkedin.com/in/higorhungria)
