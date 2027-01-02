package com.johnpickup.aoc2016;

import com.johnpickup.util.CharGrid;
import com.johnpickup.util.Coord;
import com.johnpickup.util.Direction;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;
import static com.johnpickup.util.Logging.log;

public class Day2 {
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

                String layout1 = """
                        123
                        456
                        789
                        """;

                String layout2 = """
                          1
                         234
                        56789
                         ABC
                          D
                        """;

                Keypad keypad1 = new Keypad(lines, layout1);
                Keypad keypad2 = new Keypad(lines, layout2);

                log("Part 1: %s%n", keypad1.execute());
                log("Part 2: %s%n", keypad2.execute());
            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            log("Time: " + (end - start) + "ms");
        }
    }

    static class Keypad {
        final List<List<Direction>> instructions;
        final CharGrid buttons;
        Keypad(List<String> lines, String layout) {
            instructions = lines.stream().map(this::directions).toList();
            buttons = new CharGrid(Arrays.stream(layout.split("\n")).toList());
        }

        private List<Direction> directions(String s) {
            List<Direction> result = new ArrayList<>();
            for (int i = 0; i < s.length(); i++) {
                result.add(Direction.parse(s.charAt(i)));
            }
            return result;
        }

        public String execute() {
            String result = "";
            Coord c = buttons.findCells('5').stream().findFirst().orElseThrow();

            for (List<Direction> instruction : instructions) {
                c = followInstruction(c, instruction);
                result += coordToDigit(c);
            }
            return result;
        }

        private Coord followInstruction(Coord c, List<Direction> instruction) {
            for (Direction direction : instruction) {
                Coord prev = c;
                c = c.move(direction, 1);
                if (buttons.getCell(c) == ' ') c=prev;
            }
            return c;
        }

        private char coordToDigit(Coord c) {
            return buttons.getCell(c);
        }
    }
}
