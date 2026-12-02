package com.johnpickup.aoc2026;

import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day2 {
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

                Robot robot = new Robot(lines.getFirst());

                long part1 = robot.part1();
                System.out.println("Part 1: " + part1);
                long part2 = robot.part2();
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    @RequiredArgsConstructor
    static class Robot {
        static final String waypoints = "roygbv";
        final String input;

        public long part1() {
            return distance(input);
        }

        long distance(String input) {
            long result=0L;
            char curr='r';
            for (char instruction : input.toCharArray()) {
                String next = waypoints.substring(waypoints.indexOf(curr) + 1) + waypoints;
                int step = next.indexOf(instruction)+1;
                result += step;
                curr = instruction;
            }
            return result;
        }

        public long part2() {
            char[] charArray = input.toCharArray();
            List<Character> chars = new ArrayList<>();
            for (char c : charArray) {
                chars.add(c);
            }
            StringBuilder optimal = new StringBuilder();

            Character curr='r';
            String best="rvbgyo";
            while (!chars.isEmpty()) {
                if (chars.contains(curr)) {
                    optimal.append(curr);
                    chars.remove(curr);
                } else {
                    best = best.substring(1);
                    curr = best.charAt(0);
                }
            }
//            System.out.println(optimal);
            return distance(optimal.toString());
        }
    }
}
