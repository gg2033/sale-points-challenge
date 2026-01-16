# Sequence Diagram - Dijkstra's Shortest Path Algorithm

## Overview

This diagram shows the flow of the shortest path calculation using Dijkstra's algorithm.

```mermaid
sequenceDiagram
    autonumber
    participant Client
    participant Controller as CostGraphController
    participant Dijkstra as DijkstraService
    participant SalePoint as SalePointService
    participant CostGraph as CostGraphService

    Client->>Controller: GET /api/costs/shortest-path?from=1&to=5
    activate Controller

    Controller->>Dijkstra: findShortestPath(1, 5)
    activate Dijkstra

    Note over Dijkstra: Validate source and destination nodes exist
    Dijkstra->>SalePoint: getSalePointById(1)
    activate SalePoint
    SalePoint-->>Dijkstra: SalePointDTO(1, "CABA")
    deactivate SalePoint

    Dijkstra->>SalePoint: getSalePointById(5)
    activate SalePoint
    SalePoint-->>Dijkstra: SalePointDTO(5, "Cordoba")
    deactivate SalePoint

    Note over Dijkstra: Initialize data structures
    Note over Dijkstra: distances = {1: 0}<br/>previous = {}<br/>visited = {}<br/>queue = [(1, 0)]

    loop While queue is not empty
        Note over Dijkstra: Poll node with minimum distance

        alt Node already visited
            Note over Dijkstra: Skip to next iteration
        else Node not visited
            Note over Dijkstra: Mark node as visited

            alt Current node == destination
                Note over Dijkstra: Early termination - path found
            else Current node != destination
                Dijkstra->>CostGraph: getAdjacencyList()
                activate CostGraph
                CostGraph-->>Dijkstra: Map of neighbors
                deactivate CostGraph

                loop For each unvisited neighbor
                    Note over Dijkstra: Calculate new distance
                    alt New distance < current distance
                        Note over Dijkstra: Update distances[neighbor]<br/>Update previous[neighbor]<br/>Add to priority queue
                    end
                end
            end
        end
    end

    alt Destination unreachable
        Dijkstra-->>Controller: throw NoPathFoundException
        Controller-->>Client: 422 Unprocessable Entity
    else Path found
        Note over Dijkstra: Reconstruct path using previous map

        loop Build path names
            Dijkstra->>SalePoint: getSalePointById(nodeId)
            activate SalePoint
            SalePoint-->>Dijkstra: SalePointDTO(id, name)
            deactivate SalePoint
        end

        Dijkstra-->>Controller: ShortestPathDTO([1,2,4,5], ["CABA","GBA_1","Santa Fe","Cordoba"], 17)
        deactivate Dijkstra

        Controller-->>Client: 200 OK + ShortestPathDTO
        deactivate Controller
    end
```

## Algorithm Steps

1. **Initialization**: Set source distance to 0, all others to infinity
2. **Main Loop**: Process nodes in order of minimum distance
3. **Relaxation**: Update neighbor distances if shorter path found
4. **Early Termination**: Stop when destination is reached (optimization)
5. **Path Reconstruction**: Backtrack through previous map

## Time Complexity

- **O((V + E) log V)** where V = vertices, E = edges
- Uses priority queue for optimal node selection

## Data Structures

| Structure | Purpose |
|-----------|---------|
| `distances` | Map of node -> shortest known distance |
| `previous` | Map of node -> previous node in path |
| `visited` | Set of fully processed nodes |
| `PriorityQueue` | Min-heap for selecting next node |
