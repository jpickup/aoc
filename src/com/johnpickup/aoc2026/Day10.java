package com.johnpickup.aoc2026;

import com.johnpickup.util.CharGrid;
import com.johnpickup.util.Coord;
import com.johnpickup.util.Dijkstra;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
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

                long part1 = mazes.stream().map(Maze::part1).reduce(1L, (a,b) -> a*b);
                System.out.println("Part 1: " + part1);

                long part2 = 0L;
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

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

        long solve(Coord robot) {
            Set<Coord> shelters = grid.findCells('S');
            return shelters.stream().map(shelter -> solveOne(robot, shelter)).min(Long::compareTo).orElseThrow();
        }

        long solveOne(Coord robot, Coord shelter) {
            try {
                RobotSolver solver = new RobotSolver(robot, shelter, grid);
                return solver.lowestCost();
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
