package com.johnpickup.aoc2026;

import com.johnpickup.util.*;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day10 {
    static boolean isTest;
    public static void main(String[] args) {
        List<String> inputFilenames = getInputFilenames(new Object(){});
        for (String inputFilename : inputFilenames) {
            long start = System.currentTimeMillis();
            System.out.println(inputFilename);
            isTest = inputFilename.contains("test");
            try (Stream<String> stream = Files.lines(Paths.get(inputFilename))) {
                List<String> lines = stream
                        .toList();

                List<Maze> mazes = Maze.parse(lines);
                System.out.println("Part 1: " + mazes.stream().map(Maze::part1).reduce(1L, (a,b) -> a*b));
                System.out.println("Part 2: " + mazes.stream().map(Maze::part2).reduce(1L, (a,b) -> a*b));

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    @EqualsAndHashCode
    static class Maze {
        final CharGrid grid;
        Maze(List<String> lines) {
            grid = new CharGrid(lines);
        }

        static List<Maze> parse(List<String> lines) {
            List<Maze> result = new ArrayList<>();
            List<String> block = new ArrayList<>();
            for (String line : lines) {
                if (line.isEmpty()) {
                    result.add(new Maze(block));
                    block.clear();
                } else {
                    block.add(line);
                }
            }
            return result;
        }

        long part1() {
            Set<Coord> robots = grid.findCells('@');
            return robots.stream().map(this::solveRobot).reduce(0L, Long::sum);
        }

        long part2() {
            MazeSolver solver = new MazeSolver(grid, routesByRobot);
            solver.init();
            List<List<Coord>> solve = solver.solve();
            return solve.size()-1;
        }

        long solveRobot(Coord robot) {
            Set<Coord> shelters = grid.findCells('S');
            return shelters.stream().map(shelter -> solveOneRobot(robot, shelter)).min(Long::compareTo).orElseThrow();
        }

        Map<Coord, Set<List<Coord>>> routesByRobot = new HashMap<>();

        long solveOneRobot(Coord robot, Coord shelter) {
            try {
                RobotSolver solver = new RobotSolver(robot, shelter, grid);
                long cost = solver.lowestCost();
                routesByRobot.put(robot, solver.findRoutes());
                return cost;
            } catch (RuntimeException e) {
                return Long.MAX_VALUE;
            }
        }
    }

    @RequiredArgsConstructor
    static class MazeSolver extends AStar<List<Coord>> {
        final CharGrid grid;
        final Map<Coord, Set<List<Coord>>> routesByRobot;
        List<Coord> robots;
        List<Coord> shelters;

        public void init() {
            robots = new ArrayList<>(routesByRobot.keySet());
            shelters = new ArrayList<>();
            for (Coord robot : robots) {
                Set<List<Coord>> routes = routesByRobot.get(robot);
                if (routes.size() != 1) throw new RuntimeException("Should only have a single route");
                List<Coord> route = routes.stream().findFirst().orElseThrow();
                shelters.add(route.getLast());
            }
        }

        @Override
        protected List<Coord> initialState() {
            return robots;
        }

        @Override
        protected List<Coord> targetState() {
            return shelters;
        }

        @Override
        protected Collection<List<Coord>> adjacentStates(List<Coord> mazeState) {
            Collection<List<Coord>> result = new HashSet<>();
            for (Direction direction : Direction.values()) {
                List<Pair<Coord, Coord>> moved = move(mazeState, direction);
                List<Coord> newState = moved.stream().map(Pair::getValue2).toList();
                if (newState.equals(mazeState)) continue;
                result.add(newState);
            }
            return result;
        }

        @Override
        protected long delta_g(List<Coord> fromState, List<Coord> toState) {
            // All robots move simultaneously - cost is 1 per move, not sum of distances
            return 1;
        }

        @Override
        protected long h(List<Coord> mazeState) {
            // Heuristic: maximum distance any robot needs to travel
            // (since all move simultaneously, we need the longest path)
            long result = 0;
            for (int r=0; r < mazeState.size(); r++) {
                try {
                    long d = calcDistanceBetween(mazeState.get(r), shelters.get(r));
                    if (d > result) result = d;
                } catch (RuntimeException e) {
                    CharGrid problem = new CharGrid(grid);
                    problem.setCell(mazeState.get(r), 'X');
                    problem.setCell(shelters.get(r), 'Y');
                    System.out.println(problem);
                    System.out.println(mazeState.get(r));
                    System.out.println(shelters.get(r));
                    System.exit(-1);
                }
            }
            return result;
        }

        Map<Pair<Coord, Coord>, Long> distances = new HashMap<>();
        private long calcDistanceBetween(Coord c1, Coord c2) {
            if (c1.equals(c2)) return 0L;
            Pair<Coord, Coord> key = new Pair<>(c1, c2);
            if (!distances.containsKey(key)) {
                RobotSolver solver = new RobotSolver(c1, c2, grid);
                distances.put(key, solver.lowestCost());
            }
            return distances.get(key);
        }

        List<Pair<Coord, Coord>> move(List<Coord> state, Direction direction) {
            return state.stream().map(c -> moveIfValid(c, direction)).toList();
        }

        private Pair<Coord, Coord> moveIfValid(Coord from, Direction direction) {
            Coord moved = from.move(direction, 1);
            return grid.getCell(moved) == '#' ? new Pair<>(from, from) : new Pair<>(from, moved);
        }
    }

    @RequiredArgsConstructor
    static class RobotSolver extends Dijkstra<Coord> {
        final Coord start;
        final Coord target;
        final CharGrid grid;

        @Override
        protected Set<Coord> allStates() {
            Set<Coord> cells = grid.findCells('.');
            cells.addAll(grid.findCells('@'));
            cells.add(target);
            return cells;
        }

        @Override
        protected Coord initialState() {
            return start;
        }

        @Override
        protected Coord targetState() {
            return target;
        }

        @Override
        protected long calculateCost(Coord fromState, Coord toState) {
            return 1;
        }

        @Override
        protected boolean statesAreConnected(Coord toState, Coord fromState) {
            return fromState.isAdjacentTo4(toState);
        }

        @Override
        protected boolean findAllRoutes() {
            return false;
        }
    }

}
