package com.johnpickup.aoc2015;

import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day16 {
    static boolean isTest;

    public static void main(String[] args) {
        List<String> inputFilenames = getInputFilenames(new Object() {});
        for (String inputFilename : inputFilenames) {

            long start = System.currentTimeMillis();
            System.out.println(inputFilename);
            isTest = inputFilename.contains("test");
            try (Stream<String> stream = Files.lines(Paths.get(inputFilename))) {
                List<String> lines = stream
                        .filter(s -> !s.isEmpty())
                        .toList();

                if (isTest) continue;
                List<AuntSue> sues = lines.stream().map(AuntSue::parse).toList();

                Map<String, Integer> required = new HashMap<>();
                required.put("children", 3);
                required.put("cats", 7);
                required.put("samoyeds", 2);
                required.put("pomeranians", 3);
                required.put("akitas", 0);
                required.put("vizslas", 0);
                required.put("goldfish", 5);
                required.put("trees", 3);
                required.put("cars", 2);
                required.put("perfumes", 1);

                AuntSue auntSue = sues.stream().filter(s -> s.matches(required)).findFirst().orElseThrow();
                AuntSue auntSue2 = sues.stream().filter(s -> s.matches2(required)).findFirst().orElseThrow();

                System.out.println("Part 1: " + auntSue.id);
                System.out.println("Part 2: " + auntSue2.id);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    @RequiredArgsConstructor
    @ToString
    static class AuntSue {
        final int id;
        final Map<String, Integer> characteristic;

        static AuntSue parse(String line) {
            // Sue 1: goldfish: 9, cars: 0, samoyeds: 9
            String[] parts = line.replaceAll(":", "")
                    .replaceAll(",", "")
                    .split(" ");
            int id = Integer.parseInt(parts[1]);
            Map<String, Integer> characteristic = new HashMap<>();
            for (int i = 2; i < parts.length; i += 2) {
                characteristic.put(parts[i], Integer.parseInt(parts[i + 1]));
            }
            return new AuntSue(id, characteristic);
        }

        public boolean matches(Map<String, Integer> required) {
            boolean result = true;
            for (Map.Entry<String, Integer> entry : characteristic.entrySet()) {
                result &= required.get(entry.getKey()).equals(entry.getValue());
            }
            return result;
        }

        public boolean matches2(Map<String, Integer> required) {
            Set<String> greater = Set.of("cats", "trees");
            Set<String> lessThan = Set.of("pomeranians", "goldfish");

            boolean result = true;
            for (Map.Entry<String, Integer> entry : characteristic.entrySet()) {
                if (greater.contains(entry.getKey())) {
                    result &= required.get(entry.getKey()).compareTo(entry.getValue()) < 0;
                } else if (lessThan.contains(entry.getKey())) {
                    result &= required.get(entry.getKey()).compareTo(entry.getValue()) > 0;
                } else {
                    result &= required.get(entry.getKey()).equals(entry.getValue());
                }
            }
            return result;
        }
    }
}
