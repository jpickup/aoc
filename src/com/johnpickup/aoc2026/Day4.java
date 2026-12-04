package com.johnpickup.aoc2026;

import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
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

                //System.out.println("Part 1 (brute force): " + barcodes.stream().map(Barcode::solveBruteForce).reduce(0, Integer::sum));
                System.out.println("Part 1: " + barcodes.stream().map(Barcode::solve).reduce(0, Integer::sum));

                Barcode barcode = new Barcode(lines.stream().reduce("", (a,b) -> a + b));
                System.out.println("Part 2: " + barcode.solve());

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

        public int solve() {
            for (int period = 1; period <= input.length(); period++) {
                boolean valid = true;
                for (int i = 0; i < period; i++) {
                    Set<Character> chars = new HashSet<>();
                    for (int j = i; j < input.length(); j += period) {
                        if (input.charAt(j) != '?') {
                            chars.add(input.charAt(j));
                        }
                    }
                    if (chars.size() > 1) {
                        valid = false;
                        break;
                    }
                }
                if (valid) return period;
            }
            throw new RuntimeException("No solution found");
        }

        public int solveBruteForce() {
            List<String> possibilities = generatePossibilities(input);
            return possibilities.stream().map(Barcode::repeatLength).min(Integer::compareTo).orElseThrow();
        }

        static int repeatLength(String s) {
            for (int i = 1; i < s.length(); i++) {
                if (isRepeat(s, s.substring(0, i))) {
                    return i;
                }
            }
            return s.length();
        }

        static boolean isRepeat(String s, String substring) {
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
    }
}
