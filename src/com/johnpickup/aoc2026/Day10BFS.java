package com.johnpickup.aoc2026;

import com.johnpickup.util.*;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day10BFS {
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
                System.out.println("Part 1: " + mazes.stream().map(Maze::part1).reduce(1L, (a, b) -> a*b));
                System.out.println("Part 2: " + mazes.stream().map(Maze::part2).reduce(1L, (a, b) -> a*b));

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
            return robots.stream().map(this::solve).reduce(0L, Long::sum);
        }

        long part2() {
            Set<Coord> robots = grid.findCells('@');
            Set<Coord> shelters = grid.findCells('S');
            Set<Coord> spaces = grid.findCells('.');
            Set<Coord> allSpaces = new HashSet<>(spaces);
            allSpaces.addAll(robots);
            allSpaces.addAll(shelters);

            long steps = 0L;
            Set<Set<Coord>> visitedStates = new HashSet<>();
            Set<Set<Coord>> currentStates = new HashSet<>();
            currentStates.add(robots);
            visitedStates.addAll(currentStates);
            boolean found = false;
            while (!found) {
                steps++;
                Set<Set<Coord>> nextStates = new HashSet<>();
                for (Direction direction : Direction.values()) {
                    for (Set<Coord> currentState : currentStates) {
                        Set<Pair<Coord, Coord>> nextMoves = move(currentState, direction);
                        Set<Coord> nextState = nextMoves.stream().map(Pair::getValue2).collect(Collectors.toSet());
                        if (visitedStates.contains(nextState)) continue;
                        //if (!makesProgress(nextMoves)) continue;
                        nextStates.add(nextState);
                    }
                }
                if (nextStates.isEmpty()) throw new RuntimeException("No progress could be made");
                found = nextStates.contains(shelters);
                visitedStates.addAll(nextStates);
                currentStates = nextStates;
            }
            System.out.printf("%d%n", steps);
            return steps;
        }

        private boolean makesProgress(Set<Pair<Coord, Coord>> nextMoves) {
            boolean result = false;
            for (Pair<Coord, Coord> nextMove : nextMoves) {
                Coord from = nextMove.getValue1();
                Coord to = nextMove.getValue2();

                boolean isMove = !from.equals(to);
                List<Coord> routeWithThisMove = findRoutes(from).stream().findFirst().orElse(Collections.emptyList());
                List<Coord> routeWithNextMove = findRoutes(to).stream().findFirst().orElse(Collections.emptyList());

                int change = routeWithNextMove.indexOf(to) - routeWithThisMove.indexOf(from);

                result |= isMove && !routeWithNextMove.isEmpty() && change>=0;
            }
            return result;
        }

        private Set<List<Coord>> findRoutes(Coord from) {
            for (Set<List<Coord>> routesForRobot : routesByRobot.values()) {
                if (routesForRobot.stream().anyMatch(r -> r.contains(from))) {
                    return routesForRobot;
                }
            }
            return Collections.emptySet();      // no routes go this way
        }

        Set<Pair<Coord, Coord>> move(Set<Coord> state, Direction direction) {
            return state.stream().map(c -> moveIfValid(c, direction)).collect(Collectors.toSet());
        }

        private Pair<Coord, Coord> moveIfValid(Coord from, Direction direction) {
            Coord moved = from.move(direction, 1);
            return grid.getCell(moved) == '#' ? new Pair<>(from, from) : new Pair<>(from, moved);
        }

        long solve(Coord robot) {
            Set<Coord> shelters = grid.findCells('S');
            return shelters.stream().map(shelter -> solveOne(robot, shelter)).min(Long::compareTo).orElseThrow();
        }

        Map<Coord, Set<List<Coord>>> routesByRobot = new HashMap<>();

        long solveOne(Coord robot, Coord shelter) {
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
    static class RobotSolver extends Dijkstra<Coord> {
        final Coord start;
        final Coord target;
        final CharGrid grid;

        @Override
        protected Set<Coord> allStates() {
            Set<Coord> cells = grid.findCells('.');
            cells.add(start);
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
