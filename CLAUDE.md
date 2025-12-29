# CLAUDE.md - AI Assistant Context

## Project Overview

This is a **Spring Modulith** project demonstrating modular monolith architecture with event-driven communication.

## Key Files

### Main Application
- `AdoptionsApplication.java` - Entry point with `@EnableAsync`

### Adoptions Module (`com.example.adoptions.adoptions`)
- `Dog.java` - Entity (package-private)
- `DogRepository.java` - Data access (package-private)
- `DogAdoptionService.java` - Business logic (package-private)
- `DogController.java` - REST API (package-private)
- `DogAdoptionEvent.java` - **PUBLIC** - Event for inter-module communication
- `validation/Validation.java` - Internal helper (nested package = internal)

### Vet Module (`com.example.adoptions.vet`)
- `DogTor.java` - Veterinarian service (package-private)
  - Uses `@ApplicationModuleListener` for Outbox Pattern

### Tests
- `ModulithArchitectureTests.java` - Verifies module boundaries
- `DogAdoptionServiceTests.java` - Integration tests with Testcontainers
- `DogTorTests.java` - Event handling tests

## Design Principles

1. **Package-private by default** - Only `DogAdoptionEvent` is public
2. **Events for decoupling** - Modules communicate via `ApplicationEventPublisher`
3. **Outbox Pattern** - Events tracked in database with `@ApplicationModuleListener`
4. **Feature-based packages** - Not role-based (no separate models/services/controllers folders)

## Common Tasks

### Add a new module
1. Create new package under `com.example.adoptions`
2. Add `package-info.java` with `@ApplicationModule`
3. Keep classes package-private
4. Communicate via events

### Add a new event
1. Create public record in the producing module
2. Include all data consumers need (Event-Carried State Transfer)
3. Consider `@Externalized` for external messaging

### Test architecture
```bash
./mvnw test -Dtest=ModulithArchitectureTests
```

### Generate documentation
```bash
./mvnw test -Dtest=ModulithArchitectureTests#generateDocumentation
```

## Dependencies

- Spring Boot 3.4+
- Spring Modulith 1.3+
- Spring Data JDBC
- PostgreSQL
- Testcontainers (for tests)

## Configuration

Key properties in `application.properties`:
```properties
spring.modulith.events.jdbc.schema-initialization=create
spring.modulith.republish-outstanding-events-on-restart=true
```

## Database

The `event_publication` table is created automatically and tracks:
- Event type and content
- Publication date
- Completion date (NULL until listener finishes)
