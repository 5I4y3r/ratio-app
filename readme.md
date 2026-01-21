# Ratio App

**Ratio App** is a backend application that allows users to define currency ratio alerts and receive **email notifications** when their target conditions are met.  
The project is designed with a strong focus on **clean architecture, correctness, security, and testability**, reflecting real-world backend development practices.

---

## Key Features

- User-defined currency ratio alerts
- Email notifications when target ratios are reached
- Timezone-aware scheduling for alerts
- Cooldown enforcement to prevent excessive notifications
- JWT-based authentication and role-based authorization
- Paginated REST APIs following RESTful design principles

---

## Tech Stack

### Backend
- Java 17
- Spring Boot
- Spring Data JPA / Hibernate
- PostgreSQL

### Security
- Spring Security
- JWT (stateless authentication)

### Testing
- JUnit
- Mockito
- Spring Boot Test
- Integration and repository tests

### Infrastructure
- Docker
- Docker Compose

---

## Architecture Highlights

- Layered architecture (Controller → Service → Repository)
- DTO-based API contracts
- Transactional service layer
- Bean validation using Jakarta Validation
- JPA auditing for entity lifecycle tracking
- Clear separation between domain, persistence, and API layers

---

## Running Locally

### Prerequisites
- Docker
- Docker Compose

### Start the application
```bash
docker-compose up
```

--- 

## Tests
The project includes:

- Unit tests for services
- Repository tests using @DataJpaTest
- Integration tests for controllers with authentication and authorization scenarios

### Running tests
```bash
mvn test -Punit-tests
mvn test -Pintegration-tests
```

---
## To Do's
- Frontend interface (React)
- Daily digest feature
- External email authentication service
- Enhanced observability (metrics and structured logging)