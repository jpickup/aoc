package com.johnpickup.aoc2026;

import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day4 {
    //red (r), orange (o), yellow (y), green (g), blue (b), and violet (v)
    static List<Character> colours = Arrays.asList('r', 'o', 'y', 'g', 'b', 'v');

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

                List<Barcode> barcodes = lines.stream().map(Barcode::new).toList();

                int part1 = barcodes.stream().map(Barcode::part1).reduce(0, Integer::sum);
                System.out.println("Part 1: " + part1);

                Barcode barcode = new Barcode(lines.stream().reduce("", (a,b) -> a + b));
                long part2 = barcode.part1();
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    @RequiredArgsConstructor
    static class Barcode {
        final String input;

        public int part1() {
            List<String> possibilities = generatePossibilities(input);
            return possibilities.stream().map(this::repeatLength).min(Integer::compareTo).orElseThrow();
        }

        private int repeatLength(String s) {
            for (int i = 1; i < s.length(); i++) {
                if (isRepeat(s, s.substring(0, i))) {
                    return i;
                }
            }
            return s.length();
        }

        private boolean isRepeat(String s, String substring) {
            for (int i = 0; i < s.length(); i++) {
                if (s.charAt(i) != substring.charAt(i % substring.length())) return false;
            }
            return true;
        }

        private List<String> generatePossibilities(String input) {
            List<String> result = new ArrayList<>();
            result.add("");
            for (int i = 0; i < input.length(); i++) {
                char inputChar = input.charAt(i);
                if (inputChar == '?') {
                    result = appendAndSplit(result, colours);
                } else {
                    result = appendCharToAll(result, inputChar);
                }
            }
            return result;
        }

        private List<String> appendAndSplit(List<String> strings, List<Character> colours) {
            List<String> result = new ArrayList<>();
            for (String string : strings) {
                for (Character colour : colours) {
                    result.add(string + colour);
                }
            }
            return result;
        }

        private List<String> appendCharToAll(List<String> strings, char c) {
            return strings.stream().map(s -> s + c).toList();
        }

        private Solution findSolution(String input) {
            if (input.isEmpty()) return Solution.EMPTY;
            return null;
        }
    }

    @RequiredArgsConstructor
    static class Solution {
        public static final Solution EMPTY = new Solution("", "");
        final String target;
        final String sequence;
        boolean isValid() {
            for (int i = 0; i < target.length(); i++) {
                if (!matches(target.charAt(i), sequence.charAt(i % sequence.length()))) return false;
            }
            return true;
        }

        static boolean matches(char target, char sequence) {
            return (target=='?') || (target == sequence);
        }

        int length() {
            return sequence.length();
        }

        Solution join(Solution other) {
            return new Solution("","");
        }
    }
}
