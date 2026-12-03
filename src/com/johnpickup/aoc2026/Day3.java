package com.johnpickup.aoc2026;

import com.johnpickup.util.CharGrid;
import com.johnpickup.util.Coord;
import lombok.EqualsAndHashCode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
                        .toList();

                Forest forest = new Forest(lines);
                long part1 = forest.part1();
                System.out.println("Part 1: " + part1);
                long part2 = forest.part2();
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static class Forest {
        static final char TREE = '#';
        final CharGrid grid;

        Forest(List<String> lines) {
            grid = new CharGrid(lines);
        }

        public long part1() {
            long result = 0L;
            Set<Coord> trees = grid.findCells(TREE);
            Set<Integer> xs = trees.stream().map(Coord::getX).collect(Collectors.toSet());
            Set<Integer> ys = trees.stream().map(Coord::getY).collect(Collectors.toSet());

            for (Integer x1 : xs) {
                for (Integer x2 : xs) {
                    if (x1 >= x2) continue;
                    for (Integer y1 : ys) {
                        for (Integer y2 : ys) {
                            if (y1 >= y2) continue;
                            int dx = x2 - x1;
                            int dy = y2 - y1;
                            if (dx != dy) continue;

                            Square square = new Square(new Coord(x1, y1), new Coord(x1, y2), new Coord(x2, y1), new Coord(x2, y2));
                            if (square.matchesTrees(trees)) result++;
                        }
                    }
                }
            }
            return result;
        }

        public long part2() {
            Set<Coord> trees = grid.findCells(TREE);
            Set<Square> squares = new HashSet<>();

            for (Coord t1 : trees) {
                for (Coord t2 : trees) {
                    if (t1.compareTo(t2) < 0) {
                        Square potentailSquare = Square.constructSquare(t1, t2);
                        if (potentailSquare.matchesTrees(trees)) {
                            squares.add(potentailSquare);
                        }
                    }
                }
            }
            return squares.size();
        }
    }

    @EqualsAndHashCode
    static class Square {
        final Set<Coord> coords;

        Square(Coord c1, Coord c2, Coord c3, Coord c4) {
            coords = new HashSet<>(Arrays.asList(c1, c2, c3, c4));
        }

        public static Square constructSquare(Coord c1, Coord c2) {
            Coord d12 = c1.calcDelta(c2);
            Coord c3 = c2.add(d12.rotateAround(Coord.ORIGIN, 1));
            Coord c4 = c3.add(d12.rotateAround(Coord.ORIGIN, 2));
            return new Square(c1, c2, c3, c4);
        }

        public boolean matchesTrees(Set<Coord> trees) {
            return trees.containsAll(coords);
        }
    }
}
