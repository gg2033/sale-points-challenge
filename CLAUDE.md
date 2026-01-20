# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**Sale Points Management API** - Spring Boot REST application for managing sale points, route costs, and accreditations.

- **Tech Stack:** Java 21, Spring Boot 3.3.6, Maven, Lombok
- **Architecture:** Layered architecture with in-memory caches and external database persistence
- **Package:** `com.gennari.demo`

## Build & Run Commands

### Development
```bash
# Compile and run tests
./mvnw clean test

# Run application
./mvnw spring-boot:run

# Package JAR
./mvnw clean package

# Run packaged JAR
java -jar target/demo-0.0.1-SNAPSHOT.jar

# Run single test class
./mvnw test -Dtest=ClassName

# Run single test method
./mvnw test -Dtest=ClassName#methodName
```

### Docker (when Dockerfile exists)
```bash
# Build image
docker build -t sale-points-v2 .

# Run container
docker run -p 8080:8080 sale-points-v2
```

## Core Business Requirements

### 1. Sale Points Cache (In-Memory)
- CRUD operations for sale points (id, name)
- Initial data: 10 sale points {(1,CABA), (2,GBA_1), (3,GBA_2), (4,Santa Fe), (5,Córdoba), (6,Misiones), (7,Salta), (8,Chubut), (9,Santa Cruz), (10,Catamarca)}
- Thread-safe concurrent access required

### 2. Cost Graph Cache (In-Memory)
- Undirected weighted graph of costs between sale points
- Implements shortest path algorithm (Dijkstra recommended)
- Constraints:
  - Cost ≥ 0
  - Symmetric edges (A→B cost = B→A cost)
  - Self-loops cost = 0
  - Not all nodes are connected
- Initial data: 14 edges defining the graph topology

### 3. Accreditations (Database Persistence)
- Enriches external accreditations with timestamp and sale point name
- Persists to external DB (not H2, preferably PostgreSQL/MySQL)
- Fields: amount, salePointId, receptionDate, salePointName

## Architecture Guidelines

### Package Structure
```
com.gennari.demo/
├── controller/      # REST endpoints
├── service/         # Business logic (graph algorithms, cache management)
├── repository/      # Database access (JPA)
├── model/           # Entities and DTOs
├── cache/           # In-memory cache implementations
├── config/          # Spring configuration
└── exception/       # Custom exceptions and handlers
```

### Concurrency Requirements
- All cache operations MUST be thread-safe
- Use appropriate concurrent collections (`ConcurrentHashMap`, `ReadWriteLock`, etc.)
- Consider race conditions in graph modification operations

### Design Patterns Expected
- Repository pattern for data access
- Service layer pattern for business logic
- DTO pattern for API responses
- Strategy pattern for shortest path algorithm (if supporting multiple algorithms)
- Singleton for cache instances

### Modern Java Features (Java 21)
Document usage of:
- Records (for DTOs)
- Pattern matching
- Sealed classes
- Virtual threads (if applicable for high concurrency)
- Text blocks for SQL/JSON

## Testing Requirements

- **Minimum Coverage:** 70%
- Unit tests for all services (especially graph algorithms)
- Integration tests for REST endpoints
- Concurrent access tests for cache operations
- Mock external dependencies appropriately

```bash
# Generate coverage report
./mvnw test jacoco:report

# Report location: target/site/jacoco/index.html
```

## API Endpoint Design

### Sale Points Endpoints
- `GET /api/sale-points` - List all
- `POST /api/sale-points` - Create new
- `PUT /api/sale-points/{id}` - Update
- `DELETE /api/sale-points/{id}` - Delete

### Cost Graph Endpoints
- `POST /api/costs` - Add edge
- `DELETE /api/costs` - Remove edge
- `GET /api/costs/{salePointId}/neighbors` - Direct connections
- `GET /api/costs/shortest-path?from={id}&to={id}` - Shortest path with cost

### Accreditations Endpoints
- `POST /api/accreditations` - Create (enriches and persists)
- `GET /api/accreditations` - List all

## Database Configuration

Add to `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/salepoints
spring.datasource.username=<user>
spring.datasource.password=<password>
spring.jpa.hibernate.ddl-auto=update
```

For Docker Compose setup with PostgreSQL, create `docker-compose.yml`.

## Code Quality Standards

- **Lombok:** Use `@Data`, `@Builder`, `@Slf4j` for cleaner code
- **Validation:** Use `@Valid` and Bean Validation annotations
- **Error Handling:** Global exception handler with `@ControllerAdvice`
- **Logging:** Use SLF4J via Lombok's `@Slf4j`
- **Documentation:** JavaDoc for complex algorithms (Dijkstra implementation)

## Graph Algorithm Implementation Notes

- **Shortest Path:** Implement Dijkstra's algorithm in a dedicated service
- **Data Structure:** Adjacency list using `Map<Integer, Map<Integer, Integer>>`
- **Edge Cases:** Handle disconnected nodes, return appropriate error when no path exists
- **Optimization:** Consider priority queue for optimal performance

## Initial Data Loading

Create `@PostConstruct` method or `CommandLineRunner` bean to load:
- 10 initial sale points
- 14 initial cost edges

Alternatively, use SQL scripts in `src/main/resources/data.sql` for database initialization.

## Deliverables Checklist

- [ ] Public Git repository
- [ ] Dockerfile or build instructions
- [ ] README with setup/testing instructions
- [ ] Class/sequence diagrams (Mermaid format preferred for native rendering)
- [ ] Test coverage report (>70%)
- [ ] Documentation of design patterns used
- [ ] Documentation of Java 21 features used

## Testing the Application

```bash
# Example: Create sale point
curl -X POST http://localhost:8080/api/sale-points \
  -H "Content-Type: application/json" \
  -d '{"id": 11, "name": "Buenos Aires"}'

# Example: Find shortest path
curl "http://localhost:8080/api/costs/shortest-path?from=1&to=5"

# Example: Create accreditation
curl -X POST http://localhost:8080/api/accreditations \
  -H "Content-Type: application/json" \
  -d '{"salePointId": 1, "amount": 1000.50}'
```
