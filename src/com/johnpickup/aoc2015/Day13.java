package com.johnpickup.aoc2015;

import com.johnpickup.util.Sets;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day13 {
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

                List<Relationship> relationships = lines.stream().map(Relationship::parse).toList();
                Seating seating = new Seating(relationships);

                long part1 = seating.part1();
                System.out.println("Part 1: " + part1);
                long part2 = seating.part2();
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static class Seating {
        final List<Relationship> relationships;
        final Set<String> names;

        public Seating(List<Relationship> relationships) {
            this.relationships = relationships;
            names = relationships.stream().map(r -> r.from).collect(Collectors.toSet());
        }

        public long part1() {
            return findMaximumHappiness(relationships.getFirst().from, Collections.emptyList(), 0L);
        }

        public long part2() {
            names.add("I");
            return findMaximumHappiness(relationships.getFirst().from, Collections.emptyList(), 0L);
        }

        private long findMaximumHappiness(String from, List<String> visited, long total) {
            List<String> newVisited = new ArrayList<>(visited);
            newVisited.add(from);
            Set<String> newVisitedSet = new HashSet<>(newVisited);
            if (newVisitedSet.containsAll(names)) {
                long newTotal = total + findDelta(from, visited.getFirst()) + findDelta(visited.getFirst(), from);
                return newTotal;
            }
            Set<String> unvisited = Sets.disjoint(names, newVisitedSet);

            long best = Long.MIN_VALUE;

            for (String toVisit : unvisited) {
                long delta = findDelta(from, toVisit) + findDelta(toVisit, from);
                long maximumHappiness = findMaximumHappiness(toVisit, newVisited, total + delta);
                if (maximumHappiness > best) best = maximumHappiness;
            }
            return best;
        }

        private long findDelta(String from, String to) {
            return relationships.stream()
                    .filter(r -> r.from.equals(from))
                    .filter(r -> r.to.equals(to))
                    .map(r -> r.delta)
                    .findFirst()
                    .orElse(0);
        }
    }

    @RequiredArgsConstructor
    @ToString
    static class Relationship {
        final String from;
        final String to;
        final int delta;

        static Relationship parse(String s) {
            String[] parts = s.split(" ");
            int multiplier = (parts[2].equals("lose")) ? -1 : +1;
            return new Relationship(parts[0], parts[10].replace('.',' ').trim(), Integer.parseInt(parts[3]) * multiplier);
        }
    }
}
