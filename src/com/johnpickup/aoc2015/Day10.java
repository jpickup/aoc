package com.johnpickup.aoc2015;

import com.johnpickup.util.Pair;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day10 {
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

                LookAndSay lookAndSay = new LookAndSay(lines.getFirst(), Integer.parseInt(lines.getLast()));

                long part1 = lookAndSay.part1();
                System.out.println("Part 1: " + part1);
                long part2 = 0L;
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    @RequiredArgsConstructor
    static class LookAndSay {
        final String initial;
        final int rounds;

        long part1() {
            String current = initial;
            for (int round = 1; round <= rounds; round++) {
                current = iterate(current);
                //System.out.println(current);
            }
            return current.length();
        }

        String iterate(String s) {
            List<Pair<Integer, Character>> decomposed = decompose(s);
            return recompose(decomposed);
        }

        List<Pair<Integer, Character>> decompose(String s) {
            List<Pair<Integer, Character>> result = new ArrayList<>();
            Character prev = null;
            int count = 0;
            for (int idx = 0 ; idx < s.length(); idx++) {
                char curr = s.charAt(idx);
                if (prev == null || curr == prev) count++;
                else {
                    result.add(new Pair<>(count, prev));
                    count = 1;
                };
                prev = curr;
            }
            result.add(new Pair<>(count, prev));
            return result;
        }

        String recompose(List<Pair<Integer, Character>> parts) {
            StringBuilder result = new StringBuilder();
            for (Pair<Integer, Character> part : parts) {
                result.append(String.format("%d%s", part.getValue1(), part.getValue2()));
            }

            return result.toString();
        }

    }

}
