package com.johnpickup.aoc2015;

import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day19BFS {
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

                Machine machine = new Machine(lines);
                //System.out.println("Part 1: " + machine.part1());
                System.out.println("Part 2: " + machine.part2());

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static class Machine {
        final List<Replacement> replacements;
        final Map<String, List<Replacement>> replacementsBySource;
        final Map<String, List<Replacement>> replacementsByTarget;
        final String medicine;

        Machine(List<String> lines) {
            replacements = lines.stream().filter(l -> l.contains("=>")).map(Replacement::new).toList();
            medicine = lines.getLast();
            replacementsBySource = new HashMap<>();
            replacementsByTarget = new HashMap<>();
            for (Replacement replacement : replacements) {
                replacementsBySource.putIfAbsent(replacement.from, new ArrayList<>());
                replacementsBySource.get(replacement.from).add(replacement);
                replacementsByTarget.putIfAbsent(replacement.to, new ArrayList<>());
                replacementsByTarget.get(replacement.to).add(replacement);
            }
        }

        public long part1() {
            return allReplacements(medicine).size();
        }

        private Set<String> allReplacements(String molecule) {
            Set<String> result = new HashSet<>();
            List<String> medicineAtoms = breakIntoAtoms(molecule);

            List<String> before = new ArrayList<>();
            List<String> after = new ArrayList<>(medicineAtoms);
            for (String medicineAtom : medicineAtoms) {
                after.remove(medicineAtom);
                for (Replacement replacement : replacementsBySource.getOrDefault(medicineAtom, Collections.emptyList())) {
                    String newMolecule = buildMolecule(before, replacement.to, after);
                    result.add(newMolecule);
                }
                before.add(medicineAtom);
            }
            return result;
        }

        private String buildMolecule(List<String> before, String middle, List<String> after) {
            List<String> result = new ArrayList<>(before);
            result.add(middle);
            result.addAll(after);
            return result.stream().reduce("", (a, b) -> a + b);
        }

        private List<String> breakIntoAtoms(String molecule) {
            List<String> result = new ArrayList<>();
            StringBuilder buff = new StringBuilder();
            for (int i = 0; i < molecule.length(); i++) {
                if (Character.isUpperCase(molecule.charAt(i))) {
                    if (!buff.isEmpty()) {
                        result.add(buff.toString());
                        buff = new StringBuilder();
                    }
                }
                buff.append(molecule.charAt(i));
            }
            if (!buff.isEmpty()) {
                result.add(buff.toString());
            }
            return result;
        }

        public long part2() {
            //System.out.println(findPossible("e", 1));
            return findShortest("e", medicine);
        }

        private long findShortest(String from, String target) {
            int depth = 0;
            Set<String> visited = new HashSet<>();
            Set<String> possible = new HashSet<>();
            possible.add(from);

            while (!possible.isEmpty()) {
                for (String p : possible) {
                    visited.add(p);
                    if (p.equals(target)) return depth;
                }
                Set<String> nextPossible = new HashSet<>();
                for (String p : possible) {
                    Set<String> potentialReplacements = allReplacements(p);
                    potentialReplacements.removeAll(visited);
                    nextPossible.addAll(potentialReplacements.stream().filter(r -> r.length() <= target.length()).collect(Collectors.toSet()));
                }
                possible = nextPossible;
                depth++;
                System.out.printf("%d: %d%n", depth, possible.size());
            }

            throw new RuntimeException("Failed to find");
        }
    }
    
    @EqualsAndHashCode
    @ToString
    @RequiredArgsConstructor
    static class Replacement {
        final String from;
        final String to;
        Replacement(String line) {
            String[] parts = line.split(" => ");
            this(parts[0],parts[1]);
        }
    }
}
