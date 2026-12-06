package com.johnpickup.aoc2026;

import lombok.ToString;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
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

                Runway runway = new Runway(lines);

                System.out.println("Part 1: " +  runway.part1());
                long part2 = 0L;
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    @ToString
    static class Runway {
        final Map<Integer, Set<Integer>> connections;
        Runway(List<String> lines) {
            Map<Integer, Set<Integer>> connections = new HashMap<>();
            for (String line : lines) {
                String[] parts = line.split("-");
                int from = Integer.parseInt(parts[0]);
                Set<Integer> to = new HashSet<>(Arrays.stream(parts[1].split(",")).map(Integer::parseInt).collect(Collectors.toSet()));
                connections.put(from, to);
            }
            final Map<Integer, Set<Integer>> completeConnections = new HashMap<>(connections);
            for (Map.Entry<Integer, Set<Integer>> connection : connections.entrySet()) {
                Integer from = connection.getKey();
                for (Integer to : connection.getValue()) {
                    completeConnections.putIfAbsent(to, new HashSet<>());
                    completeConnections.get(to).add(from);
                }
            }
            this.connections = completeConnections;
        }

        public String part1() {
            Set<Integer> corners = connections.entrySet().stream().filter(e -> e.getValue().size() == 2).map(Map.Entry::getKey).collect(Collectors.toSet());
            Set<Integer> sides = connections.entrySet().stream().filter(e -> e.getValue().size() == 3).map(Map.Entry::getKey).collect(Collectors.toSet());
            Set<Integer> interior = connections.entrySet().stream().filter(e -> e.getValue().size() == 4).map(Map.Entry::getKey).collect(Collectors.toSet());

            return graphviz(connections);
        }


        static String graphviz(Map<Integer, Set<Integer>> nodeMap) {
            StringBuilder sb = new StringBuilder();
            sb.append("strict graph \"day6\" { \n");
            for (Map.Entry<Integer, Set<Integer>> entry : nodeMap.entrySet()) {
                sb.append(String.format("  node [shape=circle] %d; %n", entry.getKey()));
                entry.getValue().forEach(n ->
                        sb.append(String.format("  \"%d\" -- \"%d\"; %n", entry.getKey(), n)));
            }
            sb.append("}");
            return sb.toString();
        }
    }

}
