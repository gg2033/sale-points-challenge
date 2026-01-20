# Sale Points Management API

## 📋 Project Overview

This is a **Spring Boot REST API** developed as part of a technical challenge. The application manages:

1. **Sale Points Cache** - In-memory CRUD operations for sale point locations
2. **Cost Graph** - Graph-based routing system with shortest path calculations
3. **Accreditations** - Transaction processing with database persistence

**Key Features:**
- Thread-safe concurrent in-memory caching
- Dijkstra's algorithm for optimal route calculation
- RESTful API design with proper layering
- External database persistence (PostgreSQL/MySQL)
- Comprehensive test coverage (>70%)

---

## 🛠️ Technical Stack

- **Java 21** - Latest LTS with modern features
- **Spring Boot 3.3.6** - REST API framework
- **Maven** - Build automation and dependency management
- **Lombok** - Boilerplate reduction
- **PostgreSQL/MySQL** - External database for persistence
- **JaCoCo** - Code coverage reporting
- **JUnit 5 + Mockito** - Testing framework

---

## 📊 Business Requirements

### Module 1: Sale Points Cache (In-Memory)

The application maintains an in-memory cache of sale points (locations).

**Features:**
- CRUD operations via REST endpoints
- Thread-safe concurrent access
- Initial data: 10 predefined sale points

**Initial Sale Points:**
| ID | Name |
|----|------|
| 1  | CABA |
| 2  | GBA_1 |
| 3  | GBA_2 |
| 4  | Santa Fe |
| 5  | Córdoba |
| 6  | Misiones |
| 7  | Salta |
| 8  | Chubut |
| 9  | Santa Cruz |
| 10 | Catamarca |

---

### Module 2: Cost Graph Cache (In-Memory)

An undirected weighted graph representing costs between sale points.

**Constraints:**
- Cost ≥ 0 (non-negative)
- Self-loop cost = 0
- Symmetric edges (A→B cost = B→A cost)
- Not all nodes are connected
- Unique direct paths (no parallel edges)
- Shortest path may not be the most direct path

**Features:**
- Add/remove cost edges
- Query direct neighbors
- Calculate shortest path using **Dijkstra's algorithm**

**Initial Cost Edges (14 connections):**
| From | To | Cost | | From | To | Cost |
|------|-----|------|---|------|-----|------|
| 1    | 2   | 2    | | 2    | 5   | 14   |
| 1    | 3   | 3    | | 6    | 7   | 32   |
| 2    | 3   | 5    | | 8    | 9   | 11   |
| 2    | 4   | 10   | | 10   | 7   | 5    |
| 1    | 4   | 11   | | 3    | 8   | 10   |
| 4    | 5   | 5    | | 5    | 8   | 30   |
| 4    | 6   | 6    | | 10   | 5   | 5    |

---

### Module 3: Accreditations (Database Persistence)

External transactions are received, enriched, and persisted to an external database.

**Input (from external system):**
- Sale Point ID
- Amount (decimal)

**Enrichment (by application):**
- Reception timestamp (server time)
- Sale Point name (from cache lookup)

**Persistence (to external database):**
- `salePointId` (integer)
- `amount` (decimal)
- `receptionDate` (timestamp)
- `salePointName` (string)

---

## 🏗️ Architecture

### Package Structure

```
com.gennari.demo/
├── controller/      # REST endpoints (API layer)
├── service/         # Business logic (graph algorithms, cache management)
├── repository/      # Database access (JPA repositories)
├── model/           # Entities and DTOs
│   ├── entity/      # JPA entities
│   └── dto/         # Data Transfer Objects
├── cache/           # In-memory cache implementations
├── config/          # Spring configuration classes
└── exception/       # Custom exceptions and global handlers
```

### Layered Architecture

```
┌─────────────────────────────────────┐
│  Controller Layer (REST API)        │  ← HTTP Requests/Responses
├─────────────────────────────────────┤
│  Service Layer (Business Logic)     │  ← Graph algorithms, validation
├─────────────────────────────────────┤
│  Repository Layer (Data Access)     │  ← JPA, caching
├─────────────────────────────────────┤
│  Database / Cache                   │  ← PostgreSQL + In-Memory
└─────────────────────────────────────┘
```

