# Project: Spring Modulith Adoption

A Spring Modulith application demonstrating modular architecture with event-driven communication between modules, the outbox pattern for reliable event delivery, and architectural testing.

## Overview

This project implements a dog adoption service using Spring Modulith to enforce clean module boundaries. It demonstrates:

- **Modular Architecture**: Separate `adoptions` and `vet` modules with clear boundaries
- **Event-Driven Communication**: Asynchronous messaging between modules using Spring's ApplicationEventPublisher
- **Outbox Pattern**: Reliable event delivery with database-backed event publication tracking
- **Architectural Testing**: Verify module boundaries and dependencies at test time
- **C4 Documentation**: Auto-generated architecture diagrams

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Adoptions Module                         │
│  ┌─────────────────┐  ┌─────────────────┐                  │
│  │ DogController   │──│ DogAdoptionSvc  │──────────────┐   │
│  └─────────────────┘  └─────────────────┘              │   │
│           │                    │                        │   │
│           ▼                    ▼                        │   │
│  ┌─────────────────┐  ┌─────────────────┐              │   │
│  │      Dog        │  │  DogRepository  │              │   │
│  └─────────────────┘  └─────────────────┘              │   │
│                                │                        │   │
│                                ▼                        │   │
│                       ┌─────────────────┐              │   │
│                       │   PostgreSQL    │              │   │
│                       └─────────────────┘              │   │
└─────────────────────────────────────────────────────────────┘
                                 │
                                 │ DogAdoptionEvent
                                 │ (Application Events)
                                 ▼
┌─────────────────────────────────────────────────────────────┐
│                       Vet Module                            │
│  ┌─────────────────────────────────────────┐               │
│  │              DogTor                      │               │
│  │  (Veterinarian Appointment Scheduler)   │               │
│  │  @ApplicationModuleListener             │               │
│  └─────────────────────────────────────────┘               │
└─────────────────────────────────────────────────────────────┘
```

## Key Concepts from the Course

### 1. Why Modularity Matters (Conway's Law)

> "Software is a reflection of the organizations that build it."

Modularity enables:
- **Reduced blast radius of change** - Changes stay isolated within modules
- **Team independence** - Teams can work in their own "swim lanes"
- **Scalable codebases** - Large codebases remain maintainable
- **Information hiding** - Only expose what needs to be public

### 2. Package-Private by Default

The instructor emphasizes: **"Never make your code public unless it needs to be."**

```java
// BAD - IntelliJ adds this by default
public class DogAdoptionService { }

// GOOD - Package-private by design
class DogAdoptionService { }
```

### 3. Event-Driven Communication

Instead of direct dependencies between modules:

```java
// BAD - Tight coupling
class DogAdoptionService {
    private final DogTor dogTor; // Direct dependency!

    void adopt(int dogId, String owner) {
        // business logic
        dogTor.schedule(dogId); // Coupled!
    }
}

// GOOD - Event-driven decoupling
class DogAdoptionService {
    private final ApplicationEventPublisher publisher;

    void adopt(int dogId, String owner) {
        // business logic
        publisher.publishEvent(new DogAdoptionEvent(dogId));
    }
}
```

### 4. The Outbox Pattern

The problem: Events published asynchronously can be lost if the system fails.

The solution: **Outbox Pattern** with `@ApplicationModuleListener`

```java
@ApplicationModuleListener  // Tracks events in database
void onDogAdoption(DogAdoptionEvent event) {
    // Process event
}
```

Configuration:
```properties
spring.modulith.events.jdbc.schema-initialization=create
spring.modulith.republish-outstanding-events-on-restart=true
```

### 5. Feature-Based Package Structure

```
// BAD - Role-based packages (Rails anti-pattern)
app/
├── models/
│   └── Customer.java
├── repositories/
│   └── CustomerRepository.java
├── services/
│   └── CustomerService.java
└── controllers/
    └── CustomerController.java

// GOOD - Feature-based packages
app/
├── customers/
│   ├── Customer.java
│   ├── CustomerRepository.java
│   ├── CustomerService.java
│   └── CustomerController.java
└── orders/
    └── ...
