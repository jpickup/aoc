package com.johnpickup.aoc2015;

import com.johnpickup.util.Sets;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day17DFS {
    static boolean isTest;
    public static void main(String[] args) {
        List<String> inputFilenames = getInputFilenames("2015","Day17");
        for (String inputFilename : inputFilenames) {
            
            long start = System.currentTimeMillis();
            System.out.println(inputFilename);
            isTest = inputFilename.contains("test");
            try (Stream<String> stream = Files.lines(Paths.get(inputFilename))) {
                List<String> lines = stream
                        .filter(s -> !s.isEmpty())
                        .toList();

                Set<Bucket> buckets = lines.stream().map(Bucket::new).collect(Collectors.toSet());

                int target = isTest ? 25 : 150;
                Set<Set<Bucket>> combinations = validCombinations(buckets, target, Collections.emptySet(), new HashSet<>());
                System.out.println("Part 1: " + combinations);
                System.out.println("Part 1: " + combinations.size());
                long part2 = 0L;
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static int foundCount=0;
    private static Set<Set<Bucket>> validCombinations(Set<Bucket> buckets, int target, Set<Bucket> visited, Set<Set<Bucket>> solutions) {
        if (solutions.contains(visited)) return solutions;
        int total = total(visited);
        if (total == target) {
            solutions.add(visited);
            foundCount++;
            System.out.print(".");
            if (foundCount%100==0)System.out.println(solutions.size());
            return solutions;
        }
        if (total > target) return Collections.emptySet();

        Set<Bucket> unvisited = Sets.disjoint(buckets, visited);
        for (Bucket bucket : unvisited.stream().sorted((a,b) -> Integer.compare(b.volume, a.volume)).toList()) {
            Set<Bucket> newSet = Sets.addElement(visited, bucket);
            validCombinations(buckets, target, newSet, solutions);
        }
        return solutions;
    }

    private static int total(Set<Bucket> set) {
        return set.stream().map(b -> b.volume).reduce(0, Integer::sum);
    }

    static class Bucket {
        final int volume;
        Bucket(String line) {
            volume = Integer.parseInt(line);
        }

        @Override
        public String toString() {
            return String.format("%d", volume);
        }
    }
}
