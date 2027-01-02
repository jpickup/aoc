package com.johnpickup.aoc2016;

import lombok.RequiredArgsConstructor;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;
import static com.johnpickup.util.Logging.log;

public class Day5 {
    static boolean isTest;
    public static void main(String[] args) {
        List<String> inputFilenames = getInputFilenames(new Object(){});
        for (String inputFilename : inputFilenames) {
            long start = System.currentTimeMillis();
            log("%s%n", inputFilename);
            isTest = inputFilename.contains("test");
            try (Stream<String> stream = Files.lines(Paths.get(inputFilename))) {
                List<String> lines = stream
                        .filter(s -> !s.isEmpty())
                        .toList();

                Password password = new Password(lines.getFirst());
                log("Part 1: %s%n", password.part1());
                log("Part 2: %s%n", password.part2());
            } catch (Exception e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            log("Time: " + (end - start) + "ms");
        }
    }

    @RequiredArgsConstructor
    static class Password {
        final String seed;

        public String part1() throws NoSuchAlgorithmException {
            StringBuilder result = new StringBuilder();
            int i = 0;
            while (result.length() < 8) {
                String hash = MD5.compute(seed + i++);
                if (hash.startsWith("00000")) {
                    result.append(hash.charAt(5));
                    log("%s -> %s%n", hash, hash.charAt(5));
                }
            }
            return result.toString();
        }

        public String part2() throws NoSuchAlgorithmException {
            char[] result = new char[8];
            int i = 0;
            while (hasNulls(result)) {
                String hash = MD5.compute(seed + i++);
                if (hash.startsWith("00000")) {
                    log("%s -> [%s] %c%n", hash, hash.charAt(5), hash.charAt(6));
                    int idx = hash.charAt(5) - '0';
                    if (idx >=0 && idx <=7 && result[idx]==0) result[idx] = hash.charAt(6);
                }
            }
            return String.copyValueOf(result);
        }

        private boolean hasNulls(char[] result) {
            return result[0] == 0
                    || result[1] == 0
                    || result[2] == 0
                    || result[3] == 0
                    || result[4] == 0
                    || result[5] == 0
                    || result[6] == 0
                    || result[7] == 0
                    ;
        }
    }

    static class MD5 {
        static MessageDigest md = null;
        static String compute(String input) throws NoSuchAlgorithmException {
            if (md == null) {
                md = MessageDigest.getInstance("MD5");
            }
            md.update(input.getBytes());
            byte[] digest = md.digest();
            StringBuilder result = new StringBuilder();
            for (byte b : digest) {
                result.append(String.format("%02x", b));
            }
            return result.toString();
        }
    }
}
