package com.johnpickup.aoc2026;

import com.johnpickup.util.Coord;
import com.johnpickup.util.SparseGrid;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day7 {
    static boolean isTest;

    public static void main(String[] args) {
        List<String> inputFilenames = getInputFilenames(new Object() {
        });
        for (String inputFilename : inputFilenames) {
            long start = System.currentTimeMillis();
            System.out.println(inputFilename);
            isTest = inputFilename.contains("test");
            try (Stream<String> stream = Files.lines(Paths.get(inputFilename))) {
                List<String> lines = stream
                        .filter(s -> !s.isEmpty())
                        .toList();

                List<Location> locations = lines.stream().map(Location::parse).toList();

                Coord part1 = Location.byName("SHOVEL").calculate();
                System.out.println("Part 1: " + part1);

                SparseGrid<Character> display = new SparseGrid<>();
                locations.forEach(l ->
                    Optional.ofNullable(l.calculate())
                            .ifPresent(l1 -> display.setCell(l1, '#')));
                File mapFile = new File("map" + (isTest ? "-tst" : "") + ".txt");
                FileWriter fw = new FileWriter(mapFile);
                fw.append(display.toString());
                fw.close();

                locations.forEach(l ->
                        Optional.ofNullable(l.calculate())
                                .ifPresent(l1 -> System.out.printf("%s %d %d%n", l.name, l1.getX(), l1.getY())));

                String part2 = "";
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    @ToString
    @RequiredArgsConstructor
    static abstract class Location {
        static Map<String, Location> locations = new HashMap<>();
        final String name;

        static Location parse(String line) {
            Location result = null;
            // E is at 10379,13888
            // G is +0,-0 from H
            // SHOVEL is between F and C
            if (line.contains("is at")) result = KnownLocation.parse(line);
            if (line.contains("from")) result = RelativeLocation.parse(line);
            if (line.contains("is between")) result = BetweenLocation.parse(line);
            if (result == null) throw new RuntimeException("Unknown location " + line);
            locations.put(result.name, result);
            return result;
        }

        static Location byName(String name) {
            return locations.get(name);
        }

        public abstract Coord calculate();
    }

    @ToString
    static class KnownLocation extends Location {
        final Coord location;

        public KnownLocation(String name, Coord location) {
            super(name);
            this.location = location;
        }

        static Location parse(String line) {
            // E is at 10379,13888
            String[] parts = line.split(" is at ");
            return new KnownLocation(parts[0], new Coord(parts[1]));
        }

        @Override
        public Coord calculate() {
            return location;
        }
    }

    @ToString
    static class RelativeLocation extends Location {
        final Coord delta;
        final String reference;

        public RelativeLocation(String name, Coord delta, String reference) {
            super(name);
            this.delta = delta;
            this.reference = reference;
        }

        static Location parse(String line) {
            // G is +0,-0 from H
            String[] parts = line.split(" is ");
            String[] parts1 = parts[1].split(" from ");

            return new RelativeLocation(parts[0], new Coord(parts1[0]), parts1[1]);
        }

        @Override
        public Coord calculate() {
            Location location = byName(reference);
            return Optional.ofNullable(location).map(Location::calculate).orElse(null);
        }
    }

    @ToString
    static class BetweenLocation extends Location {
        final String reference1;
        final String reference2;

        public BetweenLocation(String name, String reference1, String reference2) {
            super(name);
            this.reference1 = reference1;
            this.reference2 = reference2;
        }

        static Location parse(String line) {
            // SHOVEL is between F and C
            String[] parts = line.split(" is between ");
            String[] parts1 = parts[1].split(" and ");

            return new BetweenLocation(parts[0], parts1[0], parts1[1]);
        }
        @Override
        public Coord calculate() {
            Coord ref1 = Optional.ofNullable(byName(reference1)).map(Location::calculate).orElse(null);
            Coord ref2 = Optional.ofNullable(byName(reference2)).map(Location::calculate).orElse(null);
            if (ref1==null || ref2==null) return null;
            return new Coord((ref1.getX() + ref2.getX()) / 2, (ref1.getY() + ref2.getY()) / 2);
        }
    }
}