# Library Microservices

A learning project that separates a library domain into independently runnable Spring Boot services. The repository contains a book service, a student service, and a Eureka discovery server.

## Architecture

```mermaid
flowchart TD
    CLIENT[API client] --> EUREKA[Eureka Discovery Server]
    CLIENT -->|Book API requests| BOOK[Book Service]
    CLIENT -->|Student API requests| STUDENT[Student Service]
    BOOK -->|Register / discover| EUREKA
    STUDENT -->|Register / discover| EUREKA
    STUDENT -->|OpenFeign service calls| BOOK
    BOOK --> BOOKDB[(Book PostgreSQL database)]
    STUDENT --> STUDENTDB[(Student PostgreSQL database)]
```

Each Spring Boot service runs as a separate application. Eureka provides service registration and discovery; OpenFeign is used for declarative service-to-service HTTP calls. Configure database ownership and service URLs per service before starting the stack.

## Services

| Service | Responsibility |
| --- | --- |
| `book-service` | Exposes book-related REST endpoints and persists book records. |
| `student-service` | Provides student-related functionality and communicates with other services. |
| `discovery-server` | Provides Eureka service registration and discovery. |

The services use Spring Boot and Spring Cloud components. The student service includes OpenFeign and Eureka client dependencies; the book service also registers with Eureka.

## Architecture

```mermaid
flowchart TD
    CLIENT[API clients] --> STUDENT[Student Service :8082]
    STUDENT -->|OpenFeign service call| BOOK[Book Service :8083]
    STUDENT --> REGISTRY[Eureka Discovery Server :8761]
    BOOK --> REGISTRY
    STUDENT --> STUDENTDB[(student_db)]
    BOOK --> BOOKDB[(book_db)]
```

## Technology stack

- Java 21
- Spring Boot
- Spring Cloud Netflix Eureka
- Spring Cloud OpenFeign
- Spring Web
- Spring Data JPA
- PostgreSQL
- Maven

## Prerequisites

- JDK 21
- Maven (or each service's Maven Wrapper)
- PostgreSQL configured for the services

## Getting started

Clone the repository:
```bash
git clone https://github.com/robinmwaniki/Microservices.git
cd Microservices
```

Each service is a separate Maven application. Configure its datasource and service-discovery settings in its own `src/main/resources/application.properties` or YAML configuration before starting it.

Start the discovery server first, then start the book and student services so they can register with Eureka. From each service directory, run:
```bash
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run`.

## Build and test

Run the Maven build from each service directory:
```bash
./mvnw clean verify
```

## Repository layout

```text
Microservices/
├── book-service/
├── student-service/
└── discovery-server/
```

## Configuration

Ports and Eureka URLs are service-specific. The book and student services read database credentials from environment variables; no database password is stored in the repository.

| Service | Environment variables | Local default database |
| --- | --- | --- |
| Book service | `BOOK_DB_URL`, `BOOK_DB_USERNAME`, `BOOK_DB_PASSWORD` | `jdbc:postgresql://localhost:5432/book_db` |
| Student service | `STUDENT_DB_URL`, `STUDENT_DB_USERNAME`, `STUDENT_DB_PASSWORD` | `jdbc:postgresql://localhost:5432/student_db` |

Set the variables in your shell or IDE run configuration before starting each service. Example (PowerShell):

```powershell
$env:BOOK_DB_USERNAME = "postgres"
$env:BOOK_DB_PASSWORD = "your-local-password"
$env:STUDENT_DB_USERNAME = "postgres"
$env:STUDENT_DB_PASSWORD = "your-local-password"
```

Do not commit `.env` files or real credentials. The default `postgres` username is for local development only.

## License

No license file is currently documented in this repository.

## Continuous integration

GitHub Actions verifies the book service, student service, and discovery server independently on Java 21 for pull requests and pushes to `master`. Each module runs its Maven Wrapper `clean verify` build against an isolated PostgreSQL database where required.


## Database migrations

The book and student services use Flyway migrations under `src/main/resources/db/migration`. New databases apply the versioned SQL migration before Hibernate validates the mapped schema. For an existing database created before Flyway was introduced, `spring.flyway.baseline-on-migrate=true` records baseline version `1` without recreating or dropping existing tables; Hibernate then validates the existing schema. Before adopting this baseline on a production database, take a backup and confirm that the existing `books` or `students` table matches the entity mapping. Never edit an applied migration; add a new versioned migration for subsequent schema changes.

Verbose SQL logging is disabled by default. Enable it locally with the `local` Spring profile, which is configured in each service's `application-local.properties`.
