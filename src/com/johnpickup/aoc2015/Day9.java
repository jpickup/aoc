package com.johnpickup.aoc2015;

import com.johnpickup.util.Pair;
import com.johnpickup.util.Sets;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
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

                Distances distances = new Distances(lines);

                long part1 = distances.part1();
                System.out.println("Part 1: " + part1);
                long part2 = distances.part2();
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static class Distances {
        final Map<Pair<String, String>, Integer> distances;
        final Set<String> locations;
        Distances(List<String> lines) {
            distances = new HashMap<>();
            for (String line : lines) {
                String[] parts = line.split(" ");
                String start = parts[0];
                String end = parts[2];
                int distance = Integer.parseInt(parts[4]);
                distances.put(new Pair<>(start, end), distance);
                distances.put(new Pair<>(end, start), distance);
            }

            locations = new HashSet<>();
            locations.addAll(distances.keySet().stream().map(Pair::getValue1).collect(Collectors.toSet()));
            locations.addAll(distances.keySet().stream().map(Pair::getValue2).collect(Collectors.toSet()));
        }

        public long part1() {
            long shortest = Long.MAX_VALUE;
            for (String location1 : locations) {
                for (String location2 : locations) {
                    if (location1.compareTo(location2) >= 0) continue;
                    long circuit = findShortestCircuit(location1, location2, Collections.emptySet(), 0L);
                    if (circuit < shortest) shortest = circuit;
                }
            }
            return shortest;
        }

        public long part2() {
            long longest = 0;
            for (String location1 : locations) {
                for (String location2 : locations) {
                    if (location1.compareTo(location2) >= 0) continue;
                    long circuit = findLongestCircuit(location1, location2, Collections.emptySet(), 0L);
                    if (circuit > longest) longest = circuit;
                }
            }
            return longest;
        }

        private long findShortestCircuit(String from, String to, Set<String> visited, long cost) {
            Set<String> nextVisited = Sets.addElement(visited, from);
            if (from.equals(to) && nextVisited.equals(locations)) return cost;

            Map<String, Integer> nextCostEntries = distances.entrySet().stream()
                    .filter(e -> e.getKey().getValue1().equals(from))
                    .filter(e -> !nextVisited.contains(e.getKey().getValue2()))
                    .collect(Collectors.toMap(e -> e.getKey().getValue2(), Map.Entry::getValue));

            long minimumCost = Long.MAX_VALUE;
            for (Map.Entry<String, Integer> nextCostEntry : nextCostEntries.entrySet()) {
                long nextCost = findShortestCircuit(nextCostEntry.getKey(), to, nextVisited,cost + nextCostEntry.getValue());
                if (nextCost < minimumCost) minimumCost = nextCost;
            }
            return minimumCost;
        }

        private long findLongestCircuit(String from, String to, Set<String> visited, long cost) {
            Set<String> nextVisited = Sets.addElement(visited, from);
            if (from.equals(to) && nextVisited.equals(locations)) return cost;

            Map<String, Integer> nextCostEntries = distances.entrySet().stream()
                    .filter(e -> e.getKey().getValue1().equals(from))
                    .filter(e -> !nextVisited.contains(e.getKey().getValue2()))
                    .collect(Collectors.toMap(e -> e.getKey().getValue2(), Map.Entry::getValue));

            long maximumCost = 0;
            for (Map.Entry<String, Integer> nextCostEntry : nextCostEntries.entrySet()) {
                long nextCost = findLongestCircuit(nextCostEntry.getKey(), to, nextVisited,cost + nextCostEntry.getValue());
                if (nextCost > maximumCost) maximumCost = nextCost;
            }
            return maximumCost;
        }
    }
}
