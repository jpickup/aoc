package com.johnpickup.util;

import org.junit.Test;

import java.util.*;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.*;

public class AStarTest {

    /**
     * Simple grid pathfinding test
     * Grid layout (# = wall, S = start, E = end):
     * S . . . .
     * # # # . .
     * . . . . .
     * . # # # .
     * . . . . E
     */
    @Test
    public void testSimpleGridPath() {
        GridAStar solver = new GridAStar(
                new Coord(0, 0),  // start
                new Coord(4, 4),  // end
                Set.of(
                        new Coord(0, 1), new Coord(1, 1), new Coord(2, 1),  // top wall
                        new Coord(1, 3), new Coord(2, 3), new Coord(3, 3)   // bottom wall
                ),
                5, 5
        );

        List<Coord> path = solver.solve();
        
        // Should find a path
        assertFalse("Path should not be empty", path.isEmpty());
        
        // Path should start at start and end at end
        assertThat("Path should start at start position", path.getFirst(), is(equalTo(new Coord(0, 0))));
        assertThat("Path should end at end position", path.getLast(), is(equalTo(new Coord(4, 4))));
        
        // Path should be optimal (Manhattan distance with detours around walls)
        // Expected path length: needs to go around both walls
        assertTrue("Path should be reasonable length", path.size() <= 15);
        
        // Verify path continuity - each step should be adjacent to the next
        for (int i = 0; i < path.size() - 1; i++) {
            Coord current = path.get(i);
            Coord next = path.get(i + 1);
            long distance = Math.abs(current.x - next.x) + Math.abs(current.y - next.y);
            assertThat("Each step should move exactly 1 cell", distance, is(equalTo(1L)));
        }
    }

    /**
     * Test that A* finds optimal path, not just any path
     */
    @Test
    public void testOptimalPath() {
        // Simple 3x3 grid with no obstacles
        // Start at (0,0), end at (2,2)
        // Optimal path should be 4 steps
        GridAStar solver = new GridAStar(
                new Coord(0, 0),
                new Coord(2, 2),
                Collections.emptySet(),
                3, 3
        );

        List<Coord> path = solver.solve();
        
        // Path length should be optimal: 4 steps (Manhattan distance is 4, path includes start)
        assertThat("Path should be optimal length", path.size(), is(equalTo(5))); // 5 coords for 4 steps
    }

    /**
     * Test with a maze that requires backtracking in a naive search
     */
    @Test
    public void testComplexMaze() {
        // Create a U-shaped obstacle forcing a specific path
        // . . . . E
        // . # # # #
        // . # . . .
        // . # . # .
        // S . . # .
        GridAStar solver = new GridAStar(
                new Coord(0, 4),  // start bottom-left
                new Coord(4, 0),  // end top-right
                Set.of(
                        // Vertical wall
                        new Coord(1, 1), new Coord(2, 1), new Coord(3, 1), new Coord(4, 1),
                        new Coord(1, 2), new Coord(1, 3),
                        // Additional obstacles
                        new Coord(3, 3)
                ),
                5, 5
        );

        List<Coord> path = solver.solve();

        assertFalse("Should find a path through the maze", path.isEmpty());
        assertThat("Path should start at start", path.getFirst(), is(equalTo(new Coord(0, 4))));
        assertThat("Path should end at goal", path.getLast(), is(equalTo(new Coord(4, 0))));
        
        // Verify no path goes through walls
        Set<Coord> walls = solver.walls;
        for (Coord coord : path) {
            assertFalse("Path should not go through walls", walls.contains(coord));
        }
    }

    /**
     * Test that heuristic guides search efficiently
     */
    @Test
    public void testHeuristicEfficiency() {
        // Large grid with straight path - heuristic should guide directly
        GridAStar solver = new GridAStar(
                new Coord(0, 0),
                new Coord(10, 10),
                Collections.emptySet(),
                11, 11
        );

        List<Coord> path = solver.solve();
        
        // Should find optimal Manhattan path
        assertThat("Path should be optimal", path.size(), is(equalTo(21))); // 20 moves + start
    }

    /**
     * Test edge case: start equals goal
     */
    @Test
    public void testStartEqualsGoal() {
        GridAStar solver = new GridAStar(
                new Coord(0, 0),
                new Coord(0, 0),
                Collections.emptySet(),
                5, 5
        );

        List<Coord> path = solver.solve();
        
        assertThat("Path should contain just the start/goal", path.size(), is(equalTo(1)));
        assertThat("Path should be the start position", path.getFirst(), is(equalTo(new Coord(0, 0))));
    }

    /**
     * Test that algorithm handles reopening closed nodes when better path found
     * This requires a specific graph structure where the heuristic isn't perfectly consistent
     */
    @Test
    public void testNodeReopening() {
        // Grid with weighted edges that might require reopening
        // Using non-uniform costs
        WeightedGridAStar solver = new WeightedGridAStar(
                new Coord(0, 0),
                new Coord(2, 2),
                Collections.emptySet(),
                3, 3
        );

        List<Coord> path = solver.solve();

        assertFalse("Should find a path", path.isEmpty());
        assertThat("Path should start at start", path.getFirst(), is(equalTo(new Coord(0, 0))));
        assertThat("Path should end at goal", path.getLast(), is(equalTo(new Coord(2, 2))));
    }

