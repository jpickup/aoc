package com.johnpickup.aoc2015;

import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day23 {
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

                computer.init(0);
                long part1 = computer.execute();
                System.out.println("Part 1: " + part1);

                computer.init(1);

                long part2 = computer.execute();
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static class Computer {
        final List<Instruction> instructions;
        long a;
        long b;
        long ip;

        void init(int a) {
            this.a = a;
            b = 0;
            ip = 0;
        }

        Computer(List<String> lines) {
            instructions = lines.stream().map(Instruction::parse).toList();
        }

        long execute() {
            while (ip >= 0 && ip < instructions.size()) {
                instructions.get((int)ip).execute(this);
                //System.out.println(this);
            }
            return b;
        }

        long getRegister(char register) {
            return switch (register) {
                case 'a' -> a;
                case 'b' -> b;
                case 'i' -> ip;
                default -> throw new RuntimeException("Invalid register " + register);
            };
        }

        void setRegister(char register, long value) {
            if (value<0) value=0;
            switch (register) {
                case 'a': a = value; break;
                case 'b': b = value; break;
                case 'i': ip = value; break;
                default: throw new RuntimeException("Invalid register " + register);
            }
        }

        void step() {
            ip++;
        }

        @Override
        public String toString() {
            return String.format("a: %d, b: %d, ip: %d", a, b, ip);
        }
    }

    static abstract class Instruction {
        static Instruction parse(String line) {
            String[] parts = line.split(" ");
            return switch (parts[0]) {
                case "hlf" -> new Half(parts[1].charAt(0));
                case "tpl" -> new Triple(parts[1].charAt(0));
                case "inc" -> new Increment(parts[1].charAt(0));
                case "jmp" -> new Jump(Integer.parseInt(parts[1]));
                case "jie" -> new JumpIfEven(parts[1].charAt(0), Integer.parseInt(parts[2]));
                case "jio" -> new JumpIfOne(parts[1].charAt(0), Integer.parseInt(parts[2]));
                default -> throw new RuntimeException("Unknown instruction " + line);
            };
        }

        abstract void execute(Computer computer);
    }

    @RequiredArgsConstructor
    static class Half extends Instruction {
        final char register;

        @Override
        void execute(Computer computer) {
            computer.setRegister(register, computer.getRegister(register)/2);
            computer.step();
        }
    }

    @RequiredArgsConstructor
    static class Triple extends Instruction {
        final char register;

        @Override
        void execute(Computer computer) {
            computer.setRegister(register, computer.getRegister(register) * 3);
            computer.step();
        }
    }

    @RequiredArgsConstructor
    static class Increment extends Instruction {
        final char register;

        @Override
        void execute(Computer computer) {
            computer.setRegister(register, computer.getRegister(register) + 1);
            computer.step();
        }
    }

    @RequiredArgsConstructor
    static class Jump extends Instruction {
        final int offset;

        @Override
        void execute(Computer computer) {
            computer.setRegister('i', computer.getRegister('i') + offset);
        }
    }

    @RequiredArgsConstructor
    static class JumpIfEven extends Instruction {
        final char register;
        final int offset;

        @Override
        void execute(Computer computer) {
            if (computer.getRegister(register) % 2 == 0)
                computer.setRegister('i', computer.getRegister('i') + offset);
            else
                computer.step();
        }
    }

    @RequiredArgsConstructor
    static class JumpIfOne extends Instruction {
        final char register;
        final int offset;

        @Override
        void execute(Computer computer) {
            if (computer.getRegister(register) == 1)
                computer.setRegister('i', computer.getRegister('i') + offset);
            else
                computer.step();
        }
    }

}
