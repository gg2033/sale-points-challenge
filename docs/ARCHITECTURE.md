# Architecture Documentation

## Table of Contents

1. [Project Overview](#project-overview)
2. [Design Patterns](#design-patterns)
3. [Java 21 Features](#java-21-features)
4. [Project Structure](#project-structure)
5. [Data Flow](#data-flow)
6. [Concurrency Strategy](#concurrency-strategy)

---

## Project Overview

The Sale Points Management API is a Spring Boot REST application implementing three core modules:

| Module | Storage | Purpose |
|--------|---------|---------|
| Sale Points | In-memory cache | CRUD for location data |
| Cost Graph | In-memory cache | Route costs and pathfinding |
| Accreditations | PostgreSQL | Transaction persistence |

---

## Design Patterns

### 1. Layered Architecture Pattern

The application follows a strict three-tier architecture:

```
┌─────────────────────────────────────┐
│  Controller Layer (REST API)        │
├─────────────────────────────────────┤
│  Service Layer (Business Logic)     │
├─────────────────────────────────────┤
│  Repository Layer (Data Access)     │
└─────────────────────────────────────┘
```

**Implementation Example:**

```java
// Controller - Only handles HTTP concerns
@RestController
@RequestMapping("/api/sale-points")
public class SalePointController {
    private final SalePointService salePointService;

    @GetMapping("/{id}")
    public ResponseEntity<SalePointDTO> getSalePointById(@PathVariable Integer id) {
        SalePointDTO salePoint = salePointService.getSalePointById(id);
        return ResponseEntity.ok(salePoint);
    }
}

// Service - Contains business logic
@Service
public class SalePointService {
    public SalePointDTO getSalePointById(Integer id) {
        String name = salePointsCache.get(id);
        if (name == null) {
            throw new SalePointNotFoundException("Sale point with ID " + id + " not found");
        }
        return new SalePointDTO(id, name);
    }
}
```

### 2. Repository Pattern

Abstracts database access through Spring Data JPA interfaces.

```java
@Repository
public interface AccreditationRepository extends JpaRepository<Accreditation, Long> {
    List<Accreditation> findBySalePointIdOrderByReceptionDateDesc(Integer salePointId);
    List<Accreditation> findAllByOrderByReceptionDateDesc();
}
```

### 3. DTO Pattern (Data Transfer Object)

Uses Java Records for immutable, type-safe data transfer:

```java
// Request DTO with validation in compact constructor
public record AccreditationRequest(BigDecimal amount, Integer salePointId) {
    public AccreditationRequest {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (salePointId == null || salePointId <= 0) {
            throw new IllegalArgumentException("Sale point ID must be positive");
        }
    }
}

// Response DTO - immutable snapshot
public record AccreditationResponse(
    Long id,
    BigDecimal amount,
    Integer salePointId,
    String salePointName,
    LocalDateTime receptionDate
) {}
```

### 4. Builder Pattern (via Lombok)

Used for constructing complex objects like JPA entities:

```java
@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Accreditation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private BigDecimal amount;
    private Integer salePointId;
    private String salePointName;
    private LocalDateTime receptionDate;
}

// Usage
Accreditation accreditation = Accreditation.builder()
    .amount(request.amount())
    .salePointId(request.salePointId())
    .salePointName(salePoint.name())
    .receptionDate(LocalDateTime.now())
    .build();
```

### 5. Strategy Pattern (Algorithm Selection)

The shortest path implementation is encapsulated in a dedicated service:

```java
// Current implementation: Dijkstra's Algorithm
@Service
public class DijkstraService {
    public ShortestPathDTO findShortestPath(Integer from, Integer to) {
        // Dijkstra implementation with PriorityQueue
    }
}
```

### 6. Singleton Pattern (Spring Managed)

All services are Spring singletons by default:

```java
@Service  // Singleton scope - one instance per application context
public class SalePointService {
    // Thread-safe cache shared across all requests
    private final ConcurrentHashMap<Integer, String> salePointsCache = new ConcurrentHashMap<>();
}
```

---

## Java 21 Features

The codebase currently uses records, sealed classes, virtual threads (in tests), and text blocks.

### 1. Records (Immutable DTOs)

Records provide immutable data carriers with automatic implementations of `equals()`, `hashCode()`, and `toString()`.

```java
// Compact, immutable DTO with validation
public record SalePointDTO(Integer id, String name) {
    // Compact constructor for validation
    public SalePointDTO {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID must be positive");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
    }
}

// Usage
SalePointDTO dto = new SalePointDTO(1, "CABA");
Integer id = dto.id();       // Accessor method
String name = dto.name();    // Accessor method
```

### 2. Sealed Classes

The domain exception hierarchy uses a sealed base class to restrict the allowed custom exceptions.

### 3. Virtual Threads (Tests)

Concurrency tests use Java 21 virtual threads to validate thread-safe cache reads.

### 4. Text Blocks

Used for multi-line strings in OpenAPI configuration:

```java
// In OpenAPI configuration
.description("""
    REST API for managing sale points, route costs, and accreditations.

    ## Features
    - Sale Points Cache: In-memory CRUD operations
    - Cost Graph: Graph-based routing with Dijkstra's algorithm
    - Accreditations: Transaction processing with PostgreSQL persistence
    """)
```

### 5. Stream API with toList()

Java 16+ terminal operation returning immutable list:

```java
return salePointsCache.entrySet().stream()
    .map(entry -> new SalePointDTO(entry.getKey(), entry.getValue()))
    .sorted((a, b) -> a.id().compareTo(b.id()))
    .toList();  // Returns unmodifiable List (Java 16+)
```

### 6. Pattern Matching (Potential Enhancement)

Pattern matching is not currently used; this section describes a potential improvement for exception handling.

```java
// Traditional approach (current)
if (ex instanceof SalePointNotFoundException) {
    return handleNotFound((SalePointNotFoundException) ex);
}

// With pattern matching (Java 21+)
if (ex instanceof SalePointNotFoundException spnfe) {
    return handleNotFound(spnfe);  // spnfe already cast
}
```


---

## Project Structure

```
com.gennari.demo/
├── SalePointsV2Application.java    # Main entry point
├── config/
│   └── OpenApiConfig.java          # Swagger/OpenAPI configuration
├── controller/
│   ├── SalePointController.java    # Sale points REST endpoints
│   ├── CostGraphController.java    # Cost graph REST endpoints
│   └── AccreditationController.java # Accreditation REST endpoints
├── service/
│   ├── SalePointService.java       # Sale point cache management
│   ├── CostGraphService.java       # Cost graph cache management
│   ├── DijkstraService.java        # Shortest path algorithm
│   └── AccreditationService.java   # Accreditation business logic
├── repository/
│   └── AccreditationRepository.java # JPA repository
├── model/
│   ├── entity/
│   │   └── Accreditation.java      # JPA entity
│   └── dto/
│       ├── SalePointDTO.java       # Sale point record
│       ├── CostDTO.java            # Cost edge record
│       ├── NeighborDTO.java        # Neighbor info record
│       ├── ShortestPathDTO.java    # Path result record
│       ├── AccreditationRequest.java   # Request record
│       └── AccreditationResponse.java  # Response record
└── exception/
    ├── GlobalExceptionHandler.java # @ControllerAdvice
    ├── SalePointNotFoundException.java
    ├── DuplicateSalePointException.java
    ├── InvalidCostException.java
    └── NoPathFoundException.java
```

---

## Data Flow

### Sale Point CRUD Flow

```
Client → Controller → Service → Cache (ConcurrentHashMap)
                    ↓
              Exception Handler (if error)
```

### Shortest Path Calculation Flow

```
Client → Controller → DijkstraService → CostGraphService → Cache
                                      → SalePointService → Cache
```

### Accreditation Flow

```
Client → Controller → AccreditationService → SalePointService (cache lookup)
                                           → AccreditationRepository → PostgreSQL
```

---

## Concurrency Strategy

### Thread-Safe Collections

All in-memory caches use `ConcurrentHashMap` for atomic operations:

```java
// Sale points cache
private final ConcurrentHashMap<Integer, String> salePointsCache = new ConcurrentHashMap<>();

// Cost graph adjacency list
private final ConcurrentHashMap<Integer, ConcurrentHashMap<Integer, Integer>> adjacencyList
    = new ConcurrentHashMap<>();
```

### Atomic Operations

```java
// Atomic insert with existence check
adjacencyList.computeIfAbsent(idA, k -> new ConcurrentHashMap<>()).put(idB, cost);

// Atomic conditional update
String previousValue = salePointsCache.replace(id, name);
if (previousValue == null) {
    throw new SalePointNotFoundException("...");
}
```

### Transaction Management

Database operations use Spring's `@Transactional`:

```java
@Transactional
public AccreditationResponse createAccreditation(AccreditationRequest request) {
    // Cache lookup + database persist in single transaction
}
```
