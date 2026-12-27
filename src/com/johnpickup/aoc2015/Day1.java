package com.johnpickup.aoc2015;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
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
                        .collect(Collectors.toList());

                long part1 = countBrackets(lines.getFirst());
                System.out.println("Part 1: " + part1);
                long part2 = findFloor(lines.getFirst(), -1);
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    private static long findFloor(String line, int target) {
        long floor = 0;
        long step = 0;
        for (char c : line.toCharArray()) {
            step++;
            switch (c) {
                case '(':  floor++; break;
                case ')':  floor--; break;
            }
            if (floor == target) break;
        }
        return step;
    }

    private static long countBrackets(String line) {
        long result = 0;
        for (char c : line.toCharArray()) {
            switch (c) {
                case '(':  result++; break;
                case ')':  result--; break;
            }
        }
        return result;
    }

}
