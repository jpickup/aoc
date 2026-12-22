package com.johnpickup.aoc2026;

import com.johnpickup.util.Range;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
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
                //System.out.printf("%s -> %s%n", instruction, acc);
            }
            return acc;
        }

        public long part2(long target) {
            Set<Range<Long>> result = Collections.singleton(new Range<>(target, target));
            for (int i = instructions.size()-1; i >=0; i--) {
                result = instructions.get(i).possibleInputs(result);
                result = mergeRanges(result);
                //System.out.printf("%s -> %s%n", instructions.get(i), result);
            }
//            List<Range<Long>> sortedResult = new ArrayList<>(result);
//            sortedResult.sort(Range::compareTo);
//            System.out.println(sortedResult);
            return result.stream().map(r -> r.getUpper()-r.getLower()+1).reduce(0L, Long::sum);
        }

        private static Set<Range<Long>> mergeRanges(Set<Range<Long>> ranges) {
            List<Range<Long>> sortedRanges = new ArrayList<>(ranges);
            sortedRanges.sort(Range::compareTo);
            Set<Range<Long>> result = new HashSet<>();
            Range<Long> joined = null;
            for (Range<Long> sortedRange : sortedRanges) {
                if (joined == null) {
                    joined = sortedRange;
                } else if (joined.getUpper() + 1 >= sortedRange.getLower()) {
                    joined = new Range<>(Math.min(joined.getLower(), sortedRange.getLower()),
                            Math.max(joined.getUpper(), sortedRange.getUpper()));
                } else {
                    result.add(joined);
                    joined = sortedRange;
                }
            }
            if (joined != null) result.add(joined);
            return result;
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
        public abstract Set<Range<Long>> reverseApply(Range<Long> output);

        public Set<Range<Long>> possibleInputs(Set<Range<Long>> outputs) {
            Set<Range<Long>> result = new HashSet<>();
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
        public Set<Range<Long>> reverseApply(Range<Long> output) {
            Set<Range<Long>> inputs = new HashSet<>();
            Range<Long> potential = new Range<>(output.getLower() - value, output.getUpper() - value);
            inputs.addAll(conditional.matchingRanges(potential));
            inputs.addAll(conditional.notMatchingRanges(output));
            return inputs;
        }

        @Override
        public String toString() {
            return String.format("%s +%d ",conditional, value);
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
        public Set<Range<Long>> reverseApply(Range<Long> output) {
            Set<Range<Long>> inputs = new HashSet<>();
            Range<Long> potential = new Range<>(value - output.getLower(), value - output.getUpper());
            inputs.addAll(conditional.matchingRanges(potential));
            inputs.addAll(conditional.notMatchingRanges(output));
            return inputs;
        }

        @Override
        public String toString() {
            return String.format("%s %d-X",conditional, value);
        }
    }

    static abstract class Conditional {
        public abstract boolean apply(long acc);
        public abstract Set<Range<Long>> matchingRanges(Range<Long> range);
        public abstract Set<Range<Long>> notMatchingRanges(Range<Long> range);

        static Conditional parse(String s) {
            if (s.trim().isEmpty()) return new Always();
            String[] parts = s.split(" ");
            return switch (parts[1]) {
                case ">" -> new GreaterThan(Long.parseLong(parts[2]));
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
        public Set<Range<Long>> matchingRanges(Range<Long> range) {
            return Set.of(range);
        }

        @Override
        public Set<Range<Long>> notMatchingRanges(Range<Long> range) {
            return Set.of();
        }

        @Override
        public String toString() {
            return "";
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
        public Set<Range<Long>> matchingRanges(Range<Long> range) {
            if (range.getLower() > value) return Set.of();      // no match
            if (range.getUpper() < value) return Set.of(range); // all match
            return Set.of(new Range<>(range.getLower(), value-1));
        }

        @Override
        public Set<Range<Long>> notMatchingRanges(Range<Long> range) {
            if (range.getLower() > value) return Set.of(range);     // all mismatch
            if (range.getUpper() < value) return Set.of();          // no mismatch
            return Set.of(new Range<>(value, range.getUpper()));
        }

        @Override
        public String toString() {
            return String.format("<%d", value);
        }
    }

    @RequiredArgsConstructor
    static class GreaterThan extends Conditional {
        final long value;
        @Override
        public boolean apply(long acc) {
            return acc > value;
        }

        @Override
        public Set<Range<Long>> matchingRanges(Range<Long> range) {
            if (range.getLower() > value) return Set.of(range);     // all mismatch
            if (range.getUpper() < value) return Set.of();          // no mismatch
            return Set.of(new Range<>(value+1, range.getUpper()));
        }

        @Override
        public Set<Range<Long>> notMatchingRanges(Range<Long> range) {
            if (range.getLower() > value) return Set.of();      // no match
            if (range.getUpper() < value) return Set.of(range); // all match
            return Set.of(new Range<>(range.getLower(), value));
        }

        @Override
        public String toString() {
            return String.format(">%d", value);
        }
    }

}
