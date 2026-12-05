package com.johnpickup.aoc2026;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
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

                Microwave microwave = new Microwave(lines.getFirst());
                System.out.println("Part 1: " + microwave.part1());
                System.out.println("Part 2: " + microwave.part2());

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static class Microwave {
        final List<Button> buttons;
        Microwave(String input) {
            String[] parts = input.split(" ");
            buttons = Arrays.stream(parts).map(Button::parse).toList();
        }

        public long part1() {
            List<List<Button>> combinations = generateCombinations();
            Set<Integer> values = combinations.stream().map(Microwave::calculate).collect(Collectors.toSet());
            return values.stream().reduce(0, Integer::sum);
        }

        public long part2() {
            Set<Integer> possibleValues = generateAllPossibleValues();
            return possibleValues.stream().reduce(0, Integer::sum);
        }

        private Set<Integer> generateAllPossibleValues() {
            Set<Integer> knownValues = new HashSet<>();
            knownValues.add(0);
            Set<Integer> prevKnownValues = Collections.emptySet();
            do {
                Set<Integer> newValues = new HashSet<>();
                prevKnownValues = new HashSet<>(knownValues);
                for (Integer knownValue : knownValues) {
                    for (Button button : buttons) {
                        int newValue = button.applyWithLimit(knownValue);
                        newValues.add(newValue);
                    }
                }
                knownValues.addAll(newValues);
            }
            while (!prevKnownValues.equals(knownValues));
            return knownValues;
        }

        private List<List<Button>> generateCombinations() {
            List<Button> buttonsWithNull = new ArrayList<>(buttons);
            buttonsWithNull.add(new NullButton());
            List<List<Button>> result = new ArrayList<>();

            for (Button button1 : buttonsWithNull) {
                for (Button button2 : buttonsWithNull) {
                    for (Button button3 : buttonsWithNull) {
                        result.add(Arrays.asList(button1, button2, button3));
                    }
                }
            }
            return result;
        }

        private static int calculate(List<Button> buttons) {
            int value = 0;
            for (Button button : buttons) {
                value = button.apply(value);
            }
            return value;
        }

    }

    static abstract class Button {
        static Button parse(String input) {
            input = input.substring(1, input.length()-1);
            if (input.length()==1) return new DigitButton(input);
            if (input.contains("*")) return new MultiplyButton(input);
            if (input.contains("/")) return new DivideButton(input);
            if (input.contains("->")) return new ReplaceButton(input);
            if (input.equals("bksp")) return new DeleteButton();
            if (input.equals("oct")) return new OctalButton();
            throw new RuntimeException("Unknown button type " + input);
        }

        abstract int apply(int value);

        int applyWithLimit(int value) {
            int newValue = apply(value);
            return (newValue <= 9999) ? newValue : value;
        }
    }

    static class DigitButton extends Button {
        final int digit;
        DigitButton(String input) {
            digit = Integer.parseInt(input);
        }

        @Override
        int apply(int value) {
            if (value == 0) return digit;
            return value*10 + digit;
        }
    }

    static class MultiplyButton extends Button {
        final int digit;
        MultiplyButton(String input) {
            digit = Integer.parseInt(input.substring(1));
        }

        @Override
        int apply(int value) {
            return value*digit;
        }
    }

    static class DivideButton extends Button {
        final int digit;
        DivideButton(String input) {
            digit = Integer.parseInt(input.substring(1));
        }

        @Override
        int apply(int value) {
            return value/digit;
        }
    }

    static class ReplaceButton extends Button {
        final String digit1;
        final String digit2;
        ReplaceButton(String input) {
            String[] parts = input.split("->");
            digit1 = parts[0];
            digit2 = parts[1];
        }

        int apply(int value) {
            return Integer.parseInt(Integer.toString(value).replaceAll(digit1, digit2));
        }
    }

    static class DeleteButton extends Button {
        @Override
        int apply(int value) {
            return value/10;
        }
    }

    static class OctalButton extends Button {
        @Override
        int apply(int value) {
            return Integer.parseInt(String.format("%o", value));
        }
    }

    static class NullButton extends Button {
        @Override
        int apply(int value) {
            return value;
        }
    }
}