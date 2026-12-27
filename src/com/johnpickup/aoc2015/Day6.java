package com.johnpickup.aoc2015;

import com.johnpickup.util.Coord;
import com.johnpickup.util.Rect;
import com.johnpickup.util.SparseGrid;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day6 {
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

                List<Instruction> instructions = lines.stream().map(Instruction::parse).toList();
                BooleanLights booleanLights = new BooleanLights();
                instructions.forEach(i -> i.apply(booleanLights));
                long part1 = booleanLights.countOn();
                System.out.println("Part 1: " + part1);

                IntegerLights integerLights = new IntegerLights();
                instructions.forEach(i -> i.apply(integerLights));
                long part2 = integerLights.brightness();
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    interface Lights {
        void switchOn(Coord coord);
        void switchOff(Coord coord);
        void toggle(Coord coord);
    }

    static class BooleanLights implements Lights {
        final SparseGrid<Boolean> grid = new SparseGrid<>();

        public void switchOn(Coord coord) {
            grid.setCell(coord, true);
        }

        public void switchOff(Coord coord) {
            grid.setCell(coord, false);
        }

        public void toggle(Coord coord) {
            Boolean state = Optional.ofNullable(grid.getCell(coord)).orElse(false);
            grid.setCell(coord, !state);
        }

        public long countOn() {
            return grid.findCells(true).size();
        }
    }

    static class IntegerLights implements Lights {
        final SparseGrid<Integer> grid = new SparseGrid<>();

        public void switchOn(Coord coord) {
            Integer state = Optional.ofNullable(grid.getCell(coord)).orElse(0);
            grid.setCell(coord, state+1);
        }

        public void switchOff(Coord coord) {
            Integer state = Optional.ofNullable(grid.getCell(coord)).orElse(0);
            grid.setCell(coord, state > 0 ? state - 1 : 0);
        }

        public void toggle(Coord coord) {
            Integer state = Optional.ofNullable(grid.getCell(coord)).orElse(0);
            grid.setCell(coord, state + 2);
        }

        public long brightness() {
            return grid.allCells().map(grid::getCell).map(b -> (long)b).reduce(0L, Long::sum);
        }
    }

    @RequiredArgsConstructor
    static abstract class Instruction {
        final Rect<Integer> range;
        static Instruction parse(String line) {
            if (line.startsWith("turn on")) return new TurnOn(line);
            if (line.startsWith("turn off")) return new TurnOff(line);
            if (line.startsWith("toggle")) return new Toggle(line);
            throw new RuntimeException("Invalid line " + line);
        }
        abstract void apply(Lights lights);
    }

    static class TurnOn extends Instruction {
        TurnOn(String line) {
            String[] parts = line.split(" ");
            Coord topLeft = new Coord(parts[2]);
            Coord bottomRight = new Coord(parts[4]);
            super(new Rect<>(topLeft.getX(), topLeft.getY(), bottomRight.getX(), bottomRight.getY()));
        }

        @Override
        void apply(Lights lights) {
            for (int x = range.left(); x <= range.right(); x++) {
                for (int y = range.top(); y <= range.bottom(); y++) {
                    lights.switchOn(new Coord(x, y));
                }
            }
        }
    }

    static class TurnOff extends Instruction {
        TurnOff(String line) {
            String[] parts = line.split(" ");
            Coord topLeft = new Coord(parts[2]);
            Coord bottomRight = new Coord(parts[4]);
            super(new Rect<>(topLeft.getX(), topLeft.getY(), bottomRight.getX(), bottomRight.getY()));
        }

        @Override
        void apply(Lights lights) {
            for (int x = range.left(); x <= range.right(); x++) {
                for (int y = range.top(); y <= range.bottom(); y++) {
                    lights.switchOff(new Coord(x, y));
                }
            }
        }
    }

    static class Toggle extends Instruction {
        Toggle(String line) {
            String[] parts = line.split(" ");
            Coord topLeft = new Coord(parts[1]);
            Coord bottomRight = new Coord(parts[3]);
            super(new Rect<>(topLeft.getX(), topLeft.getY(), bottomRight.getX(), bottomRight.getY()));
        }

        @Override
        void apply(Lights lights) {
            for (int x = range.left(); x <= range.right(); x++) {
                for (int y = range.top(); y <= range.bottom(); y++) {
                    lights.toggle(new Coord(x, y));
                }
            }
        }
    }
}
