package de.tum.cit.fop.maze.utils;

import de.tum.cit.fop.maze.map.Level;
import de.tum.cit.fop.maze.map.TileType;
import com.badlogic.gdx.math.Vector2;
import java.util.*;

/**
 * Implements the A* pathfinding algorithm.
 * Used to calculate the shortest path between two points on the game grid,
 * considering obstacles such as walls and traps.
 *
 * @author Andrii Synelnyk
 */
public class PathFinder {
    // Array representing 4 cardinal directions: Right, Left, Up, Down
    private static final int[][] DIRECTIONS = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

    /**
     * Helper class representing a node in the A* graph.
     * Holds the grid coordinates, a reference to the parent node, and the cost values (g, h, f).
     */
    public static class Node {
        int x, y;
        Node parent;
        float g, h;

        /**
         * Constructs a new Node.
         *
         * @param x      The x-coordinate on the grid.
         * @param y      The y-coordinate on the grid.
         * @param parent The parent node that led to this node.
         * @param g      The cost from the start node to this node.
         * @param h      Estimated cost (heuristic) from this node to the target.
         */
        Node(int x, int y, Node parent, float g, float h) {
            this.x = x; this.y = y; this.parent = parent; this.g = g; this.h = h;
        }

        /**
         * Calculates the total cost (f).
         * @return The sum of g and h.
         */
        float f() { return g + h; }
    }

    /**
     * Finds a path from a starting position to a target position using the A* algorithm.
     * It uses the Manhattan distance as a heuristic.
     * The search is limited by a maximum number of iterations to prevent performance issues on complex maps.
     * It avoids solid tiles and traps.
     *
     * @param level  The current level containing the map layout.
     * @param start  The starting world position.
     * @param target The target world position.
     * @return A list of {@link Vector2} points representing the path, or an empty list if no path is found.
     */
    public static List<Vector2> findPath(Level level, Vector2 start, Vector2 target) {
        int sx = (int) start.x, sy = (int) start.y;
        int tx = (int) target.x, ty = (int) target.y;

        // PriorityQueue orders nodes by lowest 'f' cost, ensuring we always explore the most promising path first
        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingDouble(Node::f));

        // Keeps track of visited nodes to prevent processing the same tile twice
        boolean[][] closed = new boolean[level.getWidth()][level.getHeight()];

        // Add start node. 'h' is calculated using Manhattan distance (abs(dx) + abs(dy))
        open.add(new Node(sx, sy, null, 0, Math.abs(sx - tx) + Math.abs(sy - ty)));

        int currentIteration = 0;
        final int maxIterations = 50;

        while (!open.isEmpty()) {
            Node cur = open.poll(); // Get the node with the lowest cost

            // If target reached, reconstruct the path by backtracking parents
            if (cur.x == tx && cur.y == ty || currentIteration >= maxIterations) {
                return buildPath(cur);
            }

            closed[cur.x][cur.y] = true; // Mark as visited

            for (int[] d : DIRECTIONS) {
                int nx = cur.x + d[0], ny = cur.y + d[1];

                // Check bounds (don't go outside the map)
                if (nx < 0 || ny < 0 || nx >= level.getWidth() || ny >= level.getHeight()) {
                    continue;
                }
                // Skip if already visited
                if (closed[nx][ny]) {
                    continue;
                }
                // Check for obstacles (Walls or Traps)
                TileType tile = level.getTile(nx, ny);
                if (tile.isSolid() || tile == TileType.Trap) {
                    continue;
                }

                // Add neighbor to queue. Cost 'g' increases by 1 for each step.
                open.add(new Node(nx, ny, cur, cur.g + 1, Math.abs(nx - tx) + Math.abs(ny - ty)));
            }

            currentIteration += 1;
        }
        return new ArrayList<>(); // Path is not found
    }

    /**
     * Reconstructs the path from the target node back to the start node.
     *
     * @param node The final node reached by the algorithm.
     * @return A list of vectors representing the complete path.
     */
    private static List<Vector2> buildPath(Node node) {
        List<Vector2> path = new ArrayList<>();
        while (node.parent != null) {
            path.add(new Vector2(node.x, node.y)); // Convert grid coordinates back to Vector2
            node = node.parent;
        }
        Collections.reverse(path);
        return path;
    }
}
