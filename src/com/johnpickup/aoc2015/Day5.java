package com.johnpickup.aoc2015;

import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day5 {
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

                long part1 = lines.stream().map(NaughtyOrNice::new).filter(NaughtyOrNice::isNice1).count();
                System.out.println("Part 1: " + part1);
                long part2 = lines.stream().map(NaughtyOrNice::new).filter(NaughtyOrNice::isNice2).count();
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    @RequiredArgsConstructor
    static class NaughtyOrNice {
        final String word;
        boolean isNice1() {
            return containsThreeVowels(word)
                    && hasLetterTwiceInARow(word)
                    && doesNotContainStrings(word);
        }

        boolean isNice2() {
            return hasRepeatedNonOverlappingPair(word)
                    && hasRepeatedLetterWithSingleGap(word);
        }

        private boolean hasRepeatedNonOverlappingPair(String word) {
            for (int i = 0; i < word.length()-3; i++) {
                for (int j = i+2; j < word.length()-1; j++) {
                    String s1 = word.substring(i, i + 2);
                    String s2 = word.substring(j, j + 2);
                    if (s1.equals(s2)) return true;
                }
            }
            return false;
        }

        private boolean hasRepeatedLetterWithSingleGap(String word) {
            for (int i = 0; i < word.length()-2; i++) {
                if (word.charAt(i) == word.charAt(i+2)) return true;
            }
            return false;
        }

        private boolean containsThreeVowels(String word) {
            int vowels = 0;
            for (char c : word.toCharArray()) {
                if (c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u') vowels++;
            }
            return vowels >= 3;
        }

        private boolean hasLetterTwiceInARow(String word) {
            for (int i = 0; i < word.length()-1; i++) {
                if (word.charAt(i) == word.charAt(i+1)) return true;
            }
            return false;
        }

        private boolean doesNotContainStrings(String word) {
            return !word.contains("ab")
                    && !word.contains("cd")
                    && !word.contains("pq")
                    && !word.contains("xy");
        }
    }
}
