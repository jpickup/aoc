package com.johnpickup.aoc2015;

import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day15 {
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

                List<Ingredient> ingredients = lines.stream().map(Ingredient::parse).toList();
                System.out.println(ingredients);

                long part1 = Cookie.bestScore(ingredients, null);
                System.out.println("Part 1: " + part1);
                long part2 = Cookie.bestScore(ingredients, 500L);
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
    static class Ingredient {
        final String name;
        final int capacity;
        final int durability;
        final int flavor;
        final int texture;
        final int calories;
        static Pattern p = Pattern.compile("([A-Za-z]+): capacity ([0-9-]+), durability ([0-9-]+), flavor ([0-9-]+), texture ([0-9-]+), calories ([0-9-]+)");
        static Ingredient parse(String line) {
            Matcher matcher = p.matcher(line);
            if (!matcher.matches()) throw new RuntimeException("Failed to parse " + line);
            return new Ingredient(matcher.group(1),
                    Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3)),
                    Integer.parseInt(matcher.group(4)),
                    Integer.parseInt(matcher.group(5)),
                    Integer.parseInt(matcher.group(6)));
        }
    }

    static class Cookie {
        static long bestScore(List<Ingredient> ingredients, Long targetCalories) {
            long best = 0L;
            if (ingredients.size() == 2) {
                for (int i = 0; i <= 100; i++) {
                    int j = 100 - i;
                    Map<Ingredient, Integer> ingredientMap = Map.of(ingredients.get(0), i, ingredients.get(1), j);
                    if (targetCalories != null && calories(ingredientMap) != targetCalories) continue;
                    long score = score(ingredientMap);
                    if (score > best) best = score;
                }
            }

            if (ingredients.size() == 4) {
                for (int i = 0; i <= 100; i++) {
                    for (int j = 0; j <= 100; j++) {
                        for (int k = 0; k <= 100; k++) {
                            int l = 100 - i - j - k;
                            if (l < 0) continue;
                            Map<Ingredient, Integer> ingredientMap = Map.of(ingredients.get(0), i,
                                    ingredients.get(1), j,
                                    ingredients.get(2), k,
                                    ingredients.get(3), l);
                            if (targetCalories != null && calories(ingredientMap) != targetCalories) continue;
                            long score = score(ingredientMap);
                            if (score > best) best = score;
                        }
                    }
                }
            }
            return best;
        }

        static long score(Map<Ingredient, Integer> recipe) {
            int capacity = 0;
            int durability = 0;
            int flavor = 0;
            int texture = 0;

            for (Map.Entry<Ingredient, Integer> recipeEntry : recipe.entrySet()) {
                capacity += recipeEntry.getValue() * recipeEntry.getKey().capacity;
                durability += recipeEntry.getValue() * recipeEntry.getKey().durability;
                flavor += recipeEntry.getValue() * recipeEntry.getKey().flavor;
                texture += recipeEntry.getValue() * recipeEntry.getKey().texture;
            }
            return (long)Math.max(0, capacity) * Math.max(0, durability) * Math.max(0, flavor) * Math.max(0, texture);
        }

        static long calories(Map<Ingredient, Integer> recipe) {
            int result = 0;

            for (Map.Entry<Ingredient, Integer> recipeEntry : recipe.entrySet()) {
                result += recipeEntry.getValue() * recipeEntry.getKey().calories;
            }
            return result;
        }
    }
}
