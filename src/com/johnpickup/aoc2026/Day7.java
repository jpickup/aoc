package com.johnpickup.aoc2026;

import com.johnpickup.util.Coord;
import com.johnpickup.util.Sets;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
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

                Location.init();
                List<Location> locations = lines.stream().map(Location::parse).toList();

                Coord part1 = Location.byName("SHOVEL").calculate();
                System.out.println("Part 1: " + part1);

                if (isTest) continue;
                Coord part2 = Location.solve("X");
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    @ToString
    static abstract class Location {
        static Map<String, Location> locationsByName = new HashMap<>();
        static Set<String> nodes = new HashSet<>();
        static Map<String, Integer> nodeIndex = new HashMap<>();
        static List<Location> definitions = new ArrayList<>();
        final String name;
        Coord calculatedLocation;

        static void init() {
            locationsByName.clear();
            nodes.clear();
            nodeIndex.clear();
            definitions.clear();
        }

        Location(String name) {
            this.name = name;
            locationsByName.put(name, this);
            nodes.add(name);
            definitions.add(this);
        }

        public static Coord solve(String name) {
            List<Equation> equations = definitions.stream().map(Location::asEquation).toList();

            for (Equation equation : equations) {
                if (equation.coefficients.isEmpty()) continue;      // all zeros
                Map.Entry<String, Double> firstNonZero = equation.coefficients.entrySet().stream().findFirst().orElseThrow();
                String pivot = firstNonZero.getKey();
                equation.scaleBy(1d / firstNonZero.getValue());
                for (Equation otherEquation : equations) {
                    if (!equation.equals(otherEquation) && otherEquation.coefficients.containsKey(pivot)) {
                        otherEquation.add(equation.multipliedBy(-otherEquation.coefficients.get(pivot)));
                    }
                }
            }

            Map<String, Coord> solutions = new HashMap<>();
            for (Equation equation : equations) {
                if (equation.coefficients.isEmpty()) {
                    if (Math.abs(equation.x) > EPSILON || Math.abs(equation.y) > EPSILON)
                        throw new RuntimeException("Inconsistent " + equation);
                } else {
                    if (equation.coefficients.size() == 1) {
                        Map.Entry<String, Double> onlyCoefficient = equation.coefficients.entrySet().stream().findFirst().orElseThrow();
                        int solutionX = (int)(equation.x / onlyCoefficient.getValue());
                        int solutionY = (int)(equation.y / onlyCoefficient.getValue());
                        solutions.put(onlyCoefficient.getKey(), new Coord(solutionX, solutionY));
                    }
                }
            }

            return solutions.get(name);
        }

        protected abstract Equation asEquation();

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

        static Location byName(String name) {
            return locationsByName.get(name);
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

        @Override
        protected Equation asEquation() {
            return new Equation(Map.of(name, 1d), location.getX(), location.getY());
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
            nodes.add(reference);
        }

        @Override
        protected Equation asEquation() {
            return new Equation(Map.of(name, 1d, reference, -1d), delta.getX(), delta.getY());
        }

        static Location parse(String line) {
            // G is +0,-0 from H
            String[] parts = line.split(" is ");
            String[] parts1 = parts[1].split(" from ");

            return new RelativeLocation(parts[0], new Coord(parts1[0]), parts1[1]);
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
            nodes.add(reference1);
            nodes.add(reference2);
        }

        static Location parse(String line) {
            // SHOVEL is between F and C
            String[] parts = line.split(" is between ");
            String[] parts1 = parts[1].split(" and ");

            return new BetweenLocation(parts[0], parts1[0], parts1[1]);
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
        protected Equation asEquation() {
            return new Equation(Map.of(name, 2d, reference1, -1d, reference2, -1d), 0d, 0d);
        }
    }

    static final double EPSILON = 1E-10;

    @ToString
    @EqualsAndHashCode
    static class Equation {
        Map<String, Double> coefficients;
        double x;
        double y;

        public Equation(Map<String, Double> coefficients, double x, double y) {
            this.coefficients = coefficients.entrySet().stream()
                    .filter(e -> Math.abs(e.getValue()) > EPSILON)
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            this.x = x;
            this.y = y;
        }

        Equation multipliedBy(double d) {
            return new Equation(
                    coefficients.entrySet().stream()
                            .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue() * d)),
                    x * d,
                    y * d);
        }

        void scaleBy(double d) {
            coefficients = coefficients.entrySet().stream()
                    .filter(e -> Math.abs(e.getValue() * d) > EPSILON)
                    .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue() * d));
            x *= d;
            y *= d;
        }

        void add(Equation other) {
            Set<String> allCoefficients = Sets.union(coefficients.keySet(), other.coefficients.keySet());
            Map<String, Double> combinedCoefficients = allCoefficients.stream()
                    .collect(Collectors.toMap(
                            c -> c,
                            c -> coefficients.getOrDefault(c, 0d) + other.coefficients.getOrDefault(c, 0d)));
            coefficients = combinedCoefficients.entrySet().stream()
                    .filter(e -> Math.abs(e.getValue()) > EPSILON)
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
            x += other.x;
            y += other.y;
        }
    }
}