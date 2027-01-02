package com.johnpickup.aoc2016;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;
import static com.johnpickup.util.Logging.log;

public class Day3 {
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

                List<Shape> shapes1 = lines.stream().map(Shape::new).toList();
                List<Shape> shapes2 = parseLinesAsColumns(lines);

                long part1 = shapes1.stream().filter(Shape::isValid).count();
                log("Part 1: %d%n", part1);
                long part2 = shapes2.stream().filter(Shape::isValid).count();
                log("Part 2: %d%n", part2);
            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            log("Time: " + (end - start) + "ms");
        }
    }

    private static List<Shape> parseLinesAsColumns(List<String> lines) {
        List<Integer> col1 = new ArrayList<>();
        List<Integer> col2 = new ArrayList<>();
        List<Integer> col3 = new ArrayList<>();
        for (String line : lines) {
            List<Integer> lineNumbers = Arrays.stream(line.split(" ")).map(String::trim).filter(v -> !v.isEmpty()).map(Integer::parseInt).toList();
            col1.add(lineNumbers.get(0));
            col2.add(lineNumbers.get(1));
            col3.add(lineNumbers.get(2));
        }
        List<Integer> combined = new ArrayList<>(col1);
        combined.addAll(col2);
        combined.addAll(col3);

        List<Shape> result = new ArrayList<>();
        int idx = 0;
        while (idx < combined.size()) {
            result.add(new Shape(combined.subList(idx, idx+3)));
            idx += 3;
        }
        return result;
    }

    static class Shape {
        final int x;
        final int y;
        final int z;

        Shape(List<Integer> values) {
            List<Integer> dimensions = new ArrayList<>(values);
            dimensions.sort(Integer::compare);
            x = dimensions.get(0);
            y = dimensions.get(1);
            z = dimensions.get(2);
        }

        Shape(String s) {
            List<Integer> dimensions = Arrays.stream(s.split(" ")).map(String::trim).filter(v -> !v.isEmpty()).map(Integer::parseInt).toList();
            this(dimensions);
        }

        boolean isValid() {
            return x + y > z;
        }
    }
}
