package com.johnpickup.aoc2015;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day17 {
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

                Bucket.resetIdSource();
                Set<Bucket> buckets = lines.stream().map(Bucket::new).collect(Collectors.toSet());
                int target = isTest ? 25 : 150;

                Set<Set<Bucket>> validCombinations = findValidCombinations(buckets, target);
                System.out.println("Part 1: " + validCombinations.size());

                Integer minimumSize = validCombinations.stream().map(Set::size).min(Integer::compareTo).orElseThrow();
                System.out.println("Part 2: " + validCombinations.stream().filter(s -> s.size() == minimumSize).count());
            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    private static Set<Set<Bucket>> findValidCombinations(Set<Bucket> buckets, int target) {
        int all = Math.powExact(2, buckets.size()) - 1;
        Set<Set<Bucket>> result = new HashSet<>();
        for (int i = 1; i <=all; i++) {
            Set<Bucket> selected = addBuckets(buckets, i);
            if (total(selected) == target) {
                result.add(selected);
            }
        }
        return result;
    }

    private static int total(Set<Bucket> set) {
        return set.stream().map(b -> b.volume).reduce(0, Integer::sum);
    }

    private static Set<Bucket> addBuckets(Set<Bucket> buckets, int bitmask) {
        Set<Bucket> result = new HashSet<>();
        for (Bucket bucket : buckets) {
            if (bucket.isSelected(bitmask)) result.add(bucket);
        }
        return result;
    }

    static class Bucket {
        static int idSource = 0;
        final int id;
        final int bitValue;
        final int volume;
        Bucket(String line) {
            id = idSource++;
            bitValue = Math.powExact(2, id);
            volume = Integer.parseInt(line);
        }

        static void resetIdSource() {
            idSource = 0;
        }

        boolean isSelected(int bitmask) {
            return (bitmask & bitValue) == bitValue;
        }

        @Override
        public String toString() {
            return String.format("%d (%x)", volume, bitValue);
        }
    }
}
