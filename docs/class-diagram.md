# Class Diagram - Layered Architecture

## Overview

This diagram shows the layered architecture of the Sale Points Management API.

```mermaid
classDiagram
    direction TB

    %% Controller Layer
    class SalePointController {
        -SalePointService salePointService
        +getAllSalePoints() ResponseEntity
        +getSalePointById(Integer id) ResponseEntity
        +createSalePoint(SalePointDTO dto) ResponseEntity
        +updateSalePoint(Integer id, SalePointDTO dto) ResponseEntity
        +deleteSalePoint(Integer id) ResponseEntity
    }

    class CostGraphController {
        -CostGraphService costGraphService
        -DijkstraService dijkstraService
        +addCost(CostDTO dto) ResponseEntity
        +removeCost(Integer idA, Integer idB) ResponseEntity
        +getNeighbors(Integer salePointId) ResponseEntity
        +getShortestPath(Integer from, Integer to) ResponseEntity
    }

    class AccreditationController {
        -AccreditationService accreditationService
        +createAccreditation(AccreditationRequest request) ResponseEntity
        +getAllAccreditations() ResponseEntity
        +getAccreditationsBySalePoint(Integer salePointId) ResponseEntity
    }

    %% Service Layer
    class SalePointService {
        -ConcurrentHashMap salePointsCache
        +initializeCache() void
        +resetCache() void
        +getAllSalePoints() List~SalePointDTO~
        +getSalePointById(Integer id) SalePointDTO
        +createSalePoint(SalePointDTO dto) SalePointDTO
        +updateSalePoint(Integer id, String name) SalePointDTO
        +deleteSalePoint(Integer id) void
    }

    class CostGraphService {
        -SalePointService salePointService
        -ConcurrentHashMap adjacencyList
        +initializeGraph() void
        +resetGraph() void
        +addEdge(Integer idA, Integer idB, Integer cost) void
        +removeEdge(Integer idA, Integer idB) void
        +getNeighbors(Integer salePointId) List~NeighborDTO~
        +getAdjacencyList() ConcurrentHashMap
    }

    class DijkstraService {
        -CostGraphService costGraphService
        -SalePointService salePointService
        +findShortestPath(Integer from, Integer to) ShortestPathDTO
        -reconstructPath(Map previous, Integer from, Integer to) List
    }

    class AccreditationService {
        -AccreditationRepository accreditationRepository
        -SalePointService salePointService
        +createAccreditation(AccreditationRequest request) AccreditationResponse
        +getAllAccreditations() List~AccreditationResponse~
        +getAccreditationsBySalePoint(Integer salePointId) List~AccreditationResponse~
    }

    %% Repository Layer
    class AccreditationRepository {
        <<interface>>
        +findBySalePointIdOrderByReceptionDateDesc(Integer salePointId) List
        +findAllByOrderByReceptionDateDesc() List
    }

    %% Entity
    class Accreditation {
        -Long id
        -BigDecimal amount
        -Integer salePointId
        -String salePointName
        -LocalDateTime receptionDate
    }

    %% DTOs (Records)
    class SalePointDTO {
        <<record>>
        +Integer id
        +String name
    }

    class CostDTO {
        <<record>>
        +Integer salePointIdA
        +Integer salePointIdB
        +Integer cost
    }

    class NeighborDTO {
        <<record>>
        +Integer id
        +String name
        +Integer cost
    }

    class ShortestPathDTO {
        <<record>>
        +List~Integer~ path
        +List~String~ pathNames
        +Integer totalCost
    }

    class AccreditationRequest {
        <<record>>
        +BigDecimal amount
        +Integer salePointId
    }

    class AccreditationResponse {
        <<record>>
        +Long id
        +BigDecimal amount
        +Integer salePointId
        +String salePointName
        +LocalDateTime receptionDate
    }

    %% Relationships
    SalePointController --> SalePointService : uses
    CostGraphController --> CostGraphService : uses
    CostGraphController --> DijkstraService : uses
    AccreditationController --> AccreditationService : uses

    CostGraphService --> SalePointService : uses
    DijkstraService --> CostGraphService : uses
    DijkstraService --> SalePointService : uses
    AccreditationService --> AccreditationRepository : uses
    AccreditationService --> SalePointService : uses

    AccreditationRepository ..> Accreditation : manages

    SalePointController ..> SalePointDTO : uses
    CostGraphController ..> CostDTO : uses
    CostGraphController ..> NeighborDTO : uses
    CostGraphController ..> ShortestPathDTO : uses
    AccreditationController ..> AccreditationRequest : uses
    AccreditationController ..> AccreditationResponse : uses
```

## Layer Descriptions

### Controller Layer
- Handles HTTP requests and responses
- Delegates business logic to services
- Returns appropriate HTTP status codes

### Service Layer
- Contains business logic
- Manages in-memory caches (SalePointService, CostGraphService)
- Implements algorithms (DijkstraService)

### Repository Layer
- JPA repository for database operations
- Manages Accreditation entity persistence

### Model Layer
- DTOs: Java records for immutable data transfer
- Entity: JPA entity for database mapping
