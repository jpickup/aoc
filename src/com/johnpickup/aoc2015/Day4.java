package com.johnpickup.aoc2015;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day4 {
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

                String key = lines.getFirst();

                long part1 = MD5.part1(key);
                System.out.println("Part 1: " + part1);
                long part2 = MD5.part2(key);
                System.out.println("Part 2: " + part2);

            } catch (Exception e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }


    static class MD5 {
        static String compute(String input) throws NoSuchAlgorithmException {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(input.getBytes());
            byte[] digest = md.digest();
            StringBuilder result = new StringBuilder();
            for (byte b : digest) {
                result.append(String.format("%02x", b));
            }
            return result.toString();
        }

        public static long part1(String key) throws NoSuchAlgorithmException {
            long result = 1;
            while (!startsWithFiveZeros(compute(key+result))) result++;
            return result;
        }

        private static boolean startsWithFiveZeros(String s) {
            return s.startsWith("00000");
        }

        public static long part2(String key) throws NoSuchAlgorithmException {
            long result = 1;
            while (!startsWithSixZeros(compute(key+result))) result++;
            return result;
        }

        private static boolean startsWithSixZeros(String s) {
            return s.startsWith("000000");
        }
    }
}
