package com.johnpickup.aoc2015;

import com.johnpickup.util.Sets;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day21 {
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

                Shop shop = new Shop();
                Boss boss = new Boss(lines);

                int playerHitPoints = isTest ? 12 : 100;
                Player player = new Player(playerHitPoints, shop, boss);
                System.out.println("Part 1: " + player.part1());
                System.out.println("Part 2: " + player.part2());

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    @RequiredArgsConstructor
    static class Player {
        final int initialHitPoints;
        final Shop shop;
        final Boss boss;

        public int part1() {
            Set<Set<Item>> possibleItems = shop.possibleItems();
            List<Set<Item>> sortedByCost = new ArrayList<>(possibleItems);
            sortedByCost.sort(this::costComparer);
            for (Set<Item> items : sortedByCost) {
                if (winsBattle(items)) {
                    return cost(items);
                }
            }
            throw new RuntimeException("No winning combination found");
        }

        public int part2() {
            Set<Set<Item>> possibleItems = shop.possibleItems();
            List<Set<Item>> sortedByCost = new ArrayList<>(possibleItems);
            sortedByCost.sort(this::reverseCostComparer);
            for (Set<Item> items : sortedByCost) {
                if (!winsBattle(items)) {
                    return cost(items);
                }
            }
            throw new RuntimeException("No winning combination found");
        }

        private boolean winsBattle(Set<Item> items) {
            int playerHitPoints = initialHitPoints;
            int bossHitPoints = boss.hitPoints;

            int playerTotalDamage = items.stream().map(i -> i.damage).reduce(0, Integer::sum);
            int playerTotalArmor = items.stream().map(i -> i.armor).reduce(0, Integer::sum);

            while (playerHitPoints > 0 && bossHitPoints > 0) {
                int playerDamage = Math.max(playerTotalDamage - boss.armour, 1);
                bossHitPoints -= playerDamage;
                if (bossHitPoints<=0) return true;

                int bossDamage = Math.max(boss.damage - playerTotalArmor, 1);
                playerHitPoints -= bossDamage;
                if (playerHitPoints<=0) return false;
            }

            throw new RuntimeException("Can't get here!");
        }

        private int costComparer(Set<Item> s1, Set<Item> s2) {
            return Integer.compare(cost(s1), cost(s2));
        }

        private int reverseCostComparer(Set<Item> s1, Set<Item> s2) {
            return costComparer(s2, s1);
        }

        private int cost(Set<Item> items) {
            return items.stream().map(i -> i.cost).reduce(0, Integer::sum);
        }
    }

    @ToString
    static class Boss {
        final int hitPoints;
        final int damage;
        final int armour;
        Boss(List<String> lines) {
            hitPoints = parseLine(lines.get(0));
            damage = parseLine(lines.get(1));
            armour = parseLine(lines.get(2));
        }

        private static int parseLine(String line) {
            return Integer.parseInt(line.split(":")[1].trim());
        }
    }

    static class Shop {
        final List<Item> items;

        Shop() {
            items = new ArrayList<>();
            items.add(Item.parse(ItemType.WEAPON, "Dagger        8     4       0"));
            items.add(Item.parse(ItemType.WEAPON, "Shortsword   10     5       0"));
            items.add(Item.parse(ItemType.WEAPON, "Warhammer    25     6       0"));
            items.add(Item.parse(ItemType.WEAPON, "Longsword    40     7       0"));
            items.add(Item.parse(ItemType.WEAPON, "Greataxe     74     8       0"));
            items.add(Item.parse(ItemType.ARMOR,  "Leather      13     0       1"));
            items.add(Item.parse(ItemType.ARMOR,  "Chainmail    31     0       2"));
            items.add(Item.parse(ItemType.ARMOR,  "Splintmail   53     0       3"));
            items.add(Item.parse(ItemType.ARMOR,  "Bandedmail   75     0       4"));
            items.add(Item.parse(ItemType.ARMOR,  "Platemail   102     0       5"));
            items.add(Item.parse(ItemType.RING,   "Damage+1     25     1       0"));
            items.add(Item.parse(ItemType.RING,   "Damage+2     50     2       0"));
            items.add(Item.parse(ItemType.RING,   "Damage+3    100     3       0"));
            items.add(Item.parse(ItemType.RING,   "Defense+1    20     0       1"));
            items.add(Item.parse(ItemType.RING,   "Defense+2    40     0       2"));
            items.add(Item.parse(ItemType.RING,   "Defense+3    80     0       3"));
        }

        Set<Set<Item>> possibleItems() {
            Set<Set<Item>> result = new HashSet<>();
            for (Set<Item> weapons : possibleWeapons()) {
                for (Set<Item> armors : possibleArmor()) {
                    for (Set<Item> rings : possibleRings()) {
                        Set<Item> combined = new HashSet<>();
                        combined.addAll(weapons);
                        combined.addAll(armors);
                        combined.addAll(rings);
                        result.add(combined);
                    }
                }
            }
            return result;
        }

        Set<Set<Item>> possibleWeapons() {
            return itemsByType(ItemType.WEAPON).stream().map(Collections::singleton).collect(Collectors.toSet());
        }

        Set<Set<Item>> possibleArmor() {
            return Sets.addElement(itemsByType(ItemType.ARMOR).stream().map(Collections::singleton).collect(Collectors.toSet()), Collections.emptySet());
        }

        Set<Set<Item>> possibleRings() {
            Set<Item> rings = itemsByType(ItemType.RING);
            Set<Set<Item>> result = new HashSet<>();
            result.add(Collections.emptySet());
            result.addAll(rings.stream().map(Collections::singleton).collect(Collectors.toSet()));
            for (Item ring1 : rings) {
                for (Item ring2 : rings) {
                    if (!ring1.equals(ring2)) {
                        result.add(Set.of(ring1, ring2));
                    }
                }
            }
            return result;
        }

        Set<Item> itemsByType(ItemType type) {
            return items.stream().filter(i -> i.type == type).collect(Collectors.toSet());
        }

    }

    @Data
    static class Item {
        final ItemType type;
        final String description;
        final int cost;
        final int damage;
        final int armor;
        static Item parse(ItemType type, String line) {
            String[] parts = line.split(" +");
            return new Item(type, parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));
        }
    }

    enum ItemType {
        WEAPON,
        ARMOR,
        RING
    }
}
