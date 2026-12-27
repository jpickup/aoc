package com.johnpickup.aoc2015;

import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day14 {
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

                List<Reindeer> reindeer = lines.stream().map(Reindeer::parse).toList();

                int time = isTest ? 1000 : 2503;
                long part1 = reindeer.stream().map(r -> r.distanceInTime(time)).max(Long::compareTo).orElseThrow();
                System.out.println("Part 1: " + part1);
                long part2 = Reindeer.calcPoints(reindeer, time);
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    @RequiredArgsConstructor
    @ToString
    static class Reindeer {
        final int velocity;
        final int duration;
        final int rest;
        int position = 0;
        int points = 0;
        int time = 0;
        static Reindeer parse(String s) {
            String[] parts = s.split(" ");
            return new Reindeer(Integer.parseInt(parts[3]), Integer.parseInt(parts[6]), Integer.parseInt(parts[13]));
        }

        public static long calcPoints(List<Reindeer> reindeer, int totalTime) {
            for (int t=0; t < totalTime; t++) {
                reindeer.forEach(Reindeer::tick);
                int furthest = reindeer.stream().map(r -> r.position).max(Integer::compareTo).orElseThrow();
                reindeer.forEach(r -> r.awardIfFurthest(furthest));
            }
            return reindeer.stream().map(r -> r.points).max(Integer::compareTo).orElseThrow();
        }

        private void awardIfFurthest(int furthest) {
            if (position == furthest) points++;
        }

        private void tick() {
            int repeat = duration + rest;
            int withinRepeat = time % repeat;
            if (withinRepeat < duration) position += velocity;
            time++;
        }

        public long distanceInTime(int time) {
            long distance = 0L;
            int t = 0;
            int repeat = duration + rest;
            while (t < time) {
                int remain = time - t;
                if (t % repeat == 0) {
                    t += Math.min(duration, remain);
                    distance += velocity * Math.min(duration, remain);
                } else {
                    t += rest;
                }
            }
            return distance;
        }

    }
}
