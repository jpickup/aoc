package com.johnpickup.aoc2026;

import com.johnpickup.util.Coord;
import lombok.ToString;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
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

//                SparseGrid<Character> display = new SparseGrid<>();
//                locations.forEach(l ->
//                    Optional.ofNullable(l.calculate())
//                            .ifPresent(l1 -> display.setCell(l1, '#')));
//                File mapFile = new File("map" + (isTest ? "-tst" : "") + ".txt");
//                FileWriter fw = new FileWriter(mapFile);
//                fw.append(display.toString());
//                fw.close();

//                locations.forEach(l ->
//                        Optional.ofNullable(l.calculate())
//                                .ifPresent(l1 -> System.out.printf("%s %d %d%n", l.name, l1.getX(), l1.getY())));

                Location.inferMoreLocations();

                String part2 = Optional.ofNullable(Location.byName("WQG"))
                        .map(Location::calculate)
                        .map(Coord::toString)
                        .orElse("unknown");
                System.out.println("Part 2: " + part2);
                System.out.println(Location.graphviz());
                // JHH is between X and WQG
//                Coord jhh = Location.byName("JHH").calculate();
//                Coord wqg = Location.byName("WQG").calculate();
//                System.out.println(wqg.calcDelta(jhh));


            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    @ToString
    static abstract class Location {
        static Map<String, Location> locations = new HashMap<>();
        final String name;
        Coord calculatedLocation;

        Location(String name) {
            this.name = name;
            locations.put(name, this);
        }

        static String graphviz() {
            StringBuilder sb = new StringBuilder();
            sb.append("digraph day7 { \n");
            sb.append("  rankdir=LR;\n");
            locations.values().forEach(l -> sb.append(l.graphvizNode()));
            sb.append("}");
            return sb.toString();
        }

        abstract String graphvizNode();

        static Location parse(String line) {
            Location result = null;
            // E is at 10379,13888
            // G is +0,-0 from H
            // SHOVEL is between F and C
            if (line.contains("is at")) result = KnownLocation.parse(line);
            if (line.contains("from")) result = RelativeLocation.parse(line);
            if (line.contains("is between")) result = BetweenLocation.parse(line);
            if (result == null) throw new RuntimeException("Unknown location " + line);
            return result;
        }

        abstract Set<String> references();

        static Location byName(String name) {
            return locations.get(name);
        }

        public static void inferMoreLocations() {
            Set<String> onlyReferenced = new HashSet<>();
            for (Location location : locations.values()) {
                Set<String> references = new HashSet<>(location.references());
                references.removeAll(locations.keySet());
                references.forEach(r -> onlyReferenced.add(r));
            }

            onlyReferenced.forEach(InferredLocation::new);

            List<String> found = new ArrayList<>();
            do {
                found.clear();

                List<String> unknowns = locations.entrySet().stream()
                        .filter(e -> e.getValue().calculate() == null)
                        .map(Map.Entry::getKey)
                        .toList();

                for (String unknown : unknowns) {
                    List<Location> refs = locations.entrySet().stream()
                            .filter(e -> e.getValue().references().contains(unknown))
                            .map(Map.Entry::getValue)
                            .toList();

                    boolean cannotSolve = refs.stream().anyMatch(r -> unknowns.contains(r.name));
                    if (cannotSolve) continue;

                    for (Location ref : refs) {
                       ref.infer(Location.byName(unknown));
                    }
                }
                found.addAll(
                    unknowns.stream().map(Location::byName)
                        .filter(l -> l.calculate() != null)
                        .map(l -> l.name)
                        .toList());
                System.out.println("Found " + found);
            }
            while (!found.isEmpty());

        }
        abstract void infer(Location ref);

        public abstract Coord calculate();
    }

    @ToString
    static class KnownLocation extends Location {
        final Coord location;

        public KnownLocation(String name, Coord location) {
            super(name);
            this.location = location;
        }

        @Override
        String graphvizNode() {
            return String.format("  node [shape=circle] %s; %n", name);
        }

        static Location parse(String line) {
            // E is at 10379,13888
            String[] parts = line.split(" is at ");
            return new KnownLocation(parts[0], new Coord(parts[1]));
        }

        @Override
        Set<String> references() {
            return Collections.emptySet();
        }

        @Override
        void infer(Location ref) {
            throw new RuntimeException("Cannot infer a known location");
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

        @Override
        String graphvizNode() {
            return String.format("  node [shape=circle] %s; %n", name) +
                    String.format("    \"%s\" -> \"%s\"%n", name, reference);
        }


        static Location parse(String line) {
            // G is +0,-0 from H
            String[] parts = line.split(" is ");
            String[] parts1 = parts[1].split(" from ");

            return new RelativeLocation(parts[0], new Coord(parts1[0]), parts1[1]);
        }

        @Override
        Set<String> references() {
            return Collections.singleton(reference);
        }

        @Override
        void infer(Location ref) {
            if (!ref.name.equals(reference)) throw new RuntimeException("Inferring for something we don't reference!");
            Coord ourLocation = calculate();
            if (ourLocation==null) return;
            Location referenceLocation = byName(reference);
            Coord inferred = ourLocation.add(delta.inverse());
            Optional.ofNullable(inferred).ifPresent(i -> referenceLocation.calculatedLocation = i);
        }

        @Override
        public Coord calculate() {
            if (calculatedLocation != null) return calculatedLocation;
            Location location = byName(reference);
            return Optional.ofNullable(location).map(Location::calculate)
                    .map(c -> c.add(delta))
                    .orElse(null);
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
        Set<String> references() {
            return Set.of(reference1, reference2);
        }

        @Override
        void infer(Location ref) {
            Coord ref1 = Optional.ofNullable(byName(reference1)).map(Location::calculate).orElse(null);
            Coord ref2 = Optional.ofNullable(byName(reference2)).map(Location::calculate).orElse(null);

            Coord us = calculate();

            // one of ref1 or ref2 should be null and us should not be - we can infer it
            System.out.printf("Inferring %s from %s %s %s", ref, us, ref1, ref2);
        }

        @Override
        public Coord calculate() {
            if (calculatedLocation != null) return calculatedLocation;
            Coord ref1 = Optional.ofNullable(byName(reference1)).map(Location::calculate).orElse(null);
            Coord ref2 = Optional.ofNullable(byName(reference2)).map(Location::calculate).orElse(null);
            if (ref1==null || ref2==null) return null;
            return new Coord((ref1.getX() + ref2.getX()) / 2, (ref1.getY() + ref2.getY()) / 2);
        }

        @Override
        String graphvizNode() {
            return String.format("  node [shape=circle] %s; %n", name) +
                    String.format("    \"%s\" -> \"%s\"%n", name, reference1) +
                    String.format("    \"%s\" -> \"%s\"%n", name, reference2);
        }
    }

    static class InferredLocation extends Location {

        public InferredLocation(String name) {
            super(name);
        }

        @Override
        Set<String> references() {
            return Set.of();
        }

        @Override
        void infer(Location ref) {

        }

        @Override
        public Coord calculate() {
            return calculatedLocation;
        }


        @Override
        String graphvizNode() {
            return String.format("  node [shape=circle] %s; %n", name);
        }
    }
}