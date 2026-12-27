package com.johnpickup.aoc2015;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day2 {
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
                        .collect(Collectors.toList());

                List<Present> presents = lines.stream().map(Present::new).toList();

                long part1 = presents.stream().map(Present::area).reduce(0L, Long::sum);
                System.out.println("Part 1: " + part1);
                long part2 = presents.stream().map(Present::bow).reduce(0L, Long::sum);
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static class Present {
        final int l;
        final int w;
        final int h;
        Present(String line) {
            List<Integer> dimensions = Arrays.stream(line.split("x")).map(Integer::parseInt).sorted().toList();
            l = dimensions.get(0);
            w = dimensions.get(1);
            h = dimensions.get(2);
        }

        long area() {
            return 3L * l * w + 2L * w * h + 2L * h * l;
        }

        long bow() {
            return 2L * l + 2L * w + 1L * l * w * h;
        }
    }

}
