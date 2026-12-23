package com.johnpickup.aoc2026;

import com.johnpickup.util.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;


public class Day9 {
    static boolean isTest;

    public static void main(String[] args) {
        List<String> inputFilenames = getInputFilenames("2026", "Day9");
        for (String inputFilename : inputFilenames) {
            long start = System.currentTimeMillis();
            System.out.println(inputFilename);
            isTest = inputFilename.contains("test");

            try (Stream<String> stream = Files.lines(Paths.get(inputFilename))) {
                List<String> lines = stream
                        .filter(s -> !s.isEmpty())
                        .toList();

                CircuitBoard circuitBoard = new CircuitBoard(lines);

                System.out.println("Part 1: " + circuitBoard.part1());
                System.out.println("Part 2: " + circuitBoard.part2());

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static class CircuitBoard {
        public static final char UNKNOWN = '.';
        public static final char NORTH_SOUTH = '|';
        public static final char EAST_WEST = '-';
        public static final char BOUNDARY = ' ';
        public static final char BLOCKED = '#';
        public static final char EAST_SOUTH = 'F';
        public static final char WEST_SOUTH = '7';
        public static final char WEST_NORTH = 'J';
        public static final char EAST_NORTH = 'L';
        final CharGrid grid;

        CircuitBoard(List<String> lines) {
            grid = new CharGrid(lines);
        }

        CircuitBoard(CharGrid sourceGrid) {
            grid = new CharGrid(sourceGrid);
        }

        @Override
        public String toString() {
            return grid.toString();
        }

        public long part1() {
            solve();
            return calcCost(grid);
        }

        void solve() {
            int solved;
            do {
                solved = solveStep();
            } while (solved > 0);
        }

        private int solveStep() {
            int result = 0;
            Set<Coord> unknowns = grid.findCells(UNKNOWN);
            for (Coord unknown : unknowns) {
                Set<Character> possible = possibleValues(unknown);
                if (possible.size() == 1) {
                    char found = possible.stream().findFirst().orElseThrow();
                    grid.setCell(unknown, found);
                    result++;
                }
            }
            return result;
        }

        private Set<Character> possibleValues(Coord unknown) {
            Set<Character> result = new HashSet<>(ALL_CONNECTORS);
            for (Direction direction : Direction.values()) {
                Character cellInDirection = grid.getCell(unknown.move(direction, 1));
                Set<Character> possible = VALID_COMING_FROM.get(p(cellInDirection, direction.opposite()));
                result = Sets.intersection(result, possible);
            }
            return result;
        }

        private static final Set<Character> ALL_CONNECTORS = Set.of(NORTH_SOUTH, EAST_WEST, EAST_SOUTH, WEST_SOUTH, WEST_NORTH, EAST_NORTH);
        private static final Set<Character> NORTH_CONNECTORS = Set.of(NORTH_SOUTH, WEST_NORTH, EAST_NORTH);
        private static final Set<Character> NOT_NORTH_CONNECTORS = Set.of(EAST_WEST, WEST_SOUTH, EAST_SOUTH);
        private static final Set<Character> SOUTH_CONNECTORS = Set.of(NORTH_SOUTH, WEST_SOUTH, EAST_SOUTH);
        private static final Set<Character> NOT_SOUTH_CONNECTORS = Set.of(EAST_WEST, WEST_NORTH, EAST_NORTH);
        private static final Set<Character> EAST_CONNECTORS = Set.of(EAST_NORTH, EAST_SOUTH, EAST_WEST);
        private static final Set<Character> NOT_EAST_CONNECTORS = Set.of(WEST_NORTH, WEST_SOUTH, NORTH_SOUTH);
        private static final Set<Character> WEST_CONNECTORS = Set.of(WEST_NORTH, WEST_SOUTH, EAST_WEST);
        private static final Set<Character> NOT_WEST_CONNECTORS = Set.of(EAST_NORTH, EAST_SOUTH, NORTH_SOUTH);
        private static final Map<Pair<Character, Direction>, Set<Character>> VALID_COMING_FROM = new HashMap<>();
        
        static {
            VALID_COMING_FROM.put(p(NORTH_SOUTH, Direction.NORTH), SOUTH_CONNECTORS);
            VALID_COMING_FROM.put(p(NORTH_SOUTH, Direction.SOUTH), NORTH_CONNECTORS);
            VALID_COMING_FROM.put(p(NORTH_SOUTH, Direction.EAST), NOT_WEST_CONNECTORS);
            VALID_COMING_FROM.put(p(NORTH_SOUTH, Direction.WEST), NOT_EAST_CONNECTORS);

            VALID_COMING_FROM.put(p(EAST_WEST, Direction.NORTH), NOT_SOUTH_CONNECTORS);
            VALID_COMING_FROM.put(p(EAST_WEST, Direction.SOUTH), NOT_NORTH_CONNECTORS);
            VALID_COMING_FROM.put(p(EAST_WEST, Direction.EAST), WEST_CONNECTORS);
            VALID_COMING_FROM.put(p(EAST_WEST, Direction.WEST), EAST_CONNECTORS);

            VALID_COMING_FROM.put(p(EAST_SOUTH, Direction.NORTH), NOT_SOUTH_CONNECTORS);
            VALID_COMING_FROM.put(p(EAST_SOUTH, Direction.SOUTH), NORTH_CONNECTORS);
            VALID_COMING_FROM.put(p(EAST_SOUTH, Direction.EAST), WEST_CONNECTORS);
            VALID_COMING_FROM.put(p(EAST_SOUTH, Direction.WEST), NOT_EAST_CONNECTORS);

            VALID_COMING_FROM.put(p(WEST_SOUTH, Direction.NORTH), NOT_SOUTH_CONNECTORS);
            VALID_COMING_FROM.put(p(WEST_SOUTH, Direction.SOUTH), NORTH_CONNECTORS);
            VALID_COMING_FROM.put(p(WEST_SOUTH, Direction.EAST), NOT_WEST_CONNECTORS);
            VALID_COMING_FROM.put(p(WEST_SOUTH, Direction.WEST), EAST_CONNECTORS);

            VALID_COMING_FROM.put(p(WEST_NORTH, Direction.NORTH), SOUTH_CONNECTORS);
            VALID_COMING_FROM.put(p(WEST_NORTH, Direction.SOUTH), NOT_NORTH_CONNECTORS);
            VALID_COMING_FROM.put(p(WEST_NORTH, Direction.EAST), NOT_WEST_CONNECTORS);
            VALID_COMING_FROM.put(p(WEST_NORTH, Direction.WEST), EAST_CONNECTORS);

            VALID_COMING_FROM.put(p(EAST_NORTH, Direction.NORTH), SOUTH_CONNECTORS);
            VALID_COMING_FROM.put(p(EAST_NORTH, Direction.SOUTH), NOT_NORTH_CONNECTORS);
            VALID_COMING_FROM.put(p(EAST_NORTH, Direction.EAST), WEST_CONNECTORS);
            VALID_COMING_FROM.put(p(EAST_NORTH, Direction.WEST), NOT_EAST_CONNECTORS);

            VALID_COMING_FROM.put(p(UNKNOWN, Direction.NORTH), ALL_CONNECTORS);
            VALID_COMING_FROM.put(p(UNKNOWN, Direction.SOUTH), ALL_CONNECTORS);
            VALID_COMING_FROM.put(p(UNKNOWN, Direction.EAST), ALL_CONNECTORS);
            VALID_COMING_FROM.put(p(UNKNOWN, Direction.WEST), ALL_CONNECTORS);

            VALID_COMING_FROM.put(p(BOUNDARY, Direction.NORTH), NOT_SOUTH_CONNECTORS);
            VALID_COMING_FROM.put(p(BOUNDARY, Direction.SOUTH), NOT_NORTH_CONNECTORS);
            VALID_COMING_FROM.put(p(BOUNDARY, Direction.EAST), NOT_WEST_CONNECTORS);
            VALID_COMING_FROM.put(p(BOUNDARY, Direction.WEST), NOT_EAST_CONNECTORS);

            VALID_COMING_FROM.put(p(BLOCKED, Direction.NORTH), NOT_SOUTH_CONNECTORS);
            VALID_COMING_FROM.put(p(BLOCKED, Direction.SOUTH), NOT_NORTH_CONNECTORS);
            VALID_COMING_FROM.put(p(BLOCKED, Direction.EAST), NOT_WEST_CONNECTORS);
            VALID_COMING_FROM.put(p(BLOCKED, Direction.WEST), NOT_EAST_CONNECTORS);
        }

        private static Pair<Character, Direction> p(Character c, Direction d) {
            return new Pair<>(c, d);
        }

        static Map<Character, Long> costs = new HashMap<>();

        static {
            costs.put('.', 0L);
            costs.put('#', 0L);
            costs.put(NORTH_SOUTH, 2L);
            costs.put(EAST_WEST, 3L);
            costs.put(EAST_SOUTH, 5L);
            costs.put(WEST_SOUTH, 7L);
            costs.put(EAST_NORTH, 11L);
            costs.put(WEST_NORTH, 13L);
        }

        static private long calcCost(CharGrid grid) {
            Set<Coord> allCells = grid.allCells().collect(Collectors.toSet());
            return allCells.stream()
                    .map(c -> cellCost(grid, c))
                    .reduce(0L, Long::sum);
        }

        static private long cellCost(CharGrid grid, Coord coord) {
            long cost = costs.get(grid.getCell(coord))
                    * (1 + (coord.getY()) + (coord.getX() * 1000L));
            return cost;
        }

        public long part2() {
            System.out.println("Initial board:");
            System.out.println(grid);
            
            solve();
            
            System.out.println("After constraint propagation:");
            System.out.println(grid);
            System.out.println("Unknowns remaining: " + grid.findCells(UNKNOWN).size());
            
            CircuitBoard solution = findSolutionOptimized(this);
            if (solution == null) {
                throw new RuntimeException("No solution found");
            }
            System.out.println("Solution:");
            System.out.println(solution);
            return calcCost(solution.grid);
        }

        /**
         * Optimized search with:
         * 1. Choose cell with fewest options first (MRV heuristic)
         * 2. Early pruning on loop detection
         * 3. Minimal copying
         */
        private static CircuitBoard findSolutionOptimized(CircuitBoard board) {
            board.solve();
            
            if (board.isComplete()) {
                return board.hasSmallLoop() ? null : board;
            }
            
            Coord bestUnknown = null;
            Set<Character> bestOptions = null;
            int minOptions = Integer.MAX_VALUE;
            
            for (Coord unknown : board.grid.findCells(UNKNOWN)) {
                Set<Character> options = board.possibleValues(unknown);
                if (options.isEmpty()) {
                    return null; // Dead end
                }
                if (options.size() < minOptions) {
                    minOptions = options.size();
                    bestUnknown = unknown;
                    bestOptions = options;
                }
            }
            
            if (bestUnknown == null) {
                return null;
            }
            
            for (Character option : bestOptions) {
                CircuitBoard copy = new CircuitBoard(board.grid);
                copy.grid.setCell(bestUnknown, option);
                
                copy.solve();
                
                if (copy.hasSmallLoop()) {
                    continue;
                }
                
                CircuitBoard solution = findSolutionOptimized(copy);
                if (solution != null) {
                    return solution;
                }
            }
            
            return null;
        }

        private boolean isComplete() {
            return grid.findCells(UNKNOWN).isEmpty();
        }

        /**
         * Optimized loop detection - only check newly placed connectors
         */
        private boolean hasSmallLoop() {
            Set<Coord> knownCells = getKnownCells();
            int singleLoopSize = grid.size() - grid.findCells(BLOCKED).size();
            
            Set<Coord> visited = new HashSet<>();
            
            while (!knownCells.isEmpty()) {
                Coord start = knownCells.iterator().next();
                
                // Follow this component
                Set<Coord> component = new HashSet<>();
                boolean isLoop = followComponent(start, component);
                
                knownCells.removeAll(component);
                visited.addAll(component);
                
                if (isLoop && component.size() < singleLoopSize) {
                    return true;
                }
            }
            return false;
        }

        private boolean followComponent(Coord start, Set<Coord> component) {
            Coord prev = null;
            Coord curr = start;
            
            while (curr != null && !component.contains(curr)) {
                component.add(curr);
                Set<Coord> neighbors = connected(curr);
                neighbors.remove(prev);
                prev = curr;
                curr = neighbors.isEmpty() ? null : neighbors.iterator().next();
            }
            
            return curr != null && curr.equals(start);
        }

        private Set<Coord> getKnownCells() {
            Set<Coord> result = new HashSet<>();
            for (Character connector : ALL_CONNECTORS) {
                result.addAll(grid.findCells(connector));
            }
            return result;
        }

        private Set<Coord> connected(Coord c) {
            Set<Coord> result = new HashSet<>();
            char cell = grid.getCell(c);
            switch (cell) {
                case NORTH_SOUTH:
                    result.addAll(ifKnown(c.north()));
                    result.addAll(ifKnown(c.south()));
                    break;
                case EAST_WEST:
                    result.addAll(ifKnown(c.east()));
                    result.addAll(ifKnown(c.west()));
                    break;
                case EAST_NORTH:
                    result.addAll(ifKnown(c.north()));
                    result.addAll(ifKnown(c.east()));
                    break;
                case WEST_NORTH:
                    result.addAll(ifKnown(c.north()));
                    result.addAll(ifKnown(c.west()));
                    break;
                case EAST_SOUTH:
                    result.addAll(ifKnown(c.south()));
                    result.addAll(ifKnown(c.east()));
                    break;
                case WEST_SOUTH:
                    result.addAll(ifKnown(c.south()));
                    result.addAll(ifKnown(c.west()));
                    break;
            }
            return result;
        }

        private Set<Coord> ifKnown(Coord c) {
            char cell = grid.getCell(c);
            return (cell == UNKNOWN || cell == BLOCKED || cell == BOUNDARY) ? Set.of() : Set.of(c);
        }
    }
}
