package com.johnpickup.aoc2026;

import com.johnpickup.util.CharGrid;
import com.johnpickup.util.Coord;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
        final CharGrid grid;
        CircuitBoard(List<String> lines) {
            grid = new CharGrid(lines);
        }

        public long part1() {
            solve();
            return calcCost();
        }

        void solve() {
            int solved;
            do {
                solved = solveStep();
            } while (solved > 0);
        }

        private int solveStep() {
            int result = 0;
            Set<Coord> unknowns = grid.findCells('.');
            for (Coord unknown : unknowns) {
                char found = solveCell(unknown);
                if (found != '.') {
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

            // | is a vertical trace. It connects to the tiles above and below it.
            // - is a horizontal trace. It connects to its left and right.
            // The last four types of tiles are all corner-shaped traces:

            // F connects to the tile below it and the tile to the right.
            if ((north == ' ' || north == '#')
                    && (west == ' ' || west == '#')
                    && (south == '|' || south == 'J'  || south == 'L')
                    && (east == '7' || east == 'J' || east == '-'))
                return 'F';

            // 7 connects to the tile below it and the tile to the left.
            if ((north == ' ' || north == '#')
                    && (east == ' ' || east == '#')
                    && (south == '|' || south == 'J'  || south == 'L')
                    && (west == 'F' || west == 'L' || west == '-'))
                return '7';

            // L connects to the tile above it and the tile to the right.
            if ((south == ' ' || south == '#')
                    && (east == ' ' || east == '#')
                    && (north == '|' || north == 'F'  || north == '7')
                    && (west == 'F' || west == 'L' || west == '-'))
                return 'L';

            // J connects to the tile above it and the tile to the left.
            if ((south == ' ' || south == '#')
                    && (west == ' ' || west == '#')
                    && (north == '|' || north == 'F'  || north == '7')
                    && (east == 'F' || east == 'L' || east == '-'))
                return 'J';


            return '.';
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
            costs.put('|', 2L);
            costs.put('-', 3L);
            costs.put('F', 5L);
            costs.put('7', 7L);
            costs.put('L', 11L);
            costs.put('J', 13L);
        }

        private long calcCost() {
            // these are only the base print times; to find the actual print time of a tile,
            // you need to multiply the base print time by the tile's position factor.
            return grid.allCells()
                    .map(this::cellCost)
                    .reduce(0L, Long::sum);
        }

        private long cellCost(Coord coord) {
            // position factor. The position factor starts at 1; it goes up by 1 for each tile between this tile
            // and the top edge of the board, and it goes up by 1000 for each tile between this tile and the left edge of the board.
            return costs.get(grid.getCell(coord)) * ((coord.getY()+1L) * (coord.getX()+1L) * 1000L);
        }
    }
}
