package com.johnpickup.aoc2026;

import com.johnpickup.util.*;
import lombok.EqualsAndHashCode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day9BFS {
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

    @EqualsAndHashCode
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

        CircuitBoard(CircuitBoard source) {
            grid = new CharGrid(source.grid);
        }

        @Override
        public String toString() {
            return grid.toString();
        }

        public long part1() {
            solve();
            return calcCost(grid);
        }

        private void testCost() {
            String test = """
                    F-7
                    |#|
                    L-J
                    """;
            List<String> l = Arrays.stream(test.split("\n")).filter(s -> !s.isEmpty()).toList();
            CharGrid grid = new CharGrid(l);
            System.out.println(calcCost(grid));
        }

        void solve() {
            int solved;
            do {
                solved = solveStep();
                //System.out.println(grid);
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
            // position factor. The position factor starts at 1; it goes up by 1 for each tile between this tile
            // and the top edge of the board, and it goes up by 1000 for each tile between this tile and the left edge of the board.
            long cost = costs.get(grid.getCell(coord))
                    * (1 + (coord.getY()) + (coord.getX() * 1000L));
            return cost;
        }

        public long part2() {
            System.out.println(grid);
            CircuitBoard solution = findSolution(this);
            return calcCost(solution.grid);
        }

        private static CircuitBoard findSolution(CircuitBoard board) {
            Set<CircuitBoard> visited = new HashSet<>();
            Set<CircuitBoard> nextBoards = new HashSet<>();
            nextBoards.add(board);

            while (!nextBoards.isEmpty()) {
                System.out.printf("V:%d N:%d %n", visited.size(), nextBoards.size());
                CircuitBoard potential = nextBoards.stream()
                        .min(Comparator.comparingInt(CircuitBoard::unknownCount))
                        .orElseThrow();
                nextBoards.remove(potential);
                visited.add(potential);
//                Set<Pair<Coord, Character>> failures = new HashSet<>();
                for (Coord unknown : potential.grid.findCells(UNKNOWN)) {
                    Set<Character> possibleConnections = potential.possibleValues(unknown);
                    for (Character possibleConnection : possibleConnections) {
                        Pair<Coord, Character> attempt = new Pair<>(unknown, possibleConnection);
//                        if (failures.contains(attempt)) continue;
                        CircuitBoard copy = new CircuitBoard(potential);
                        copy.grid.setCell(unknown, possibleConnection);
                        copy.solve();
                        if (!visited.contains(copy) ) {
                            //visited.add(copy);
                            if (!copy.hasSmallLoop()) {
                                if (copy.isComplete()) return copy;
                                nextBoards.add(copy);
                                System.out.print('+');
                            } else {
//                                failures.add(attempt);
                                System.out.print('X');
                            }
                        }
                    }
                }
                System.out.println();
                //System.out.println(nextBoard);
            }
            throw new RuntimeException("No solution");
        }

        private int unknownCount() {
            return grid.findCells(UNKNOWN).size();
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

        private boolean hasSmallLoop() {
            Set<Coord> knownCells = getKnownCells();
            int singleLoopSize = grid.size() - grid.findCells(BLOCKED).size();
            while (!knownCells.isEmpty()) {
                Coord known = knownCells.stream().findFirst().orElseThrow();
                Pair<Set<Coord>, Boolean> coordsIsLoop = connectedCoordsIsLoop(known);
                knownCells.removeAll(coordsIsLoop.getValue1());
                if (coordsIsLoop.getValue2()) {
                    int loopSize = coordsIsLoop.getValue1().size();
                    if (loopSize < singleLoopSize) {
                        return true;
                    }
                }
            }
            return false;
        }

        private Set<Coord> getKnownCells() {
            Set<Coord> result = new HashSet<>();
            for (Character connector : ALL_CONNECTORS) {
                result.addAll(grid.findCells(connector));
            }
            return result;
        }

        private Pair<Set<Coord>, Boolean> connectedCoordsIsLoop(Coord start) {
            Set<Coord> result = new HashSet<>();
            Coord prev = null;
            Coord curr = start;
            do {
                result.add(curr);
                Set<Coord> possibleNext = connected(curr);
                possibleNext.remove(prev);
                prev = curr;
                curr = possibleNext.stream().findFirst().orElse(null);
            } while (curr != null && !start.equals(curr));
            return new Pair<>(result, start.equals(curr));
        }


        private boolean isComplete() {
            return grid.findCells(UNKNOWN).isEmpty();
        }

        private boolean isValidSolution() {
            if (!isComplete()) return false;
            Map<Coord, Integer> groups = connectedGroups();
            return new HashSet<>(groups.values()).size() == 1;
        }

        private void trySolve(Coord unknown, Map<Coord, Integer> groups) {
            Set<Character> possible = possibleValues(unknown);


        }

        private void dumpGroups(Map<Coord, Integer> groups) {
            CharGrid groupGrid = new CharGrid(grid.getWidth(), grid.getHeight());
            groups.forEach((coord, group) -> groupGrid.setCell(coord, (char) ('0' + group)));
            System.out.println(groupGrid);
        }

        /**
         * Join two groups by renumbering the items in the higher numbered group with the lower number
         */
        private void joinGroups(Map<Coord, Integer> groups, int group1, int group2) {
            int lower = Math.min(group1, group2);
            int upper = Math.max(group1, group2);
            List<Coord> upperGroup = groups.entrySet().stream().filter(e -> e.getValue() == upper).map(Map.Entry::getKey).toList();
            upperGroup.forEach(c -> groups.put(c, lower));
        }

        private Map<Coord, Integer> connectedGroups() {
            Map<Coord, Integer> result = new TreeMap<>();
            List<Coord> known = new ArrayList<>(grid.allCells().filter(c -> grid.getCell(c) != UNKNOWN && grid.getCell(c) != BLOCKED).toList());
            known.sort(Coord::compareTo);
            int groupId = 0;
            result.put(Coord.ORIGIN, groupId++);
            for (Coord coord : known) {
                if (result.containsKey(coord)) continue;
                Character cell = grid.getCell(coord);
                Integer foundGroup = null;
                switch (cell) {
                    case NORTH_SOUTH:
                        if (result.containsKey(coord.north())) foundGroup = result.get(coord.north());
                        if (result.containsKey(coord.south())) foundGroup = result.get(coord.south());
                        break;
                    case EAST_WEST:
                        if (result.containsKey(coord.east())) foundGroup = result.get(coord.east());
                        if (result.containsKey(coord.west())) foundGroup = result.get(coord.west());
                        break;
                    case EAST_SOUTH:
                        if (result.containsKey(coord.east())) foundGroup = result.get(coord.east());
                        if (result.containsKey(coord.south())) foundGroup = result.get(coord.south());
                        break;
                    case WEST_SOUTH:
                        if (result.containsKey(coord.west())) foundGroup = result.get(coord.west());
                        if (result.containsKey(coord.south())) foundGroup = result.get(coord.south());
                        break;
                    case WEST_NORTH:
                        if (result.containsKey(coord.west())) foundGroup = result.get(coord.west());
                        if (result.containsKey(coord.north())) foundGroup = result.get(coord.north());
                        break;
                    case EAST_NORTH:
                        if (result.containsKey(coord.east())) foundGroup = result.get(coord.east());
                        if (result.containsKey(coord.north())) foundGroup = result.get(coord.north());
                        break;
                }
                followCircuit(coord, result, Optional.ofNullable(foundGroup).orElse(groupId++));
            }
            return result;
        }

        private void followCircuit(Coord coord, Map<Coord, Integer> groups, int group) {
            if (groups.containsKey(coord)) return;
            groups.put(coord, group);
            Character cell = grid.getCell(coord);
            switch (cell) {
                case NORTH_SOUTH:
                    if (isKnownTrace(grid.getCell(coord.north()))) followCircuit(coord.north(), groups, group);
                    if (isKnownTrace(grid.getCell(coord.south()))) followCircuit(coord.south(), groups, group);
                    break;
                case EAST_WEST:
                    if (isKnownTrace(grid.getCell(coord.east()))) followCircuit(coord.east(), groups, group);
                    if (isKnownTrace(grid.getCell(coord.west()))) followCircuit(coord.west(), groups, group);
                    break;
                case EAST_SOUTH:
                    if (isKnownTrace(grid.getCell(coord.east()))) followCircuit(coord.east(), groups, group);
                    if (isKnownTrace(grid.getCell(coord.south()))) followCircuit(coord.south(), groups, group);
                    break;
                case WEST_SOUTH:
                    if (isKnownTrace(grid.getCell(coord.west()))) followCircuit(coord.west(), groups, group);
                    if (isKnownTrace(grid.getCell(coord.south()))) followCircuit(coord.south(), groups, group);
                    break;
                case WEST_NORTH:
                    if (isKnownTrace(grid.getCell(coord.west()))) followCircuit(coord.west(), groups, group);
                    if (isKnownTrace(grid.getCell(coord.north()))) followCircuit(coord.north(), groups, group);
                    break;
                case EAST_NORTH:
                    if (isKnownTrace(grid.getCell(coord.east()))) followCircuit(coord.east(), groups, group);
                    if (isKnownTrace(grid.getCell(coord.north()))) followCircuit(coord.north(), groups, group);
                    break;
            }
        }

        private boolean isKnownTrace(Character cell) {
            return cell != UNKNOWN && cell != BLOCKED && cell != BOUNDARY;
        }
    }
}
