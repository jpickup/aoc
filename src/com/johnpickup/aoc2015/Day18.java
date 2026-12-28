package com.johnpickup.aoc2015;

import com.johnpickup.util.CharGrid;
import com.johnpickup.util.Coord;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day18 {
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

                Lights lights = new Lights(lines);

                long part1 = Lights.part1(lights);
                System.out.println("Part 1: " + part1);
                long part2 = Lights.part2(lights);
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    @RequiredArgsConstructor
    static class Lights {
        final CharGrid grid;
        Lights(List<String> lines) {
            this(new CharGrid(lines));
        }

        public static long part1(Lights initial) {
            Lights current = initial;
            for (int i = 0; i < 100; i++) {
                current = current.step();
            }
            return current.grid.findCells('#').size();
        }

        public static long part2(Lights initial) {
            Lights current = initial;
            for (int i = 0; i < 100; i++) {
                current = current.step();
                current.setCorners();
            }
            return current.grid.findCells('#').size();
        }

        private void setCorners() {
            grid.setCell(new Coord(0,0), '#');
            grid.setCell(new Coord(grid.getWidth()-1,0), '#');
            grid.setCell(new Coord(0,grid.getHeight()-1), '#');
            grid.setCell(new Coord(grid.getWidth()-1,grid.getHeight()-1), '#');
        }

        private Lights step() {
            CharGrid next = new CharGrid(grid.getWidth(), grid.getHeight());
            grid.allCells().forEach(c -> next.setCell(c, calcOn(c) ? '#' : '.'));
            return new Lights(next);
        }

        private boolean calcOn(Coord c) {
            int neighboursOn = (grid.getCell(c.north()) == '#' ? 1 : 0)
                    + (grid.getCell(c.northEast()) == '#' ? 1 : 0)
                    + (grid.getCell(c.east()) == '#' ? 1 : 0)
                    + (grid.getCell(c.southEast()) == '#' ? 1 : 0)
                    + (grid.getCell(c.south()) == '#' ? 1 : 0)
                    + (grid.getCell(c.southWest()) == '#' ? 1 : 0)
                    + (grid.getCell(c.west()) == '#' ? 1 : 0)
                    + (grid.getCell(c.northWest()) == '#' ? 1 : 0);

            if (grid.getCell(c) == '#') {
                return neighboursOn == 2 || neighboursOn == 3;
            } else {
                return neighboursOn == 3;
            }
        }
    }
}
