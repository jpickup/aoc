package com.johnpickup.aoc2015;

import com.johnpickup.util.Coord;
import com.johnpickup.util.Direction;
import com.johnpickup.util.SparseGrid;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day3 {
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
                        .collect(Collectors.toList());

                Houses houses = new Houses(lines.getFirst());

                long part1 = houses.part1();
                System.out.println("Part 1: " + part1);
                long part2 = houses.part2();
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static class Houses {
        final List<Direction> directions;
        Houses(String line) {
            directions = new ArrayList<>();
            for (char c : line.toCharArray()) {
                directions.add(Direction.parse(c));
            }
        }

        public long part1() {
            SparseGrid<Boolean> grid = new SparseGrid<>();
            Coord pos = Coord.ORIGIN;
            grid.setCell(pos, true);
            for (Direction direction : directions) {
                pos = pos.move(direction, 1);
                grid.setCell(pos, true);
            }

            return grid.findCells(true).size();
        }

        public long part2() {
            SparseGrid<Boolean> grid = new SparseGrid<>();
            Coord pos1 = Coord.ORIGIN;
            Coord pos2 = Coord.ORIGIN;
            grid.setCell(pos1, true);
            int turn = 0;
            for (Direction direction : directions) {
                if (turn % 2 == 0)
                    pos1 = pos1.move(direction, 1);
                else
                    pos2 = pos2.move(direction, 1);

                grid.setCell(pos1, true);
                grid.setCell(pos2, true);
                turn ++;
            }

            return grid.findCells(true).size();
        }

    }

}
