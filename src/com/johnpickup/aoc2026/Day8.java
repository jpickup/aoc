package com.johnpickup.aoc2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day8 {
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

                Password password = new Password(lines);

                System.out.println("Part 1: " + password.part1());
                System.out.println("Part 2: " + password.part2());

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static class Password {
        final String seed;
        final int start;
        final int length;
        Password(List<String> lines) {
            seed = lines.get(0).replace("Seed: ", "");
            start = Integer.parseInt(lines.get(1).replace("Password start: ", ""));
            length = Integer.parseInt(lines.get(2).replace("Password length: ", ""));
        }

        public String part1() {
            String result = seed;
            int targetLength = start + length;
            int step = 1;
            while (result.length() < targetLength) {
                result = copyStep(result, step);
                step++;
            }
            return result.substring(start-1, targetLength-1);
        }

        private String copyStep(String s, int step) {
            String result = s;
            String segment = s.substring(step-1, step*2-1);
            for (int i = 1; i <= segment.length(); i++) {
                result += s.charAt(step*2-i-1);
            }
            return result;
        }

        public String part2() {
            //return solve(0L);
            return solve(100_000_000_000_000L);
        }

        public String solve(long offset) {
            long targetLength = offset + start + length;
            long l = seed.length();
            long step = 1L;
            TreeMap<Long, Long> steps = new TreeMap<>();
            while (l < targetLength) {
                long targetStart = l;
                long sourceStart = step*2-2;
                steps.put(targetStart, sourceStart);
                l += step;
                step++;
            }
            long stepCount = step-1;
            System.out.println("Number of steps: " + stepCount);
            //System.out.println("steps: " + steps);
            // 14142136 number of steps

            // for each target character work backwards calculating the index at each step until back into the original string
            String result = "";
            for (int i=0; i < length; i++) {
                int seedIdx = findIndex(start + offset + i - 1, steps);
                result += seed.charAt(seedIdx);
                //System.out.printf("%d -> %d = %s%n", offset + i, seedIdx, seed.charAt(seedIdx));
            }
            return result;
        }

        private int findIndex(long idx, TreeMap<Long, Long> steps) {
            if (idx < seed.length()) return (int)idx;

            Map.Entry<Long, Long> stepEntry = steps.floorEntry(idx);
            return findIndex( stepEntry.getValue() - (idx - stepEntry.getKey()), steps);
        }
    }
}
