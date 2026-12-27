package com.johnpickup.aoc2015;

import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day12 {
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

                JsonDoc jsonDoc = new JsonDoc(lines.getFirst());

                long part1 = jsonDoc.part1();
                System.out.println("Part 1: " + part1);
                long part2 = jsonDoc.part2();
                System.out.println("Part 2: " + part2);
                // 48729 too low

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    @RequiredArgsConstructor
    static class JsonDoc {
        final String input;

        public long part1() {
            return totalNumbers(input);
        }

        public long totalNumbers(String s) {
            long result = 0L;
            String number = "";
            String terminated = s + '!';
            for (int i = 0; i < terminated.length(); i++) {
                char c = terminated.charAt(i);
                if (isNumeric(c)) {
                    number = number + c;
                } else {
                    if (!number.isEmpty()) {
                        result += Integer.parseInt(number);
                        number = "";
                    }
                }
            }
            return result;
        }

        private boolean isNumeric(char c) {
            return c == '-' || (c >= '0' && c <= '9');
        }

        public long part2() {
            String modified = input;
            while (modified.contains("\"red\"")) {
                modified = remove(modified, "\"red\"");
            }
            System.out.println(modified);
            return totalNumbers(modified);
        }

        private String remove(String s, String token) {
            int start = s.indexOf(token);
            if (start < 0) return s;

            int end = start + token.length() - 1;

            int startObj = findMatchingPrior(s, start, '{', '}');
            int startArray = findMatchingPrior(s, start, '[', ']');

            if (startObj > startArray) {
                int endObj = findMatchingNext(s, end, '{', '}');
                if (endObj == -1) throw new RuntimeException("Mismatched!");
                start = startObj;
                end = endObj;
            }
            System.out.println("Removed " + s.substring(start, end+1));

            return s.substring(0, start) + s.substring(end+1);
        }

        private int findMatchingPrior(String s, int from, char open, char close) {
            int count = 1;
            for (int i = from; i >= 0; i--) {
                char c = s.charAt(i);
                if (c == close) count ++;
                if (c == open) count --;
                if (count == 0) return i;
            }
            return -1;
        }

        private int findMatchingNext(String s, int from, char open, char close) {
            int count = 1;
            for (int i = from; i < s.length(); i++) {
                char c = s.charAt(i);
                if (c == open) count ++;
                if (c == close) count --;
                if (count == 0) return i;
            }
            return -1;
        }

    }
}
