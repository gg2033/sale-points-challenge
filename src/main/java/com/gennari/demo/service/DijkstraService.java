package com.gennari.demo.service;

import com.gennari.demo.exception.NoPathFoundException;
import com.gennari.demo.model.dto.NeighborDTO;
import com.gennari.demo.model.dto.ShortestPathDTO;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service implementing Dijkstra's shortest path algorithm for finding
 * minimum cost routes between sale points.
 *
 * <h2>Algorithm Overview</h2>
 * <p>Dijkstra's algorithm finds the shortest path from a source node to all
 * other nodes in a weighted graph with non-negative edge weights. This
 * implementation uses a priority queue (min-heap) for optimal performance.</p>
 *
 * <h2>Time Complexity</h2>
 * <ul>
 *   <li><b>O((V + E) log V)</b> where V = number of vertices, E = number of edges</li>
 *   <li>Each vertex is processed once: O(V)</li>
 *   <li>Each edge is relaxed once: O(E)</li>
 *   <li>Priority queue operations: O(log V)</li>
 * </ul>
 *
 * <h2>Space Complexity</h2>
 * <ul>
 *   <li><b>O(V)</b> for distances, previous, and visited sets</li>
 *   <li>Priority queue can hold up to V elements</li>
 * </ul>
 *
 * <h2>Data Structures Used</h2>
 * <ul>
 *   <li>{@code Map<Integer, Integer> distances} - Shortest known distance to each node</li>
 *   <li>{@code Map<Integer, Integer> previous} - Previous node in shortest path</li>
 *   <li>{@code PriorityQueue<Node>} - Min-heap for selecting next node to process</li>
 *   <li>{@code Set<Integer> visited} - Nodes already fully processed</li>
 * </ul>
 *
 * @author Gustavo Gennari
 * @version 1.0
 * @see CostGraphService
 * @see ShortestPathDTO
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DijkstraService {

    private final CostGraphService costGraphService;
    private final SalePointService salePointService;

    /**
     * Finds the shortest (minimum cost) path between two sale points.
     *
     * <h3>Algorithm Steps</h3>
     * <ol>
     *   <li>Validate that both source and destination nodes exist</li>
     *   <li>Handle trivial case where source equals destination (cost = 0)</li>
     *   <li>Initialize distances: source = 0, all others = infinity</li>
     *   <li>Use priority queue to always process the node with minimum distance</li>
     *   <li>For each unvisited neighbor, relax the edge if a shorter path is found</li>
     *   <li>Stop early when destination is reached (optimization)</li>
     *   <li>Reconstruct path by backtracking through the previous map</li>
     * </ol>
     *
     * <h3>Edge Cases</h3>
     * <ul>
     *   <li>Same source and destination: Returns path with single node, cost = 0</li>
     *   <li>No path exists: Throws {@link NoPathFoundException}</li>
     *   <li>Invalid node IDs: Throws {@link com.gennari.demo.exception.SalePointNotFoundException}</li>
     * </ul>
     *
     * @param from the starting sale point ID
     * @param to   the destination sale point ID
     * @return {@link ShortestPathDTO} containing the path, path names, and total cost
     * @throws com.gennari.demo.exception.SalePointNotFoundException if either sale point does not exist
     * @throws NoPathFoundException                                  if no path exists between the two points
     */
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

    /**
     * Reconstructs the shortest path by backtracking through the previous node map.
     *
     * <p>Starting from the destination node, follows the previous pointers back to
     * the source node, building the path in reverse order using a LinkedList for
     * O(1) insertion at the front.</p>
     *
     * @param previous map of node ID to its previous node ID in the shortest path
     * @param from     the source node ID
     * @param to       the destination node ID
     * @return ordered list of node IDs from source to destination
     */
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

    /**
     * Internal node class for priority queue ordering.
     *
     * <p>Implements {@link Comparable} to enable the priority queue to order
     * nodes by their current shortest distance, ensuring Dijkstra's greedy
     * selection of the minimum distance node at each step.</p>
     */
    @AllArgsConstructor
    private static class Node implements Comparable<Node> {
        /** The sale point ID. */
        Integer id;
        /** Current shortest known distance to this node. */
        Integer distance;

        /**
         * Compares nodes by distance for priority queue ordering.
         *
         * @param other the node to compare against
         * @return negative if this node has smaller distance, positive if larger, 0 if equal
         */
        @Override
        public int compareTo(Node other) {
            return this.distance.compareTo(other.distance);
        }
    }
}
