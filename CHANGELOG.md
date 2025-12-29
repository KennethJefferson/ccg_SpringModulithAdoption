# Changelog

All notable changes to this project will be documented in this file.

## [1.0.0] - 2024-12-29

### Added

- **Adoptions Module**
  - `Dog` entity with id, name, owner, description
  - `DogRepository` using Spring Data JDBC
  - `DogAdoptionService` for adoption business logic
  - `DogController` with REST endpoints
  - `DogAdoptionEvent` for inter-module communication
  - `Validation` internal helper (nested package)

- **Vet Module**
  - `DogTor` service (veterinarian)
  - `@ApplicationModuleListener` for event handling
  - Automatic vet appointment scheduling on adoption

- **Event Infrastructure**
  - Outbox Pattern with `event_publication` table
  - Automatic event republishing on restart
  - Event completion tracking

- **Architectural Testing**
  - `ModulithArchitectureTests` for boundary verification
  - Module structure printing
  - C4 documentation generation

- **Configuration**
  - Docker Compose for PostgreSQL
  - Application properties for Modulith
  - Test configuration with Testcontainers

- **Documentation**
  - README with full architecture explanation
  - USAGE guide with examples
  - CLAUDE.md for AI assistant context

### Architecture Decisions

1. **Package-private by default**: All classes except `DogAdoptionEvent` are package-private
2. **Event-driven communication**: Modules communicate via events, not direct injection
3. **Outbox Pattern**: Events stored in database for reliable delivery
4. **Feature-based packages**: Not the Rails anti-pattern of role-based packages

### Key Concepts Demonstrated

- Spring Modulith for modular monolith architecture
- Event-Carried State Transfer pattern
- C4 architecture documentation
- ArchUnit-based architecture testing