```

## Tech Stack

- **Java 24** - Latest Java LTS features
- **Spring Boot 3.4+** - Foundation framework
- **Spring Modulith** - Modular architecture support
- **Spring Data JDBC** - Lightweight data access
- **PostgreSQL** - Relational database
- **Docker Compose** - Local development database
- **GraalVM** - Native image support (optional)

## Prerequisites

- Java 24 or later
- Docker and Docker Compose
- Maven 3.9+
- PostgreSQL (or use Docker)

## Quick Start

### 1. Start PostgreSQL with Docker

```bash
docker-compose up -d
```

### 2. Initialize the Database

```bash
# Connect to PostgreSQL
docker exec -it adoptions-postgres psql -U myuser -d mydatabase

# Create the dogs table and insert sample data
\i src/main/resources/schema.sql
\i src/main/resources/data.sql
```

### 3. Run the Application

```bash
./mvnw spring-boot:run
```

### 4. Test the Adoption Endpoint

```bash
# Adopt a dog (dog ID 45 is Prancer)
curl -X POST "http://localhost:8080/dogs/45/adoptions?owner=JLong"

# View the dog (now has owner)
curl http://localhost:8080/dogs/45
```

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | `/dogs/{dogId}/adoptions?owner={name}` | Adopt a dog |
| GET | `/dogs/{dogId}` | Get dog details |
| GET | `/dogs` | List all dogs |

## Running Architectural Tests

```bash
./mvnw test
```

The architectural tests verify:
- Module boundaries are respected
- No illegal dependencies between modules
- Nested packages are treated as internal implementations

## Generated Documentation

After running the tests, find C4 architecture diagrams in:

```
target/spring-modulith-docs/
├── components.puml
└── components.png  (if PlantUML is configured)
```

## Configuration

### Application Properties

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/mydatabase
spring.datasource.username=myuser
spring.datasource.password=secret

# Modulith Event Publication
spring.modulith.events.jdbc.schema-initialization=create
spring.modulith.republish-outstanding-events-on-restart=true
```

### Event Externalization (Optional)

To publish events to external messaging systems:

```java
@Externalized("topic-name")  // Kafka
@Externalized("exchange-name")  // RabbitMQ
@Externalized("channel-name")  // Spring Integration
public record DogAdoptionEvent(int dogId) {}
```

## Project Structure

```
src/
├── main/
│   ├── java/
│   │   └── com/example/adoptions/
│   │       ├── AdoptionsApplication.java
│   │       ├── adoptions/           # Adoptions Module
│   │       │   ├── Dog.java
│   │       │   ├── DogRepository.java
│   │       │   ├── DogAdoptionService.java
│   │       │   ├── DogController.java
│   │       │   ├── DogAdoptionEvent.java  # PUBLIC - shared event
│   │       │   └── validation/      # Internal sub-package
│   │       │       └── Validation.java
│   │       └── vet/                 # Vet Module
│   │           └── DogTor.java
│   └── resources/
│       ├── application.properties
│       ├── schema.sql
│       └── data.sql
└── test/
    └── java/
        └── com/example/adoptions/
            └── ModulithArchitectureTests.java
```

## Key Learning Points

1. **Public types are API contracts** - Only the `DogAdoptionEvent` is intentionally public
2. **Nested packages are internal** - `adoptions.validation.Validation` cannot be used by `vet`
3. **Events provide decoupling** - Modules communicate via events, not direct injection
4. **Outbox guarantees delivery** - Events are tracked in the database until confirmed complete
5. **Architecture is testable** - Violations are caught at test time, not runtime

## Further Reading

- [Spring Modulith Documentation](https://docs.spring.io/spring-modulith/docs/current/reference/html/)
- [Martin Fowler - What do you mean by Event-Driven?](https://martinfowler.com/articles/201701-event-driven.html)
- [ArchUnit](https://www.archunit.org/) - The underlying architecture testing library

## License

Educational project based on "Enterprise Java - Spring Boot Fundamentals" course.
