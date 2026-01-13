package com.gennari.demo.service;

import com.gennari.demo.exception.NoPathFoundException;
import com.gennari.demo.model.dto.NeighborDTO;
import com.gennari.demo.model.dto.ShortestPathDTO;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class DijkstraService {

    private final CostGraphService costGraphService;
    private final SalePointService salePointService;

    public ShortestPathDTO findShortestPath(Integer from, Integer to) {
        log.info("Finding shortest path from {} to {}", from, to);

        // Validate nodes exist
        salePointService.getSalePointById(from);
        salePointService.getSalePointById(to);

        // Handle same node case
        if (from.equals(to)) {
            String name = salePointService.getSalePointById(from).name();
            return new ShortestPathDTO(List.of(from), List.of(name), 0);
        }

        // Initialize data structures
        Map<Integer, Integer> distances = new HashMap<>();
        Map<Integer, Integer> previous = new HashMap<>();
        PriorityQueue<Node> queue = new PriorityQueue<>();
        Set<Integer> visited = new HashSet<>();

        // Start with source node
        distances.put(from, 0);
        queue.offer(new Node(from, 0));

        // Run Dijkstra's algorithm
        while (!queue.isEmpty()) {
            Node current = queue.poll();

            // Skip if already visited
            if (visited.contains(current.id)) {
                continue;
            }
            visited.add(current.id);

            // Early termination if we reached the destination
            if (current.id.equals(to)) {
                break;
            }

            // Process neighbors
            List<NeighborDTO> neighbors = costGraphService.getNeighbors(current.id);
            for (NeighborDTO neighbor : neighbors) {
                if (visited.contains(neighbor.id())) {
                    continue;
                }

                int newDistance = distances.get(current.id) + neighbor.cost();
                int currentDistance = distances.getOrDefault(neighbor.id(), Integer.MAX_VALUE);

                if (newDistance < currentDistance) {
                    distances.put(neighbor.id(), newDistance);
                    previous.put(neighbor.id(), current.id);
                    queue.offer(new Node(neighbor.id(), newDistance));
                }
            }
        }

        // Check if destination was reached
        if (!distances.containsKey(to)) {
            throw new NoPathFoundException("No path found from " + from + " to " + to);
        }

        // Reconstruct path
        List<Integer> path = reconstructPath(previous, from, to);
        List<String> pathNames = path.stream()
                .map(id -> salePointService.getSalePointById(id).name())
                .toList();
        Integer totalCost = distances.get(to);

        log.info("Shortest path found: {} with total cost {}", path, totalCost);
        return new ShortestPathDTO(path, pathNames, totalCost);
    }

    private List<Integer> reconstructPath(Map<Integer, Integer> previous, Integer from, Integer to) {
        LinkedList<Integer> path = new LinkedList<>();
        Integer current = to;

        while (current != null) {
            path.addFirst(current);
            if (current.equals(from)) {
                break;
            }
            current = previous.get(current);
        }

        return path;
    }

    @AllArgsConstructor
    private static class Node implements Comparable<Node> {
        Integer id;
        Integer distance;

        @Override
        public int compareTo(Node other) {
            return this.distance.compareTo(other.distance);
        }
    }
}
