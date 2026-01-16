# Entity Relationship Diagram

## Overview

This diagram shows the data model relationships between in-memory caches and database entities.

```mermaid
erDiagram
    SALE_POINT_CACHE {
        Integer id PK "Unique identifier"
        String name "Location name"
    }

    COST_GRAPH_CACHE {
        Integer salePointIdA FK "First sale point"
        Integer salePointIdB FK "Second sale point"
        Integer cost "Travel cost >= 0"
    }

    ACCREDITATION {
        Long id PK "Auto-generated"
        BigDecimal amount "Transaction amount"
        Integer sale_point_id FK "Reference to sale point"
        String sale_point_name "Denormalized name"
        LocalDateTime reception_date "Server timestamp"
    }

    SALE_POINT_CACHE ||--o{ COST_GRAPH_CACHE : "connects to"
    SALE_POINT_CACHE ||--o{ ACCREDITATION : "referenced by"
```

## Data Model Details

### In-Memory Caches

#### 1. Sale Point Cache
- **Storage**: `ConcurrentHashMap<Integer, String>`
- **Thread-safe**: Yes, for concurrent access
- **Initialized with**: 10 default sale points

```
| ID | Name        |
|----|-------------|
| 1  | CABA        |
| 2  | GBA_1       |
| 3  | GBA_2       |
| 4  | Santa Fe    |
| 5  | Cordoba     |
| 6  | Misiones    |
| 7  | Salta       |
| 8  | Chubut      |
| 9  | Santa Cruz  |
| 10 | Catamarca   |
```

#### 2. Cost Graph Cache
- **Storage**: `ConcurrentHashMap<Integer, ConcurrentHashMap<Integer, Integer>>`
- **Structure**: Adjacency list representation
- **Properties**: Bidirectional edges (undirected graph)
- **Initialized with**: 14 default edges

```
| From | To | Cost |
|------|----|------|
| 1    | 2  | 2    |
| 1    | 3  | 3    |
| 2    | 3  | 5    |
| 2    | 4  | 10   |
| 1    | 4  | 11   |
| 4    | 5  | 5    |
| 2    | 5  | 14   |
| 6    | 7  | 32   |
| 8    | 9  | 11   |
| 10   | 7  | 5    |
| 3    | 8  | 10   |
| 5    | 8  | 30   |
| 10   | 5  | 5    |
| 4    | 6  | 6    |
```

### Database Entity

#### 3. Accreditation (PostgreSQL)
- **JPA Entity**: `@Entity` with `@GeneratedValue(IDENTITY)`
- **Denormalized**: `salePointName` stored for query efficiency
- **Indexed**: On `sale_point_id` and `reception_date`

## Constraints

| Constraint | Description |
|------------|-------------|
| Cost >= 0 | Travel costs cannot be negative |
| Self-loop cost = 0 | Cost from A to A is always 0 |
| Symmetric edges | Cost(A,B) = Cost(B,A) |
| Amount > 0 | Accreditation amount must be positive |
| SalePoint exists | Accreditation requires valid sale point |

## Graph Visualization

```mermaid
graph LR
    1((CABA)) --- |2| 2((GBA_1))
    1 --- |3| 3((GBA_2))
    1 --- |11| 4((Santa Fe))
    2 --- |5| 3
    2 --- |10| 4
    2 --- |14| 5((Cordoba))
    4 --- |5| 5
    4 --- |6| 6((Misiones))
    6 --- |32| 7((Salta))
    7 --- |5| 10((Catamarca))
    10 --- |5| 5
    3 --- |10| 8((Chubut))
    5 --- |30| 8
    8 --- |11| 9((Santa Cruz))
```