### Design Patterns Applied

| Pattern | Usage |
|---------|-------|
| **Repository Pattern** | Clean separation between data access and business logic |
| **Service Layer Pattern** | Business rules encapsulated in dedicated services |
| **DTO Pattern** | Request/response objects separate from entities |
| **Strategy Pattern** | Shortest path algorithm isolated in a dedicated service |
| **Singleton Pattern** | Cache managers instantiated once per lifecycle |
| **Builder Pattern** | Complex object construction (via Lombok `@Builder`) |

### Java 21 Features Used

| Feature | Implementation |
|---------|----------------|
| **Records** | Immutable DTOs (`SalePointDTO`, `CostDTO`, `AccreditationDTO`) |
| **Sealed Classes** | Domain exception hierarchy (`DomainException`) |
| **Virtual Threads** | Concurrent cache read test (`SalePointServiceTest`) |
| **Text Blocks** | OpenAPI description text |

---

## 🚀 Build & Compilation

### Prerequisites

- **Java 21** (JDK) - [Download](https://openjdk.org/projects/jdk/21/)
- **Maven 3.6+** (or use included wrapper `./mvnw`)
- **PostgreSQL 15+** or **MySQL 8+** (for production)
- **Docker** (optional, for containerized deployment)

### Compile

```bash
./mvnw clean compile
```

### Package

```bash
./mvnw clean package
```

Output: `target/demo-0.0.1-SNAPSHOT.jar`

### Run Tests

```bash
./mvnw clean test
```

### Generate Coverage Report

```bash
./mvnw clean test jacoco:report
```

**Report Location:** `target/site/jacoco/index.html`

---

## 🏃 Execution

### Local Development

```bash
./mvnw spring-boot:run
```

Application starts on `http://localhost:8080`

### Run Packaged JAR

```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

### With Custom Profile

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

Or for JAR:

```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

---

## 🗄️ Database Setup

### PostgreSQL Configuration

**1. Create database:**

```bash
psql -U postgres
CREATE DATABASE salepoints;
\q
```

**2. Configure `application.properties`:**

```properties
spring.application.name=sale-points-v2

# PostgreSQL Configuration
spring.datasource.url=jdbc:postgresql://localhost:5433/salepoints
spring.datasource.username=postgres
spring.datasource.password=yourpassword
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

### MySQL Alternative

**1. Create database:**

```bash
mysql -u root -p
CREATE DATABASE salepoints;
EXIT;
```

**2. Configure `application.properties`:**

```properties
spring.application.name=sale-points-v2

# MySQL Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/salepoints
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.jpa.show-sql=true
```

### Docker Compose (Recommended for Development)

```bash
docker-compose up -d
```

See `docker-compose.yml` for PostgreSQL container configuration.

---

## 📡 API Endpoints

### Sale Points Endpoints

#### 1. List All Sale Points

```bash
curl -X GET http://localhost:8080/api/sale-points
```

**Response:**
```json
[
  {"id": 1, "name": "CABA"},
  {"id": 2, "name": "GBA_1"},
  {"id": 3, "name": "GBA_2"}
]
```

#### 2. Create Sale Point

```bash
curl -X POST http://localhost:8080/api/sale-points \
  -H "Content-Type: application/json" \
  -d '{"id": 11, "name": "Buenos Aires"}'
```

**Response:** `201 Created`

#### 3. Update Sale Point

```bash
curl -X PUT http://localhost:8080/api/sale-points/11 \
  -H "Content-Type: application/json" \
  -d '{"name": "Buenos Aires Centro"}'
```

**Response:** `200 OK`

#### 4. Delete Sale Point

```bash
curl -X DELETE http://localhost:8080/api/sale-points/11
```

**Response:** `204 No Content`

---

### Cost Graph Endpoints

#### 1. Add Cost Edge

```bash
curl -X POST http://localhost:8080/api/costs \
  -H "Content-Type: application/json" \
  -d '{"fromId": 1, "toId": 11, "cost": 15}'
```

**Response:** `201 Created`

#### 2. Remove Cost Edge

```bash
curl -X DELETE "http://localhost:8080/api/costs?salePointIdA=1&salePointIdB=11"
```

**Response:** `204 No Content`

#### 3. Get Direct Neighbors

```bash
curl -X GET http://localhost:8080/api/costs/1/neighbors
```

**Response:**
```json
{
  "salePointId": 1,
  "salePointName": "CABA",
  "neighbors": [
    {"id": 2, "name": "GBA_1", "cost": 2},
    {"id": 3, "name": "GBA_2", "cost": 3},
    {"id": 4, "name": "Santa Fe", "cost": 11}
  ]
}
```

#### 4. Find Shortest Path (Dijkstra)

```bash
curl -X GET "http://localhost:8080/api/costs/shortest-path?from=1&to=5"
```

**Response:**
```json
{
  "from": "CABA",
  "to": "Córdoba",
  "totalCost": 7,
  "path": ["CABA", "GBA_1", "Santa Fe", "Córdoba"]
}
```

**Edge Case (No Path):**
```bash
curl -X GET "http://localhost:8080/api/costs/shortest-path?from=1&to=9"
```

**Response:** `404 Not Found`
```json
{
  "error": "No path found between CABA and Santa Cruz"
}
```

---

### Accreditations Endpoints

#### 1. Create Accreditation

```bash
curl -X POST http://localhost:8080/api/accreditations \
  -H "Content-Type: application/json" \
  -d '{"salePointId": 1, "amount": 1500.75}'
```

**Response (Enriched):**
```json
{
  "id": 1,
  "salePointId": 1,
  "salePointName": "CABA",
  "amount": 1500.75,
  "receptionDate": "2026-01-07T14:30:00.123"
}
```

**Error (Invalid Sale Point):**
```bash
curl -X POST http://localhost:8080/api/accreditations \
  -H "Content-Type: application/json" \
  -d '{"salePointId": 999, "amount": 1500.75}'
```

**Response:** `404 Not Found`
```json
{
  "error": "Sale point with ID 999 not found"
}
```

#### 2. List All Accreditations

```bash
curl -X GET http://localhost:8080/api/accreditations
```

**Response:**
```json
[
  {
    "id": 1,
    "salePointId": 1,
    "salePointName": "CABA",
    "amount": 1500.75,
    "receptionDate": "2026-01-07T14:30:00.123"
  },
  {
    "id": 2,
    "salePointId": 5,
    "salePointName": "Córdoba",
    "amount": 2340.00,
    "receptionDate": "2026-01-07T15:45:12.456"
  }
]
```

#### 3. List Accreditations by Sale Point

```bash
curl -X GET http://localhost:8080/api/accreditations/1
```

**Response:**
```json
[
  {
    "id": 1,
    "salePointId": 1,
    "salePointName": "CABA",
    "amount": 1500.75,
    "receptionDate": "2026-01-07T14:30:00.123"
  }
]
```

---

## 🧪 Testing

### Run All Tests

```bash
./mvnw test
```

### Run Single Test Class

```bash
./mvnw test -Dtest=SalePointServiceTest
```

### Run Single Test Method

```bash
./mvnw test -Dtest=SalePointServiceTest#testCreateSalePoint
```

### Integration Tests

```bash
./mvnw verify
```

### Coverage Report

```bash
./mvnw clean test jacoco:report
```

**Target:** >70% code coverage

**View Report:**
```bash
open target/site/jacoco/index.html  # macOS
xdg-open target/site/jacoco/index.html  # Linux
start target/site/jacoco/index.html  # Windows
```

---

## 🐳 Docker

### Build Context

The repository includes a `.dockerignore` to keep the Docker build context small by excluding build output and IDE files.

### Build Image

```bash
docker build -t sale-points-v2:latest .
```

### Run Container

```bash
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/salepoints \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=yourpassword \
  sale-points-v2:latest
```

### Container Healthcheck

The Dockerfile includes a lightweight TCP healthcheck against port 8080, so the container is marked healthy once the application listens on that port.

### Docker Compose (Full Stack)

Create a `.env` file (example in repo) to supply database and JVM settings used by Compose.

```bash
# Start application + PostgreSQL
docker-compose up -d

# View logs
docker-compose logs -f sale-points

# Stop all services
docker-compose down
```

### Docker Compose (Production Overlay)

```bash
# Use base compose + production overrides
docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

**Access API:** `http://localhost:8080`

---

## 🧩 Design Decisions & Assumptions

### Assumptions Made

1. **Database Choice:** PostgreSQL selected for external persistence (MySQL acceptable)
2. **Concurrency:** `ConcurrentHashMap` used for thread-safe cache operations
3. **Graph Algorithm:** Dijkstra's algorithm for optimal shortest path (O(E log V))
4. **Data Initialization:** Initial data loaded via `@PostConstruct` in service layer
5. **Error Handling:** Global `@ControllerAdvice` for consistent HTTP error responses
6. **ID Assignment:** Sale point IDs manually assigned (not auto-generated)
7. **Edge Symmetry:** Graph edges bidirectional, enforced in service layer
8. **Timestamp Format:** ISO 8601 format, server timezone (UTC recommended for production)
9. **Validation:** Bean Validation (`@Valid`) used for request DTOs
10. **No Authentication:** API publicly accessible (add Spring Security for production)

### Why Dijkstra's Algorithm?

| Consideration | Decision |
|---------------|----------|
| Graph Type | Undirected, non-negative weights → Dijkstra optimal |
| Time Complexity | O((V + E) log V) with priority queue |
| Alternatives | A* (requires heuristic), Bellman-Ford (slower, handles negative weights) |
| Implementation | Priority queue with adjacency list |

### Concurrency Strategy

**Problem:** Multiple threads accessing in-memory caches

**Solution:**
- `ConcurrentHashMap` for sale points cache
- `ReadWriteLock` for graph modifications
- Atomic operations for critical sections
- Virtual threads for high-throughput testing

---

## 📈 Code Quality

### Static Analysis

```bash
./mvnw spotbugs:check  # Find bugs
./mvnw pmd:check       # Code quality
./mvnw checkstyle:check  # Style compliance
```

### Code Coverage

**Target:** >70% line coverage

**Current Status:** (Generate report to check)

```bash
./mvnw clean test jacoco:report
```

**Exclusions:**
- DTOs (simple data objects)
- Configuration classes
- Main application class

---

## ✅ Deliverables Checklist

- [x] Source code with layered architecture (Controller → Service → Repository)
- [x] Thread-safe in-memory caches (ConcurrentHashMap, locks)
- [x] Dijkstra shortest path implementation
- [x] External database persistence (PostgreSQL/MySQL)
- [x] REST API endpoints (fully documented)
- [x] Unit tests (>70% coverage target)
- [x] Integration tests
- [x] Dockerfile (multi-stage, non-root user)
- [x] docker-compose.yml (app + database)
- [x] README.md (this file)
- [x] Class diagrams (UML, Mermaid format)
- [x] Sequence diagrams (critical flows)
- [x] Design patterns documentation
- [x] Java 21 features documentation
- [x] Public Git repository

---

## 📚 Additional Documentation

- **[docs/class-diagram.puml](docs/class-diagram.puml)** - PlantUML class diagram
- **[docs/sequence-accreditation.puml](docs/sequence-accreditation.puml)** - PlantUML sequence for accreditation flow
- **[docs/sequence-shortest-path.puml](docs/sequence-shortest-path.puml)** - PlantUML sequence for shortest path flow
- **[CLAUDE.md](CLAUDE.md)** - Technical guidance for Claude Code
- **[.claude/rules.md](.claude/rules.md)** - Project coding standards and requirements
- **[.claude/prompts/](.claude/prompts/)** - Reusable development prompts
- **[HELP.md](HELP.md)** - Spring Boot reference documentation

---

## 🤖 Claude Code Prompts

This project includes **6 reusable prompts** for Claude Code to maintain consistency and quality throughout development.

### What are Claude Code Prompts?

Prompts are predefined templates stored in `.claude/prompts/` that guide Claude Code to perform specific tasks with consistent structure, best practices, and quality standards.

### Available Prompts

---

#### 1. `add-endpoint.md`
**Purpose:** Add a new REST endpoint with proper layering

**Use when:**
- Adding new API endpoints to existing controllers
- Need to follow REST conventions consistently
- Want proper separation of concerns (Controller → Service → Repository)

**What it enforces:**
- Business logic stays in service layer (NOT in controllers)
- DTOs for request/response bodies
- Standard HTTP status codes (200, 201, 204, 400, 404, etc.)
- Proper error handling with meaningful messages
- Unit tests for new service logic
- Existing naming and package conventions

**Output includes:**
- Endpoint definition (HTTP method + path)
- Request/Response DTOs (if needed)
- Service layer implementation
- Repository access (if database operation needed)
- Unit tests
- List of modified/created files

**Example usage:**
```
@add-endpoint.md Please add a GET endpoint to retrieve all accreditations with pagination
```

---

#### 2. `add-feature.md`
**Purpose:** Add a complete functional feature spanning multiple layers

**Use when:**
- Implementing a new business capability (not just a single endpoint)
- Feature requires changes across controller, service, and repository
- Need to ensure backward compatibility with existing APIs

**What it enforces:**
- Clear separation of concerns (proper layering)
- No breaking changes to existing functionality
- Reuse of existing components where appropriate
- Proper validation and error handling
- Backward compatibility with existing APIs
- Comprehensive testing (unit + integration)

**Output includes:**
- Feature explanation and business context
- Logical flow description (how it works)
- List of new or modified files
- Complete code for all affected layers
- Notes about assumptions or limitations

**Example usage:**
```
@add-feature.md Implement the Dijkstra shortest path algorithm with caching for repeated queries
```

---

#### 3. `docker_setup.md`
**Purpose:** Generate Docker and Docker Compose configuration

**Use when:**
- Need to containerize the Spring Boot application
- Setting up local development environment with Docker
- Preparing deployment artifacts for production
- Want to package app + database together

**What it enforces:**
- Docker best practices (multi-stage builds, layer caching)
- Non-root user for security
- No deprecated base images
- No hardcoded secrets (uses environment variables)
- Official base images with specific versions (NO `latest` tags)
- Proper HEALTHCHECK for container monitoring
- Efficient dependency caching

**Output includes:**
- Dockerfile (optimized, multi-stage)
- docker-compose.yml (with network, volumes, env vars)
- README section explaining Docker usage
- Environment variables documentation

**Example usage:**
```
@docker_setup.md Create Docker setup for this Spring Boot app with PostgreSQL database
```

---

#### 4. `review.md`
**Purpose:** Perform critical code review as a senior software engineer

**Use when:**
- Before committing significant changes
- Want to ensure code quality and maintainability
- Need to identify potential bugs or design issues
- Checking compliance with Spring Boot conventions
- Validating test coverage

**What it evaluates:**
- Architecture and separation of concerns
- Correct use of Spring Boot conventions (@Service, @Repository, etc.)
- Code clarity and readability
- Error handling and edge cases
- Test coverage and test quality
- Impact on existing functionality (breaking changes?)
- Naming consistency and code structure

**Output includes:**
- Overall code quality summary
- **Critical issues** (must-fix before merge)
- **Improvement suggestions** (nice-to-have, optional)
- Questions or assumptions that should be clarified

**Example usage:**
```
@review.md Review the sale points cache implementation for thread safety and performance
```

---

#### 5. `update-gitignore.md`
**Purpose:** Update `.gitignore` when new tools or configurations are added

**Use when:**
- Adding new IDE configurations (IntelliJ, VS Code, Eclipse)
- Introducing new build tools or frameworks
- Adding framework-generated files (coverage reports, build artifacts)
- Need to exclude sensitive files (.env, credentials)

**What it enforces:**
- Preserves existing rules (no deletions)
- Never ignores source code files
- Specific patterns (avoids overly broad wildcards)
- Maintains file structure and comment organization
- Groups rules by category (IDE, Build Tools, OS, etc.)

**Output includes:**
- Brief explanation of changes
- Diff of `.gitignore` file
- Notes about environment-specific rules

**Example usage:**
```
@update-gitignore.md Add JaCoCo coverage reports and IntelliJ IDEA files to gitignore
```

---

#### 6. `dependency_update.md`
**Purpose:** Manage project dependencies with security and compliance focus

**Use when:**
- Adding new dependencies to the project (Maven, Gradle, npm, pip)
- Updating existing dependency versions
- Need to ensure dependencies are secure and stable
- Want to avoid CVEs and vulnerabilities (Veracode compliance)
- Selecting between multiple library versions

**What it enforces:**
- Avoid dependencies with known high or critical CVEs
- Prefer LTS (Long Term Support) or widely adopted stable versions
- No alpha, beta, or RC versions (unless explicitly requested)
- Avoid abandoned or unmaintained libraries
- Ensure compatibility with existing runtime and framework
- No version conflicts or transitive dependency risks
- Enterprise-safe choices (commonly accepted in production environments)

**Output includes:**
- Modified dependency declarations (pom.xml, build.gradle, etc.)
- Exact version numbers (no wildcards)
- Brief justification per dependency (1-2 lines)
- Security and compatibility concerns (if any)
- Trade-off explanations when multiple valid versions exist

**Example usage:**
```
@dependency_update.md Add Jackson Databind for JSON processing with the most secure stable version
```

---

### How to Use Prompts with Claude Code

#### Option 1: Reference in Conversation (Recommended)
```
@prompt-name.md <your specific request>
```

Example:
```
@add-endpoint.md Add a POST endpoint to bulk import sale points from a CSV file
```

#### Option 2: Copy Manually
1. Open the prompt file from `.claude/prompts/`
2. Copy the content
3. Paste into your conversation with Claude Code
4. Add specific context for your task

#### Option 3: Use as Development Guidelines
Even without Claude Code, these prompts serve as:
- **Coding standards** for manual development
- **Code review checklists** before commits
- **Onboarding documentation** for new developers

---

### Best Practices for Using Prompts

1. **Read the prompt first** - Understand what it enforces before using
2. **Provide specific context** - Give Claude Code details about your exact task
3. **Iterate with review** - Use `review.md` after `add-feature.md` for best results
4. **Maintain consistency** - Use the same prompts across similar tasks
5. **Customize when needed** - Adapt prompts to specific requirements while maintaining structure

---

### Project-Specific Prompt Recommendations

**For this Sale Points API:**

| Task | Recommended Prompt |
|------|-------------------|
| Implementing CRUD endpoints | `add-endpoint.md` |
| Building Dijkstra's algorithm | `add-feature.md` |
| Setting up PostgreSQL + Docker | `docker_setup.md` |
| Before committing major features | `review.md` |
| Adding test coverage tools | `update-gitignore.md` |
| Adding/updating Maven dependencies | `dependency_update.md` |

---

## 🤝 Contributing

This is a **technical assessment project** for evaluation purposes.

**Development Workflow:**
1. Create feature branch (`git checkout -b feature/your-feature`)
2. Implement with proper testing
3. Use `@review.md` for code review
4. Ensure >70% test coverage
5. Create pull request

---

## 📝 License

This project is part of a technical assessment challenge.

---

## 📧 Contact

**Author:** Gustavo Gennari
**Project:** Sale Points Management API
**Date:** January 2025
**Framework:** Spring Boot 3.3.6
**Language:** Java 21

---

**Built with ☕ and Spring Boot**
