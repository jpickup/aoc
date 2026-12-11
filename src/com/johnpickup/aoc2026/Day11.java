package com.johnpickup.aoc2026;

import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day11 {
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

                Computer computer = new Computer(lines);
                System.out.println("Part 1: " + computer.part1(2026L));
                System.out.println("Part 2: " + computer.part2(2026L));
            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static class Computer {
        final List<Instruction> instructions;
        long acc;
        Computer(List<String> lines) {
            instructions = lines.stream().map(Instruction::parse).toList();
        }

        public long part1(long start) {
            acc = start;
            for (Instruction instruction : instructions) {
                acc = instruction.apply(acc);
            }
            return acc;
        }

        public long part2(long target) {
            Set<Long> result = Collections.singleton(target);
            for (int i = instructions.size()-1; i >=0; i--) {
                result = instructions.get(i).possibleInputs(result);
            }
            System.out.println(result);
            //return result.stream().filter(r -> part1(r) == target).count();
            return result.size();
        }

    }

    static abstract class Instruction {
        static Instruction parse(String s) {
            Conditional conditional = ALWAYS;
            if (s.contains("if")) {
                conditional = Conditional.parse(s.split(" if ")[1]);
            }
            String[] parts = s.split(" ");
            if (parts[2].equals("acc"))
                return new Add(Long.parseLong(parts[4]), conditional);
            else
                return new Subtract(Long.parseLong(parts[2]), conditional);
        }

        public abstract long apply(long acc);
        public abstract Set<Long> reverseApply(long output);

        public Set<Long> possibleInputs(Set<Long> outputs) {
            Set<Long> result = new HashSet<>();
            outputs.forEach(o -> result.addAll(reverseApply(o)));
            return result;
        }
    }

    // acc = acc + -359
    // acc = acc + -1 if acc < 2384
    @RequiredArgsConstructor
    static class Add extends Instruction {
        final long value;
        final Conditional conditional;
        @Override
        public long apply(long acc) {
            return (conditional.apply(acc)) ? acc + value : acc;
        }

        @Override
        public Set<Long> reverseApply(long output) {
            Set<Long> inputs = new HashSet<>();
            long potential = output - value;
            if (conditional.apply(potential)) inputs.add(potential);
            if (!conditional.apply(output)) inputs.add(output);
            return inputs;
        }
    }

    // acc = 3937 - acc
    // acc = 4773 - acc if acc > 2385
    @RequiredArgsConstructor
    static class Subtract extends Instruction {
        final long value;
        final Conditional conditional;
        @Override
        public long apply(long acc) {
            return (conditional.apply(acc)) ? value - acc : acc;
        }

        @Override
        public Set<Long> reverseApply(long output) {
            Set<Long> inputs = new HashSet<>();
            long potential = value - output;
            if (conditional.apply(potential)) inputs.add(potential);
            if (!conditional.apply(output)) inputs.add(output);
            return inputs;
        }
    }

    static abstract class Conditional {
        public abstract boolean apply(long acc);
        public abstract List<Boolean> possibleValues();
        static Conditional parse(String s) {
            if (s.trim().isEmpty()) return new Always();
            String[] parts = s.split(" ");
            return switch (parts[1]) {
                case ">" -> new Greater(Long.parseLong(parts[2]));
                case "<" -> new LessThan(Long.parseLong(parts[2]));
                default -> throw new RuntimeException("Unknown condition " + s);
            };
        }

    }

    static class Always extends Conditional {
        @Override
        public boolean apply(long acc) {
            return true;
        }

        @Override
        public List<Boolean> possibleValues() {
            return List.of(true);
        }
    }

    static final Conditional ALWAYS = new Always();

    @RequiredArgsConstructor
    static class LessThan extends Conditional {
        final long value;
        @Override
        public boolean apply(long acc) {
            return acc < value;
        }

        @Override
        public List<Boolean> possibleValues() {
            return List.of(false, true);
        }
    }

    @RequiredArgsConstructor
    static class Greater extends Conditional {
        final long value;
        @Override
        public boolean apply(long acc) {
            return acc > value;
        }

        @Override
        public List<Boolean> possibleValues() {
            return List.of(false, true);
        }
    }

}
