package com.johnpickup.aoc2015;

import com.johnpickup.util.Coord;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day25 {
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

                long index = coordToIndex(parseCoord(lines.getFirst()));
                long part1 = calcCode(index);
                System.out.println("Part 1: " + part1);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    private static Coord parseCoord(String line) {
        Pattern p = Pattern.compile("To continue, please consult the code grid in the manual.  Enter the code at row ([0-9]+), column ([0-9]+).");
        Matcher matcher = p.matcher(line);
        if (!matcher.matches()) {
            return Coord.ORIGIN;
        }
        return new Coord(Integer.parseInt(matcher.group(2)), Integer.parseInt(matcher.group(1)));
    }

    private static long calcCode(long index) {
        long result = 20151125L;
        for (int i = 1; i < index; i++) {
            result = (result * 252533L) % 33554393L;
        }
        return result;
    }

    private static long coordToIndex(Coord coord) {
        long result = 1L;
        Coord c = new Coord(1, 1);
        Coord upAndLeft = new Coord(1, -1);
        while (!c.equals(coord)) {
            result++;
            if (c.getY()>1) {
                c = c.add(upAndLeft);
            } else {
                c = new Coord(1, c.getX() + 1);
            }
        }
        return result;
    }

}
