package com.johnpickup.aoc2015;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day7 {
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

                Gate.init();
                lines.forEach(Gate::parse);

                if (isTest) {
                    System.out.println("d = " + Gate.getValue("d"));
                    System.out.println("e = " + Gate.getValue("e"));
                    System.out.println("f = " + Gate.getValue("f"));
                    System.out.println("g = " + Gate.getValue("g"));
                    System.out.println("h = " + Gate.getValue("h"));
                    System.out.println("i = " + Gate.getValue("i"));
                    System.out.println("x = " + Gate.getValue("x"));
                    System.out.println("y = " + Gate.getValue("y"));
                } else {
                    int part1 = Gate.getValue("a");
                    System.out.println("Part 1: " + part1);
                    Gate.clearCache();
                    Gate.setValue("b", part1);
                    int part2 = Gate.getValue("a");
                    System.out.println("Part 2: " + part2);
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static abstract class Gate {
        static Map<String, Gate> gates = new HashMap<>();
        static Map<String, Integer> values = new HashMap<>();
        static void init() {
            gates.clear();
            values.clear();
        }

        public Gate(String output) {
            this.output = output;
            gates.put(this.output, this);
        }

        public static void clearCache() {
            values.clear();
        }

        public static void setValue(String wire, int value) {
            values.put(wire, value);
        }

        public static int getValue(String wire) {
            if (!values.containsKey(wire)) {
                int value = 0;
                try {
                    value = Integer.parseInt(wire);
                } catch (NumberFormatException ex) {
                    value = gates.get(wire).outputValue();
                }
                values.put(wire, value);
            }
            return values.get(wire);
        }

        final String output;

        abstract List<String> inputs();
        abstract char outputValue();
        static Gate parse(String line) {
            if (line.contains(" AND ")) return new AndGate(line);
            if (line.contains(" OR ")) return new OrGate(line);
            if (line.contains(" LSHIFT ")) return new LeftShiftGate(line);
            if (line.contains(" RSHIFT ")) return new RightShiftGate(line);
            if (line.contains("NOT ")) return new NotGate(line);
            return new DirectGate(line);
        }
    }

    static class DirectGate extends Gate {
        final String input;
        DirectGate(String line) {
            String[] parts = line.split(" -> ");
            input = parts[0];
            super(parts[1]);
        }

        @Override
        List<String> inputs() {
            return List.of(input);
        }

        @Override
        public String toString() {
            return String.format("%s -> %s", input, output);
        }

        @Override
        char outputValue() {
            return (char) getValue(input);
        }
    }

    static class AndGate extends Gate {
        final String input1;
        final String input2;
        AndGate(String line) {
            String[] parts = line.split(" -> ");
            String[] leftParts = parts[0].split(" AND ");
            input1 = leftParts[0];
            input2 = leftParts[1];
            super(parts[1]);
        }

        @Override
        List<String> inputs() {
            return List.of(input1, input2);
        }

        @Override
        public String toString() {
            return String.format("%s AND %s -> %s", input1, input2, output);
        }

        @Override
        char outputValue() {
            return (char)(getValue(input1) & getValue(input2));
        }
    }

    static class OrGate extends Gate {
        final String input1;
        final String input2;
        OrGate(String line) {
            String[] parts = line.split(" -> ");
            String[] leftParts = parts[0].split(" OR ");
            input1 = leftParts[0];
            input2 = leftParts[1];
            super(parts[1]);
        }

        @Override
        List<String> inputs() {
            return List.of(input1, input2);
        }

        @Override
        public String toString() {
            return String.format("%s OR %s -> %s", input1, input2, output);
        }

        @Override
        char outputValue() {
            return (char)(getValue(input1) | getValue(input2));
        }
    }

    static class LeftShiftGate extends Gate {
        final String input;
        final int shift;
        LeftShiftGate(String line) {
            String[] parts = line.split(" -> ");
            String[] leftParts = parts[0].split(" LSHIFT ");
            input = leftParts[0];
            shift = Integer.parseInt(leftParts[1]);
            super(parts[1]);
        }

        @Override
        List<String> inputs() {
            return List.of(input);
        }

        @Override
        public String toString() {
            return String.format("%s LSHIFT %d -> %s", input, shift, output);
        }

        @Override
        char outputValue() {
            return (char)(getValue(input) << shift);
        }
    }

    static class RightShiftGate extends Gate {
        final String input;
        final int shift;
        RightShiftGate(String line) {
            String[] parts = line.split(" -> ");
            String[] leftParts = parts[0].split(" RSHIFT ");
            input = leftParts[0];
            shift = Integer.parseInt(leftParts[1]);
            super(parts[1]);
        }

        @Override
        List<String> inputs() {
            return List.of(input);
        }

        @Override
        public String toString() {
            return String.format("%s RSHIFT %d -> %s", input, shift, output);
        }

        @Override
        char outputValue() {
            return (char)(getValue(input) >> shift);
        }
    }

    static class NotGate extends Gate {
        final String input;
        NotGate(String line) {
            String[] parts = line.split(" -> ");
            String[] leftParts = parts[0].split("NOT ");
            input = leftParts[1];
            super(parts[1]);
        }

        @Override
        List<String> inputs() {
            return List.of(input);
        }

        @Override
        public String toString() {
            return String.format("NOT %s -> %s", input, output);
        }

        @Override
        char outputValue() {
            return (char)(~getValue(input));
        }
    }
}
