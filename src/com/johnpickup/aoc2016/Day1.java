package com.johnpickup.aoc2016;

import com.johnpickup.util.Coord;
import com.johnpickup.util.Direction;
import com.johnpickup.util.Pair;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;
import static com.johnpickup.util.Logging.log;

public class Day1 {
    static boolean isTest;

    public static void main(String[] args) {
        List<String> inputFilenames = getInputFilenames(new Object() {
        });
        for (String inputFilename : inputFilenames) {
            long start = System.currentTimeMillis();
            log("%s%n", inputFilename);
            isTest = inputFilename.contains("test");
            try (Stream<String> stream = Files.lines(Paths.get(inputFilename))) {
                List<String> lines = stream
                        .filter(s -> !s.isEmpty())
                        .toList();

                BlockWalker blockWalker = new BlockWalker(lines.getFirst());

                log("Part 1: %d%n", blockWalker.part1());
                log("Part 2: %d%n", blockWalker.part2());

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            log("Time: " + (end - start) + "ms");
        }
    }

    static class BlockWalker {
        final List<Movement> movements;
        List<Coord> locations = new ArrayList<>();
        Coord firstVisitedTwice = null;

        BlockWalker(String s) {
            movements = Arrays.stream(s.split(",")).map(String::trim).map(Movement::new).toList();
        }

        public long part1() {
            locations.add(Coord.ORIGIN);
            Direction direction = Direction.NORTH;
            Coord location = Coord.ORIGIN;
            for (Movement movement : movements) {

                direction =
                        switch (movement.turnDirection) {
                            case LEFT -> direction.left();
                            case RIGHT -> direction.right();
                        };

                for (int i = 0; i < movement.distance; i++) {
                    location = location.move(direction,1);
                    if (firstVisitedTwice ==null && locations.contains(location)) {
                        firstVisitedTwice = location;
                    }
                    locations.add(location);
                }
            }
            return location.distanceFrom(Coord.ORIGIN);
        }
        public long part2() {
            return Optional.ofNullable(firstVisitedTwice).map(c -> c.distanceFrom(Coord.ORIGIN)).orElse(0);
        }
    }

    static class Movement {
        final TurnDirection turnDirection;
        final int distance;

        Movement(String s) {
            switch (s.charAt(0)) {
                case 'L':
                    turnDirection = TurnDirection.LEFT;
                    break;
                case 'R':
                    turnDirection = TurnDirection.RIGHT;
                    break;
                default:
                    throw new RuntimeException("Unknown direction " + s.charAt(0));
            }
            distance = Integer.parseInt(s.substring(1));
        }

        public Pair<Direction, Coord> apply(Pair<Direction, Coord> location) {
            Direction direction =
                    switch (turnDirection) {
                        case LEFT -> location.getValue1().left();
                        case RIGHT -> location.getValue1().right();
                    };
            return new Pair<>(direction, location.getValue2().move(direction, distance));
        }
    }

    enum TurnDirection {
        LEFT,
        RIGHT;
    }
}
