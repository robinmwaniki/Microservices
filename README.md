# Library Microservices

A learning project that separates a library domain into independently runnable Spring Boot services. The repository contains a book service, a student service, and a Eureka discovery server.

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
