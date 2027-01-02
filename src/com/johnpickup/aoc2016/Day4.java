package com.johnpickup.aoc2016;

import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;
import static com.johnpickup.util.Logging.log;

public class Day4 {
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

                List<Room> rooms = lines.stream().map(Room::new).toList();

                long part1 = rooms.stream().filter(Room::isValid).map(room -> room.sectorId).reduce(0, Integer::sum);
                log("Part 1: %d%n", part1);
                List<Room> decryptedRooms = rooms.stream().filter(Room::isValid).map(Room::decrypt).toList();
                log("Part 2: %s%n", decryptedRooms.stream().map(Room::toString)
                        .filter(s -> s.contains("northpole"))
                        .collect(Collectors.joining("\n")));
            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            log("Time: " + (end - start) + "ms");
        }
    }

    @RequiredArgsConstructor
    @ToString
    static class Room {
        final String name;
        final int sectorId;
        final String checksum;
        final Pattern pattern = Pattern.compile("([a-z\\-]+)-([0-9]+)\\[([a-z]+)]");
        Room(String s) {
            Matcher matcher = pattern.matcher(s);
            if (!matcher.matches()) throw new RuntimeException("Failed to parse " + s);
            name = matcher.group(1);
            sectorId = Integer.parseInt(matcher.group(2));
            checksum = matcher.group(3);
        }

        public boolean isValid() {
            Map<Character, Integer> freq = new HashMap<>();
            String strippedName = name.replaceAll("-", "");
            for (int i = 0; i < strippedName.length(); i++) {
                char c = strippedName.charAt(i);
                freq.put(c, freq.getOrDefault(c, 0)+1);
            }

            Map<Integer, List<Character>> byFreq = new TreeMap<>();
            for (Map.Entry<Character, Integer> freqEntry : freq.entrySet()) {
                byFreq.putIfAbsent(freqEntry.getValue(), new ArrayList<>());
                byFreq.get(freqEntry.getValue()).add(freqEntry.getKey());
            }

            StringBuilder predicted = new StringBuilder();
            List<Integer> freqDesc = byFreq.keySet().stream().sorted((a, b) -> Integer.compare(b, a)).toList();
            for (Integer f : freqDesc) {
                List<Character> characters = new ArrayList<>(byFreq.get(f));
                characters.sort(Character::compareTo);
                characters.forEach(c -> predicted.append(c));
            }

            return predicted.toString().indexOf(checksum) == 0;
        }

        public Room decrypt() {
            StringBuilder sb = new StringBuilder();

            for (int i = 0; i < name.length(); i++) {
                char c = name.charAt(i);
                sb.append(rotate(c, sectorId));
            }

            return new Room(sb.toString(), sectorId, checksum);
        }

        private char rotate(char c, int n) {
            if (c=='-') return ' ';
            return (char)((c-'a' + n) % 26 + 'a');
        }
    }
}
