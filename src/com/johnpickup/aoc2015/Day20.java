package com.johnpickup.aoc2015;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day20 {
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

                int target = Integer.parseInt(lines.getFirst());
                System.out.println("Part 1: " + part1(target));
                System.out.println("Part 2: " + part2(target));
            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static int part1(int target) {
        int house = 1;
        while (calcHouse(house) < target) house++;
        return house;
    }

    private static int calcHouse(int house) {
        int result = 0;
        for (int elf = 1; elf <= house; elf++) {
            if (house % elf == 0) result += elf*10;
        }
        //System.out.printf("%d %d%n", house, result);
        return result;
    }

    static int part2(int target) {
        Map<Integer, AtomicInteger> elves = new HashMap<>();
        int house = 1;
        while (calcHouse2(house, elves) < target) house++;
        return house;
    }

    private static int calcHouse2(int house, Map<Integer, AtomicInteger> elves) {
        int result = 0;
        for (int elf = 1; elf <= house; elf++) {
            if (house % elf == 0) {
                elves.putIfAbsent(elf, new AtomicInteger(0));
                if (elves.get(elf).get() < 50) {
                    result += elf * 11;
                    elves.get(elf).incrementAndGet();
                }
            }
        }
        return result;
    }
}