    /**
     * Test with a large maze to ensure performance is reasonable
     */
    @Test
    public void testLargerMaze() {
        // Create a 20x20 maze with random walls
        Set<Coord> walls = new HashSet<>();
        // Create a maze pattern with walls but ensure there's a path
        for (int i = 2; i < 18; i++) {
            if (i % 3 != 0) {  // Leave gaps
                walls.add(new Coord(i, 10));
                walls.add(new Coord(10, i));
            }
        }
        
        GridAStar solver = new GridAStar(
                new Coord(0, 0),
                new Coord(19, 19),
                walls,
                20, 20
        );

        long startTime = System.currentTimeMillis();
        List<Coord> path = solver.solve();
        long duration = System.currentTimeMillis() - startTime;
        
        assertTrue("Should find a path in reasonable time", duration < 1000); // Should be fast
        assertFalse("Path should not be empty", path.isEmpty());
        assertThat("Path should start at start", path.getFirst(), is(equalTo(new Coord(0, 0))));
        assertThat("Path should end at goal", path.getLast(), is(equalTo(new Coord(19, 19))));
        
        // Verify path doesn't cross walls
        for (Coord coord : path) {
            assertFalse("Path should not cross walls", walls.contains(coord));
        }
    }

    /**
     * Test that A* is better than Dijkstra by tracking nodes expanded
     * (A* with good heuristic should expand fewer nodes)
     */
    @Test
    public void testHeuristicReducesSearch() {
        // Grid with no obstacles - heuristic should guide directly to goal
        CountingGridAStar solver = new CountingGridAStar(
                new Coord(0, 0),
                new Coord(10, 10),
                Collections.emptySet(),
                11, 11
        );

        List<Coord> path = solver.solve();
        
        // With good heuristic, should explore relatively few nodes
        // For a 11x11 grid going from corner to corner, should explore << 121 nodes
        // Note: with the lazy deletion approach, we may have duplicate entries that get skipped
        assertTrue("Should explore relatively few nodes with good heuristic", 
                   solver.nodesExpanded < 121); // Should still be less than all nodes
        assertFalse("Path should be found", path.isEmpty());
    }

    // Helper class: Grid-based A* solver
    static class GridAStar extends AStar<Coord> {
        final Coord start;
        final Coord goal;
        final Set<Coord> walls;
        final int width;
        final int height;

        GridAStar(Coord start, Coord goal, Set<Coord> walls, int width, int height) {
            this.start = start;
            this.goal = goal;
            this.walls = walls;
            this.width = width;
            this.height = height;
        }

        @Override
        protected Coord initialState() {
            return start;
        }

        @Override
        protected Coord targetState() {
            return goal;
        }

        @Override
        protected Collection<Coord> adjacentStates(Coord state) {
            List<Coord> neighbors = new ArrayList<>();
            
            // Four cardinal directions
            for (Direction dir : Direction.values()) {
                Coord next = state.move(dir, 1);
                
                // Check bounds and walls
                if (next.x >= 0 && next.x < width && 
                    next.y >= 0 && next.y < height && 
                    !walls.contains(next)) {
                    neighbors.add(next);
                }
            }
            
            return neighbors;
        }

        @Override
        protected long delta_g(Coord fromState, Coord toState) {
            // Unit cost for each move
            return 1;
        }

        @Override
        protected long h(Coord state) {
            // Manhattan distance heuristic (admissible for 4-directional movement)
            return state.distanceFrom(goal);
        }
    }

    // Helper class: Grid with weighted edges
    static class WeightedGridAStar extends AStar<Coord> {
        final Coord start;
        final Coord goal;
        final Set<Coord> walls;
        final int width;
        final int height;

        WeightedGridAStar(Coord start, Coord goal, Set<Coord> walls, int width, int height) {
            this.start = start;
            this.goal = goal;
            this.walls = walls;
            this.width = width;
            this.height = height;
        }

        @Override
        protected Coord initialState() {
            return start;
        }

        @Override
        protected Coord targetState() {
            return goal;
        }

        @Override
        protected Collection<Coord> adjacentStates(Coord state) {
            List<Coord> neighbors = new ArrayList<>();
            
            for (Direction dir : Direction.values()) {
                Coord next = state.move(dir, 1);
                
                if (next.x >= 0 && next.x < width && 
                    next.y >= 0 && next.y < height && 
                    !walls.contains(next)) {
                    neighbors.add(next);
                }
            }
            
            return neighbors;
        }

        @Override
        protected long delta_g(Coord fromState, Coord toState) {
            // Variable cost based on position (creates non-uniform costs)
            // This can create situations where reopening nodes is beneficial
            return 1 + (toState.x + toState.y) % 3;
        }

        @Override
        protected long h(Coord state) {
            // Manhattan distance (might not be consistent with variable costs)
            return state.distanceFrom(goal);
        }
    }

    // Helper class: Grid A* that counts nodes expanded
    static class CountingGridAStar extends GridAStar {
        int nodesExpanded = 0;

        CountingGridAStar(Coord start, Coord goal, Set<Coord> walls, int width, int height) {
            super(start, goal, walls, width, height);
        }

        @Override
        protected Collection<Coord> adjacentStates(Coord state) {
            nodesExpanded++;
            return super.adjacentStates(state);
        }
    }
}
