# Usage Guide - Spring Modulith Dog Adoption Service

## Quick Start

### 1. Start the Database

```bash
# Start PostgreSQL with Docker
docker-compose up -d

# Wait for it to be ready
docker-compose logs -f postgres
```

### 2. Run the Application

```bash
# Using Maven wrapper
./mvnw spring-boot:run

# Or with Java directly
./mvnw package
java -jar target/adoptions-0.0.1-SNAPSHOT.jar
```

### 3. Test the API

```bash
# List all dogs
curl http://localhost:8080/dogs

# Get a specific dog (Prancer - ID 45)
curl http://localhost:8080/dogs/45

# Adopt a dog
curl -X POST "http://localhost:8080/dogs/45/adoptions?owner=JLong"

# Verify the adoption
curl http://localhost:8080/dogs/45
# Note: owner field should now be "JLong"

# List available dogs (not yet adopted)
curl http://localhost:8080/dogs/available
```

## Understanding the Event Flow

### What Happens When You Adopt a Dog

1. **HTTP Request**: `POST /dogs/45/adoptions?owner=JLong`

2. **DogAdoptionService** (adoptions module):
   - Finds the dog in the database
   - Updates the owner field
   - Publishes a `DogAdoptionEvent`

3. **Event Publication Table** (Outbox Pattern):
   - Event is written to `event_publication` table
   - `completion_date` is NULL initially

4. **DogTor** (vet module):
   - Receives the `DogAdoptionEvent`
   - Schedules a vet appointment
   - Logs the activity

5. **Event Completion**:
   - Once DogTor finishes, `completion_date` is set

### Viewing the Event Publication Table

```sql
-- Connect to PostgreSQL
docker exec -it adoptions-postgres psql -U myuser -d mydatabase

-- View all event publications
SELECT id, listener_id, event_type, publication_date, completion_date
FROM event_publication
ORDER BY publication_date DESC;

-- View incomplete events (not yet processed)
SELECT * FROM event_publication WHERE completion_date IS NULL;
```

## Testing the Outbox Pattern

### Simulating a Crash

1. Adopt a dog:
   ```bash
   curl -X POST "http://localhost:8080/dogs/46/adoptions?owner=Test"
   ```

2. Before the event processes, kill the app:
   ```bash
   # Press Ctrl+C or kill the process
   ```

3. Check the database:
   ```sql
   SELECT * FROM event_publication WHERE completion_date IS NULL;
   -- You should see one incomplete event
   ```

4. Restart the app:
   ```bash
   ./mvnw spring-boot:run
   ```

5. Watch the logs - you'll see:
   ```
   Scheduling vet appointment for dog ID: 46...
   ```

6. Check the database again:
   ```sql
   SELECT * FROM event_publication WHERE completion_date IS NULL;
   -- Should be empty now
   ```

## Running Architectural Tests

### Verify Module Boundaries

```bash
./mvnw test -Dtest=ModulithArchitectureTests
```

### What the Tests Check

1. **No illegal cross-module dependencies**
2. **Nested packages are internal**
3. **Events are the only public API between modules**

### Breaking the Architecture (for learning)

Try this experiment:

1. Edit `DogTor.java` in the vet module
2. Add this import:
   ```java
   import com.example.adoptions.adoptions.validation.Validation;
   ```
3. Add a field:
   ```java
   private final Validation validation;
   ```
4. Run the tests:
   ```bash
   ./mvnw test -Dtest=ModulithArchitectureTests#verifyModularity
   ```
5. Watch it fail with:
   ```
   Module vet depends on non-exposed type Validation within module adoptions
   ```

## Generated Documentation

### Generate C4 Diagrams

```bash
./mvnw test -Dtest=ModulithArchitectureTests#generateDocumentation
```

Output is in `target/spring-modulith-docs/`:
- `components.puml` - C4 Component diagram
- `adoptions.puml` - Adoptions module diagram
- `vet.puml` - Vet module diagram

### Viewing PlantUML Diagrams

Option 1: Use the PlantUML online server:
1. Go to http://www.plantuml.com/plantuml
2. Paste the contents of a `.puml` file

Option 2: Install PlantUML locally:
```bash
# Mac
brew install plantuml

# Generate PNG
plantuml target/spring-modulith-docs/components.puml
```

## Configuration Reference

### Database

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/mydatabase
spring.datasource.username=myuser
spring.datasource.password=secret
```

### Modulith Event Publication

```properties
# Create the event_publication table
spring.modulith.events.jdbc.schema-initialization=create

# Republish incomplete events on restart
spring.modulith.republish-outstanding-events-on-restart=true
```

### Logging

```properties
# See Modulith events
logging.level.org.springframework.modulith=DEBUG

# See your application
logging.level.com.example.adoptions=DEBUG
```

## Externalization (Optional)

To publish events to external messaging systems, add the `@Externalized` annotation:

### For Kafka

```java
@Externalized("dog-adoptions-topic")
public record DogAdoptionEvent(int dogId, String dogName, String newOwner) {}
```

Add dependency:
```xml
<dependency>
    <groupId>org.springframework.modulith</groupId>
    <artifactId>spring-modulith-events-kafka</artifactId>
</dependency>
```

### For RabbitMQ

```java
@Externalized("dog-adoptions-exchange")
public record DogAdoptionEvent(int dogId, String dogName, String newOwner) {}
```

Add dependency:
```xml
<dependency>
    <groupId>org.springframework.modulith</groupId>
    <artifactId>spring-modulith-events-amqp</artifactId>
</dependency>
```

### For Spring Integration

```java
@Externalized("dogAdoptionChannel")
public record DogAdoptionEvent(int dogId, String dogName, String newOwner) {}
```

Add dependency:
```xml
<dependency>
    <groupId>org.springframework.modulith</groupId>
    <artifactId>spring-modulith-events-messaging</artifactId>
</dependency>
```

## Troubleshooting

### "Connection refused" to database

```bash
# Check if PostgreSQL is running
docker-compose ps

# If not, start it
docker-compose up -d
```

### Tests fail with "No qualifying bean"

Make sure you have Testcontainers dependency and `@Testcontainers` annotation.

### Events not being processed

1. Check `@EnableAsync` is on the application class
2. Check logs for exceptions in DogTor
3. Query `event_publication` table for stuck events

### Architecture test failures

Read the error message carefully - it tells you exactly which type from which module is being illegally accessed.
