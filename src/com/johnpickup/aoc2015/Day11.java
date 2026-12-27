package com.johnpickup.aoc2015;

import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day11 {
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

                Password password = new Password(lines.getFirst());

                String part1 = password.next();
                System.out.println("Part 1: " + part1);
                System.out.println("Part 2: " + new Password(part1).next());

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    @RequiredArgsConstructor
    static class Password {
        final String current;

        String next() {
            String result = current;
            do {
                result = increment(result);
                //System.out.println(result);
            } while (isInvalid(result));
            return result;
        }

        String increment(String s) {
            StringBuilder result = new StringBuilder();
            boolean carry = true;
            for (int idx=s.length()-1; idx >=0; idx --) {
                char c = s.charAt(idx);
                if (carry) c++;
                carry = false;
                if (c == 'z'+2) {
                    c = 'b';
                    carry = true;
                }
                if (c == 'z'+1) {
                    c = 'a';
                    carry = true;
                }
                result.insert(0, c);
            }
            if (carry) {
                result.insert(0, 'a');
            }
            return result.toString();
        }

        boolean isInvalid(String s) {
            if (hasInvalidCharacter(s)) return true;
            if (!containsStraight(s)) return true;
            if (!hasAtLeastTwoDoubles(s)) return true;
            return false;
        }

        private boolean hasInvalidCharacter(String s) {
            if (s.indexOf('i') >= 0) return true;
            if (s.indexOf('o') >= 0) return true;
            if (s.indexOf('l') >= 0) return true;
            return false;
        }

        private boolean containsStraight(String s) {
            for (int i = 2; i < s.length(); i++) {
                char c1 = s.charAt(i - 2);
                char c2 = s.charAt(i - 1);
                char c3 = s.charAt(i);
                if (c1+1 == c2 && c2+1 == c3) return true;
            }
            return false;
        }

        private boolean hasAtLeastTwoDoubles(String s) {
            int doubles = 0;
            for (int i = 1; i < s.length(); i++) {
                char c1 = s.charAt(i - 1);
                char c2 = s.charAt(i);
                if (c1 == c2) {
                    doubles++;
                    i++;
                    if (doubles >= 2) return true;
                }
            }
            return false;
        }
    }
}
