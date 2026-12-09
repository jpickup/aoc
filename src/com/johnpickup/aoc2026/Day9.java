package com.johnpickup.aoc2026;

import com.johnpickup.util.CharGrid;
import com.johnpickup.util.Coord;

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
        List<String> inputFilenames = getInputFilenames(new Object(){});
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
                long part2 = 0L;
                System.out.println("Part 2: " + part2);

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

        public long part1() {
            //testCost();
//            System.out.println("Before");
//            System.out.println(grid);
            solve();
//            System.out.println("After");
//            System.out.println(grid);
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
                char found = solveCell(unknown);
                if (found != UNKNOWN) {
                    grid.setCell(unknown, found);
                    result++;
                }
            }
            return result;
        }

        private char solveCell(Coord unknown) {
            Character north = grid.getCell(unknown.north());
            Character south = grid.getCell(unknown.south());
            Character east = grid.getCell(unknown.east());
            Character west = grid.getCell(unknown.west());

            int unknownCount = (north== UNKNOWN ?1:0)
                    + (south== UNKNOWN ?1:0)
                    + (east== UNKNOWN ?1:0)
                    + (west== UNKNOWN ?1:0);

            int knownCount = (north!= UNKNOWN ?1:0)
                    + (south!= UNKNOWN ?1:0)
                    + (east!= UNKNOWN ?1:0)
                    + (west!= UNKNOWN ?1:0);

            boolean connectNorth = north == NORTH_SOUTH || north == EAST_SOUTH || north == WEST_SOUTH;
            boolean connectSouth = south == NORTH_SOUTH || south == WEST_NORTH || south == EAST_NORTH;
            boolean connectWest = west == EAST_SOUTH || west == EAST_NORTH || west == EAST_WEST;
            boolean connectEast = east == WEST_SOUTH || east == WEST_NORTH || east == EAST_WEST;

            boolean blockWest = west == BOUNDARY || west == BLOCKED || west == WEST_SOUTH || west == NORTH_SOUTH || west == WEST_NORTH;
            boolean blockEast = east == BOUNDARY || east == BLOCKED || east == EAST_SOUTH || east == NORTH_SOUTH || east == EAST_NORTH;
            boolean blockNorth = north == BOUNDARY || north == BLOCKED || north == EAST_WEST || north == EAST_NORTH || north == WEST_NORTH;
            boolean blockSouth = south == BOUNDARY || south == BLOCKED || south == EAST_WEST || south == WEST_SOUTH || south == EAST_SOUTH;

            int connectCount = (connectNorth?1:0)
                    + (connectSouth?1:0)
                    + (connectEast?1:0)
                    + (connectWest?1:0);

            int blockedCount = (blockNorth?1:0)
                    + (blockSouth?1:0)
                    + (blockEast?1:0)
                    + (blockWest?1:0);

            boolean canSolve = false;
            if (blockedCount == 2 && connectCount == 0) canSolve = true;
            if (connectCount == 2) canSolve = true;
            if (connectCount == 1 && unknownCount == 1) canSolve = true;

            if (!canSolve) return UNKNOWN;

            // | is a vertical trace. It connects to the tiles above and below it.
            if (!connectEast && !connectWest &&
                    ((connectNorth && !blockSouth)
                            || (connectSouth & !blockNorth)
                            || (blockEast && blockWest)))
                return NORTH_SOUTH;

            // - is a horizontal trace. It connects to its left and right.
            if (!connectNorth && !connectSouth &&
                    ((connectEast && !blockWest)
                            || (connectWest & !blockEast)
                            || (blockNorth & blockSouth)))
                return EAST_WEST;

            // F connects to the tile below it and the tile to the right.
            if (!connectNorth && !connectWest) {
                if ((connectEast && !blockSouth) || (connectSouth & !blockEast))
                    return EAST_SOUTH;
                if ((blockNorth && blockWest && !blockSouth && !blockEast))
                    return EAST_SOUTH;
            }

            // 7 connects to the tile below it and the tile to the left.
            if (!connectNorth && !connectEast) {
                if ((connectWest && !blockSouth) || (connectSouth & !blockWest))
                    return WEST_SOUTH;
                if ((blockNorth && !blockWest && !blockSouth && blockEast))
                    return WEST_SOUTH;
            }

            // L connects to the tile above it and the tile to the right.
            if (!connectSouth && !connectWest) {
                if ((connectEast && !blockNorth) || (connectNorth & !blockEast))
                    return EAST_NORTH;
                if ((blockSouth && !blockEast && !blockNorth && blockWest))
                    return EAST_NORTH;
            }

            // J connects to the tile above it and the tile to the left.
            if (!connectSouth && !connectEast) {
                if ((connectWest && !blockNorth) || (connectNorth & !blockWest))
                    return WEST_NORTH;
                if ((blockSouth && !blockWest && !blockNorth && blockEast))
                    return WEST_NORTH;
            }

            return UNKNOWN;
        }

        static Map<Character, Long> costs = new HashMap<>();
        // | takes 2 microseconds to print.
        // - takes 3 microseconds to print.
        // F takes 5 microseconds to print.
        // 7 takes 7 microseconds to print.
        // L takes 11 microseconds to print.
        // J takes 13 microseconds to print.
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
            // TODO: bug in allCells - it returns dupes!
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
            //System.out.printf("%s %s %d%n", coord, grid.getCell(coord), cost);
            return cost;
        }
    }
}
