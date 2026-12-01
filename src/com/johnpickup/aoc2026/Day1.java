package com.johnpickup.aoc2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day1 {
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

                Containers containers = new Containers(lines);
                System.out.println("Part 1: " + containers.part1());
                System.out.println("Part 2: " + containers.part2());

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static class Containers {
        final List<Integer> ids;
        final Map<Integer, Long> freq;
        Containers(List<String> lines) {
            ids = lines.stream().map(Integer::parseInt).toList();
            freq = ids.stream().collect(Collectors.groupingBy(Function.identity(), HashMap::new, Collectors.counting()));
        }

        public long part1() {
            return solve((a,b) -> -a.compareTo(b));
        }

        public long part2() {
            return solve(Long::compareTo);
        }

        public long solve(Comparator<Long> comparator) {
            ArrayList<Long> values = new ArrayList<>(freq.values());
            values.sort(comparator);
            Set<Long> top3 = values.stream().limit(3).collect(Collectors.toSet());
            return freq.entrySet().stream()
                    .filter(e -> top3.contains(e.getValue()))
                    .map(Map.Entry::getKey)
                    .map(v -> (long)v)
                    .reduce(1L, (a,b) -> a*b);
        }
    }
}
