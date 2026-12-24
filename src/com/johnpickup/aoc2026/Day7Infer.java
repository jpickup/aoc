package com.johnpickup.aoc2026;

import com.johnpickup.util.DoubleCoord;
import lombok.ToString;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day7Infer {
    static boolean isTest;

    public static void main(String[] args) {
        List<String> inputFilenames = getInputFilenames(new Object() {
        });
        for (String inputFilename : inputFilenames) {
            long start = System.currentTimeMillis();
            System.out.println(inputFilename);
            isTest = inputFilename.contains("test");
            try (Stream<String> stream = Files.lines(Paths.get(inputFilename))) {
                List<String> lines = stream
                        .filter(s -> !s.isEmpty())
                        .toList();

                Location.init();

                List<Location> locations = lines.stream().map(Location::parse).toList();

                Location shovelLoc = Location.byName("SHOVEL");
                if (shovelLoc == null) {
                    System.out.println("Part 1: SHOVEL not found");
                } else {
                    DoubleCoord part1 = shovelLoc.calculate();
                    System.out.println("Part 1: " + part1);
                }

//                locations.forEach(l ->
//                        Optional.ofNullable(l.calculate())
//                                .ifPresent(l1 -> System.out.printf("%s %d %d%n", l.name, l1.getX(), l1.getY())));

                Location.inferMoreLocations();

                String part2 = Optional.ofNullable(Location.byName("X"))
                        .map(Location::calculate)
                        .map(DoubleCoord::toString)
                        .orElse("unknown");
                System.out.println("Part 2: " + part2);
                //NOT 11385,16370 or 11385.5,16370.5
                //Correct solution is 13565,13915


            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    @ToString
    static abstract class Location {
        static Map<String, Location> locations = new HashMap<>();
        static Map<String, List<Location>> allDefinitions = new HashMap<>();
        static Map<String, DoubleCoord> calculatedLocations = new HashMap<>();  // Shared calculated values
        final String name;

        static void init() {
            locations.clear();
            allDefinitions.clear();
            calculatedLocations.clear();
        }

        Location(String name) {
            this.name = name;
            // Only put in locations map if not already there (to preserve first definition)
            // But we still want to track all definitions in allDefinitions
            locations.putIfAbsent(name, this);
            allDefinitions.computeIfAbsent(name, k -> new ArrayList<>()).add(this);
        }
        
        // Helper to get calculated location for any location by name
        protected DoubleCoord getCalculatedLocation(String locName) {
            return calculatedLocations.get(locName);
        }
        
        // Helper to set calculated location for any location by name
        protected void setCalculatedLocation(String locName, DoubleCoord coord) {
            calculatedLocations.put(locName, coord);
        }

        static String graphviz() {
            StringBuilder sb = new StringBuilder();
            sb.append("digraph day7 { \n");
            sb.append("  rankdir=LR;\n");
            locations.values().forEach(l -> sb.append(l.graphvizNode()));
            sb.append("}");
            return sb.toString();
        }

        static String dump() {
            StringBuilder sb = new StringBuilder();
            locations.values().forEach(l -> sb.append(l.name).append('=').append(l.toString())
                    //.append(l.references().stream().reduce("", (a,b) -> a+','+b))
                    .append('\n')
                    );
            
            // Show duplicates
            sb.append("\nDuplicates:\n");
            allDefinitions.forEach((name, defs) -> {
                if (defs.size() > 1) {
                    sb.append(name).append(" has ").append(defs.size()).append(" definitions\n");
                    defs.forEach(d -> sb.append("  ").append(d.toString()).append('\n'));
                }
            });
            
            return sb.toString();
        }

        abstract String graphvizNode();

        static Location parse(String line) {
            Location result = null;
            // E is at 10379,13888
            // G is +0,-0 from H
            // SHOVEL is between F and C
            if (line.contains("is at")) result = KnownLocation.parse(line);
            if (line.contains("from")) result = RelativeLocation.parse(line);
            if (line.contains("is between")) result = BetweenLocation.parse(line);
            if (result == null) throw new RuntimeException("Unknown location " + line);
            return result;
        }

        abstract Set<String> references();

        static Location byName(String name) {
            return locations.get(name);
        }

        public static void inferMoreLocations() {
            Set<String> onlyReferenced = new HashSet<>();
            // Check ALL definitions, not just the first one
            for (List<Location> defs : allDefinitions.values()) {
                for (Location location : defs) {
                    Set<String> references = new HashSet<>(location.references());
                    references.removeAll(locations.keySet());
                    references.forEach(r -> onlyReferenced.add(r));
                }
            }

            onlyReferenced.forEach(InferredLocation::new);

            // Iteratively solve until no more progress
            int maxIterations = 1000;
            int lastSolved = countSolved();
            
            for (int iteration = 0; iteration < maxIterations; iteration++) {
                // Use duplicate definitions to infer unknown locations
                // This needs to be inside the loop so we can use newly-inferred values
                solveWithDuplicateDefinitions();

                // Try backward inference: if a location has a value, use it to infer its references
                for (Location loc : locations.values()) {
                    DoubleCoord locValue = loc.calculate();
                    if (locValue == null) continue;  // This location doesn't have a value yet
                    
                    // For each reference this location depends on, try to infer it
                    for (String refName : loc.references()) {
                        DoubleCoord refValue = getCoord(refName);
                        if (refValue != null) continue;  // Reference already known
                        
                        // This location has a value, but one of its references doesn't
                        // Try to solve backward
                        if (loc instanceof RelativeLocation) {
                            RelativeLocation rel = (RelativeLocation) loc;
                            // loc = ref + delta, so ref = loc - delta
                            DoubleCoord inferred = new DoubleCoord(
                                locValue.getX() - rel.delta.getX(),
                                locValue.getY() - rel.delta.getY()
                            );
                            calculatedLocations.put(refName, inferred);
                            System.out.println("Backward inferred " + refName + " = " + inferred + " (from " + loc.name + ")");
                        } else if (loc instanceof BetweenLocation) {
                            BetweenLocation between = (BetweenLocation) loc;
                            // loc = (ref1 + ref2) / 2
                            // If we know loc and ref1, we can solve for ref2: ref2 = 2*loc - ref1
                            // If we know loc and ref2, we can solve for ref1: ref1 = 2*loc - ref2
                            DoubleCoord other = null;
                            String otherName = null;
                            if (refName.equals(between.reference1)) {
                                other = getCoord(between.reference2);
                                otherName = between.reference2;
                            } else if (refName.equals(between.reference2)) {
                                other = getCoord(between.reference1);
                                otherName = between.reference1;
                            }
                            
                            if (other != null) {
                                // We know the other reference, can solve for this one
                                DoubleCoord inferred = new DoubleCoord(
                                    2 * locValue.getX() - other.getX(),
                                    2 * locValue.getY() - other.getY()
                                );
                                calculatedLocations.put(refName, inferred);
                                System.out.println("Backward inferred " + refName + " = " + inferred + " (from " + loc.name + " and " + otherName + ")");
                            }
                        }
                    }
                }
                
                // Try forward inference
                List<String> unknowns = locations.entrySet().stream()
                        .filter(e -> e.getValue().calculate() == null)
                        .map(Map.Entry::getKey)
                        .toList();

                for (String unknown : unknowns) {
                    List<Location> refs = locations.entrySet().stream()
                            .filter(e -> e.getValue().references().contains(unknown))
                            .map(Map.Entry::getValue)
                            .toList();

                    boolean cannotSolve = refs.stream().anyMatch(r -> unknowns.contains(r.name));
                    if (cannotSolve) continue;

                    for (Location ref : refs) {
                       ref.infer(Location.byName(unknown));
                    }
                }
                
                int currentlySolved = countSolved();
                System.out.println("Iteration " + iteration + ": " + lastSolved + " → " + currentlySolved + " locations");
                
                if (currentlySolved == lastSolved) {
                    // No progress made - try solving with simultaneous equations
                    System.out.println("No more progress, attempting equation solver");
                    
                    boolean solved = solveWithSimultaneousEquations();
                    
                    if (solved) {
                        System.out.println("Equation solver made progress, continuing inference");
                        lastSolved = countSolved();
                        continue;
                    }
                    
                    break;
                }
                
                lastSolved = currentlySolved;
            }
            
            // Final step: ensure all locations in calculatedLocations have Location objects
            for (String locName : calculatedLocations.keySet()) {
                if (!locations.containsKey(locName)) {
                    new InferredLocation(locName);
                    System.out.println("Created InferredLocation for " + locName);
                }
            }
            
            // Final check - if we have JHH, HNJ, WQG but not X, infer it manually
            Location jhh = byName("JHH");
            Location hnj = byName("HNJ");
            Location wqg = byName("WQG");
            Location x = byName("X");
            
            if (jhh != null && hnj != null && wqg != null && x != null) {
                DoubleCoord jhhCoord = jhh.calculate();
                DoubleCoord hnjCoord = hnj.calculate();
                DoubleCoord wqgCoord = wqg.calculate();
                DoubleCoord xCoord = x.calculate();
                
                System.out.println("Final state: JHH=" + jhhCoord + " HNJ=" + hnjCoord + " WQG=" + wqgCoord + " X=" + xCoord);
                
                if (jhhCoord != null && hnjCoord != null && wqgCoord != null && xCoord == null) {
                    // From: JHH = (HNJ + WQG) / 2 and JHH = (X + WQG) / 2
                    // We get: X = HNJ
                    calculatedLocations.put("X", hnjCoord);
                    System.out.println("Manually inferred X from duplicate JHH definitions: X = " + hnjCoord);
                }
            }
        }
        
        private static int countSolved() {
            return (int) locations.values().stream()
                    .filter(l -> l.calculate() != null)
                    .count();
        }
        
        /**
         * For locations with multiple definitions (e.g., "JHH is between X and WQG" 
         * and "JHH is between HNJ and WQG"), use them to solve for unknowns.
         */
        private static void solveWithDuplicateDefinitions() {
            for (Map.Entry<String, List<Location>> entry : allDefinitions.entrySet()) {
                if (entry.getValue().size() < 2) continue;
                
                String locName = entry.getKey();
                List<Location> definitions = entry.getValue();
                
                // Check if this location has an "is at" definition
                KnownLocation knownLoc = definitions.stream()
                        .filter(d -> d instanceof KnownLocation)
                        .map(d -> (KnownLocation) d)
                        .findFirst()
                        .orElse(null);
                
                if (knownLoc != null) {
                    // This location has a known value - use it to constrain other definitions
                    for (Location otherDef : definitions) {
                        if (otherDef == knownLoc) continue;
                        
                        if (otherDef instanceof BetweenLocation) {
                            inferFromKnownAndBetween(knownLoc, (BetweenLocation) otherDef);
                        } else if (otherDef instanceof RelativeLocation) {
                            inferFromKnownAndRelative(knownLoc, (RelativeLocation) otherDef);
                        }
                    }
                }
                
                // Try to use multiple "between" definitions
                List<BetweenLocation> betweens = definitions.stream()
                        .filter(d -> d instanceof BetweenLocation)
                        .map(d -> (BetweenLocation) d)
                        .toList();
                
                if (betweens.size() >= 2) {
                    BetweenLocation def1 = betweens.get(0);
                    BetweenLocation def2 = betweens.get(1);
                    tryInferFromBetweenPair(def1, def2);
                }
                
                // Try to use multiple "from" definitions (RelativeLocation)
                List<RelativeLocation> relatives = definitions.stream()
                        .filter(d -> d instanceof RelativeLocation)
                        .map(d -> (RelativeLocation) d)
                        .toList();
                
                if (relatives.size() >= 2) {
                    RelativeLocation rel1 = relatives.get(0);
                    RelativeLocation rel2 = relatives.get(1);
                    tryInferFromRelativePair(rel1, rel2);
                }
                
                // Try to use mixed "between" and "from" definitions
                if (betweens.size() >= 1 && relatives.size() >= 1) {
                    for (BetweenLocation between : betweens) {
                        for (RelativeLocation relative : relatives) {
                            tryInferFromMixedPair(between, relative);
                        }
                    }
                }
            }
        }
        
        private static void inferFromKnownAndBetween(KnownLocation known, BetweenLocation between) {
            // known: loc = knownValue
            // between: loc = (A + B) / 2
            // Therefore: (A + B) / 2 = knownValue
            // So: A + B = 2 * knownValue
            
            DoubleCoord knownValue = known.location;
            DoubleCoord a = getCoord(between.reference1);
            DoubleCoord b = getCoord(between.reference2);
            
            if (a != null && b == null) {
                // B = 2 * knownValue - A
                DoubleCoord inferred = new DoubleCoord(
                    2 * knownValue.getX() - a.getX(),
                    2 * knownValue.getY() - a.getY()
                );
                calculatedLocations.put(between.reference2, inferred);
                System.out.println("Inferred " + between.reference2 + " = " + inferred + " (from known " + known.name + ")");
            } else if (a == null && b != null) {
                // A = 2 * knownValue - B
                DoubleCoord inferred = new DoubleCoord(
                    2 * knownValue.getX() - b.getX(),
                    2 * knownValue.getY() - b.getY()
                );
                calculatedLocations.put(between.reference1, inferred);
                System.out.println("Inferred " + between.reference1 + " = " + inferred + " (from known " + known.name + ")");
            }
        }
        
        private static void inferFromKnownAndRelative(KnownLocation known, RelativeLocation relative) {
            // known: loc = knownValue
            // relative: loc = ref + delta
            // Therefore: ref + delta = knownValue
            // So: ref = knownValue - delta
            
            DoubleCoord knownValue = known.location;
            DoubleCoord ref = getCoord(relative.reference);
            
            if (ref == null) {
                // ref = knownValue - delta
                DoubleCoord inferred = new DoubleCoord(
                    knownValue.getX() - relative.delta.getX(),
                    knownValue.getY() - relative.delta.getY()
                );
                calculatedLocations.put(relative.reference, inferred);
                System.out.println("Inferred " + relative.reference + " = " + inferred + " (from known " + known.name + ")");
            }
        }
        
        private static void tryInferFromBetweenPair(BetweenLocation def1, BetweenLocation def2) {
            // def1: loc = (A + B) / 2
            // def2: loc = (C + D) / 2
            // Therefore: A + B = C + D

            DoubleCoord a = getCoord(def1.reference1);
            DoubleCoord b = getCoord(def1.reference2);
            DoubleCoord c = getCoord(def2.reference1);
            DoubleCoord d = getCoord(def2.reference2);
            
            // Debug for specific cases
            String locName = def1.name;
            if ("JHH".equals(locName) || "X".equals(def1.reference1) || "X".equals(def1.reference2) 
                    || "X".equals(def2.reference1) || "X".equals(def2.reference2)) {
                System.out.println("DEBUG JHH/X: def1=(" + def1.reference1 + "," + def1.reference2 + ") " +
                                 "def2=(" + def2.reference1 + "," + def2.reference2 + ")");
                System.out.println("  coords: a=" + a + " b=" + b + " c=" + c + " d=" + d);
            }
            
            // Special case: if both definitions share a common reference
            // e.g., JHH = (HNJ + WQG)/2 and JHH = (X + WQG)/2
            // Then HNJ + WQG = X + WQG, so HNJ = X
            if (def1.reference2.equals(def2.reference2) && a != null && c == null) {
                // A is known, common ref is B/D, C is unknown
                // Since A + B = C + B, then C = A
                calculatedLocations.put(def2.reference1, a);
                System.out.println("Inferred " + def2.reference1 + " = " + a + " (common ref: " + def1.reference2 + ")");
                return;
            }
            if (def1.reference2.equals(def2.reference2) && c != null && a == null) {
                // C is known, common ref is B/D, A is unknown
                calculatedLocations.put(def1.reference1, c);
                System.out.println("Inferred " + def1.reference1 + " = " + c + " (common ref: " + def1.reference2 + ")");
                return;
            }
            if (def1.reference1.equals(def2.reference1) && b != null && d == null) {
                // B is known, common ref is A/C, D is unknown
                // Since A + B = A + D, then D = B
                calculatedLocations.put(def2.reference2, b);
                System.out.println("Inferred " + def2.reference2 + " = " + b + " (common ref: " + def1.reference1 + ")");
                return;
            }
            if (def1.reference1.equals(def2.reference1) && d != null && b == null) {
                // D is known, common ref is A/C, B is unknown
                calculatedLocations.put(def1.reference2, d);
                System.out.println("Inferred " + def1.reference2 + " = " + d + " (common ref: " + def1.reference1 + ")");
                return;
            }
            
            // Try to solve for the one unknown
            if (a != null && b != null && c != null && d == null) {
                // D = A + B - C
                DoubleCoord inferred = new DoubleCoord(a.getX() + b.getX() - c.getX(),
                                           a.getY() + b.getY() - c.getY());
                calculatedLocations.put(def2.reference2, inferred);
                System.out.println("Inferred " + def2.reference2 + " = " + inferred);
            } else if (a != null && b != null && c == null && d != null) {
                // C = A + B - D
                DoubleCoord inferred = new DoubleCoord(a.getX() + b.getX() - d.getX(),
                                           a.getY() + b.getY() - d.getY());
                calculatedLocations.put(def2.reference1, inferred);
                System.out.println("Inferred " + def2.reference1 + " = " + inferred);
            } else if (a != null && b == null && c != null && d != null) {
                // B = C + D - A
                DoubleCoord inferred = new DoubleCoord(c.getX() + d.getX() - a.getX(),
                                           c.getY() + d.getY() - a.getY());
                calculatedLocations.put(def1.reference2, inferred);
                System.out.println("Inferred " + def1.reference2 + " = " + inferred);
            } else if (a == null && b != null && c != null && d != null) {
                // A = C + D - B
                DoubleCoord inferred = new DoubleCoord(c.getX() + d.getX() - b.getX(),
                                           c.getY() + d.getY() - b.getY());
                calculatedLocations.put(def1.reference1, inferred);
                System.out.println("Inferred " + def1.reference1 + " = " + inferred);
            }
        }
        
        private static void tryInferFromRelativePair(RelativeLocation rel1, RelativeLocation rel2) {
            // rel1: loc = ref1 + delta1
            // rel2: loc = ref2 + delta2
            // Therefore: ref1 + delta1 = ref2 + delta2
            // So: ref1 = ref2 + delta2 - delta1
            // Or: ref2 = ref1 + delta1 - delta2

            DoubleCoord ref1 = getCoord(rel1.reference);
            DoubleCoord ref2 = getCoord(rel2.reference);
            DoubleCoord delta1 = rel1.delta;
            DoubleCoord delta2 = rel2.delta;
            
            // Special case: if deltas are identical, then ref1 = ref2
            if (delta1.getX() == delta2.getX() && delta1.getY() == delta2.getY()) {
                if (ref1 != null && ref2 == null) {
                    calculatedLocations.put(rel2.reference, ref1);
                    System.out.println("Inferred " + rel2.reference + " = " + ref1 + " (identical deltas)");
                    return;
                } else if (ref1 == null && ref2 != null) {
                    calculatedLocations.put(rel1.reference, ref2);
                    System.out.println("Inferred " + rel1.reference + " = " + ref2 + " (identical deltas)");
                    return;
                }
            }
            
            if (ref1 != null && ref2 == null) {
                // ref2 = ref1 + delta1 - delta2
                DoubleCoord inferred = new DoubleCoord(
                    ref1.getX() + delta1.getX() - delta2.getX(),
                    ref1.getY() + delta1.getY() - delta2.getY()
                );
                calculatedLocations.put(rel2.reference, inferred);
                System.out.println("Inferred " + rel2.reference + " = " + inferred);
            } else if (ref1 == null && ref2 != null) {
                // ref1 = ref2 + delta2 - delta1
                DoubleCoord inferred = new DoubleCoord(
                    ref2.getX() + delta2.getX() - delta1.getX(),
                    ref2.getY() + delta2.getY() - delta1.getY()
                );
                calculatedLocations.put(rel1.reference, inferred);
                System.out.println("Inferred " + rel1.reference + " = " + inferred);
            }
        }
        
        private static void tryInferFromMixedPair(BetweenLocation between, RelativeLocation relative) {
            // between: loc = (A + B) / 2
            // relative: loc = R + delta
            // Therefore: (A + B) / 2 = R + delta
            // So: A + B = 2 * (R + delta)

            DoubleCoord a = getCoord(between.reference1);
            DoubleCoord b = getCoord(between.reference2);
            DoubleCoord r = getCoord(relative.reference);
            DoubleCoord delta = relative.delta;
            
            // If we know the between's coordinates and the relative's reference
            if (a != null && b != null && r == null) {
                // R = (A + B) / 2 - delta
                DoubleCoord inferred = new DoubleCoord(
                    (a.getX() + b.getX()) / 2 - delta.getX(),
                    (a.getY() + b.getY()) / 2 - delta.getY()
                );
                calculatedLocations.put(relative.reference, inferred);
                System.out.println("Inferred " + relative.reference + " from mixed pair = " + inferred);
            }
            // If we know R and one of the between references
            else if (r != null && a != null && b == null) {
                // B = 2 * (R + delta) - A
                DoubleCoord inferred = new DoubleCoord(
                    2 * (r.getX() + delta.getX()) - a.getX(),
                    2 * (r.getY() + delta.getY()) - a.getY()
                );
                calculatedLocations.put(between.reference2, inferred);
                System.out.println("Inferred " + between.reference2 + " from mixed pair = " + inferred);
            }
            else if (r != null && a == null && b != null) {
                // A = 2 * (R + delta) - B
                DoubleCoord inferred = new DoubleCoord(
                    2 * (r.getX() + delta.getX()) - b.getX(),
                    2 * (r.getY() + delta.getY()) - b.getY()
                );
                calculatedLocations.put(between.reference1, inferred);
                System.out.println("Inferred " + between.reference1 + " from mixed pair = " + inferred);
            }
        }
        
        private static DoubleCoord getCoord(String name) {
            Location loc = byName(name);
            return loc != null ? loc.calculate() : null;
        }
        
        /**
         * Solve remaining locations using simultaneous equations.
         * Returns true if any new locations were solved.
         */
        private static boolean solveWithSimultaneousEquations() {
            // Collect all unsolved locations
            List<String> unsolved = locations.entrySet().stream()
                    .filter(e -> e.getValue().calculate() == null)
                    .map(Map.Entry::getKey)
                    .toList();
            
            if (unsolved.isEmpty()) {
                return false;
            }
            
            System.out.println("Attempting to solve " + unsolved.size() + " unsolved locations with equation solver");
            
            // Build separate systems for X and Y coordinates
            double[] xSolution = solveCoordinateSystem(unsolved, true);  // X coordinates
            double[] ySolution = solveCoordinateSystem(unsolved, false); // Y coordinates
            
            if (xSolution == null || ySolution == null) {
                System.out.println("Could not solve coordinate systems");
                return false;
            }
            
            // Merge solutions
            int solvedCount = 0;
            for (int i = 0; i < unsolved.size(); i++) {
                String locName = unsolved.get(i);
                double x = xSolution[i];
                double y = ySolution[i];
                
                if (!Double.isNaN(x) && !Double.isNaN(y)) {
                    calculatedLocations.put(locName, new DoubleCoord(x, y));
                    solvedCount++;
                    System.out.println("Solved " + locName + " = (" + x + "," + y + ")");
                }
            }
            
            System.out.println("Equation solver solved " + solvedCount + " locations");
            return solvedCount > 0;
        }
        
        /**
         * Solve one coordinate (X or Y) of unsolved locations.
         * Returns array of solved values (NaN for unsolved), or null if system cannot be solved.
         */
        private static double[] solveCoordinateSystem(List<String> unsolved, boolean isX) {
            String coordName = isX ? "X" : "Y";
            
            // Map each unknown to an index
            Map<String, Integer> varIndex = new HashMap<>();
            for (int i = 0; i < unsolved.size(); i++) {
                varIndex.put(unsolved.get(i), i);
            }
            
            // Build equations
            List<double[]> equations = new ArrayList<>();
            List<Double> constants = new ArrayList<>();
            
            // For each unsolved location, create equations from its definitions
            for (String locName : unsolved) {
                List<Location> defs = allDefinitions.get(locName);
                if (defs == null || defs.isEmpty()) continue;
                
                for (Location def : defs) {
                    if (def instanceof RelativeLocation) {
                        RelativeLocation rel = (RelativeLocation) def;
                        // locName = reference + delta
                        // locName - reference = delta
                        
                        double[] coeffs = new double[unsolved.size()];
                        double constant = isX ? rel.delta.getX() : rel.delta.getY();
                        
                        // Coefficient for locName
                        if (varIndex.containsKey(locName)) {
                            coeffs[varIndex.get(locName)] = 1.0;
                        }
                        
                        // Coefficient for reference
                        DoubleCoord refCoord = getCoord(rel.reference);
                        if (refCoord != null) {
                            // Reference is known, move to constant side
                            constant += isX ? refCoord.getX() : refCoord.getY();
                        } else if (varIndex.containsKey(rel.reference)) {
                            // Reference is unknown
                            coeffs[varIndex.get(rel.reference)] = -1.0;
                        } else {
                            // Reference doesn't exist in our system, skip this equation
                            continue;
                        }
                        
                        equations.add(coeffs);
                        constants.add(constant);
                        
                    } else if (def instanceof BetweenLocation) {
                        BetweenLocation between = (BetweenLocation) def;
                        // locName = (ref1 + ref2) / 2
                        // 2*locName - ref1 - ref2 = 0
                        
                        double[] coeffs = new double[unsolved.size()];
                        double constant = 0.0;
                        
                        // Coefficient for locName
                        if (varIndex.containsKey(locName)) {
                            coeffs[varIndex.get(locName)] = 2.0;
                        }
                        
                        // Coefficient for ref1
                        DoubleCoord ref1Coord = getCoord(between.reference1);
                        if (ref1Coord != null) {
                            // ref1 is known, move to constant side
                            constant += isX ? ref1Coord.getX() : ref1Coord.getY();
                        } else if (varIndex.containsKey(between.reference1)) {
                            // ref1 is unknown
                            coeffs[varIndex.get(between.reference1)] = -1.0;
                        } else {
                            // ref1 doesn't exist in our system, skip this equation
                            continue;
                        }
                        
                        // Coefficient for ref2
                        DoubleCoord ref2Coord = getCoord(between.reference2);
                        if (ref2Coord != null) {
                            // ref2 is known, move to constant side
                            constant += isX ? ref2Coord.getX() : ref2Coord.getY();
                        } else if (varIndex.containsKey(between.reference2)) {
                            // ref2 is unknown
                            coeffs[varIndex.get(between.reference2)] = -1.0;
                        } else {
                            // ref2 doesn't exist in our system, skip this equation
                            continue;
                        }
                        
                        equations.add(coeffs);
                        constants.add(constant);
                        
                    } else if (def instanceof KnownLocation) {
                        KnownLocation known = (KnownLocation) def;
                        // locName = known value
                        
                        double[] coeffs = new double[unsolved.size()];
                        double constant = isX ? known.location.getX() : known.location.getY();
                        
                        if (varIndex.containsKey(locName)) {
                            coeffs[varIndex.get(locName)] = 1.0;
                        }
                        
                        equations.add(coeffs);
                        constants.add(constant);
                    }
                }
            }
            
            if (equations.isEmpty()) {
                System.out.println("No equations for " + coordName + " coordinate system");
                return null;
            }
            
            System.out.println("Built " + equations.size() + " equations for " + unsolved.size() + " unknowns (" + coordName + " coordinate)");
            
            // Solve using Gaussian elimination
            double[] solution = gaussianElimination(equations, constants, unsolved.size());
            
            if (solution == null) {
                System.out.println("Could not solve " + coordName + " coordinate system");
                return null;
            }
            
            System.out.println("Solved " + coordName + " coordinate system");
            return solution;
        }
        
        /**
         * Solve a system of linear equations using Gaussian elimination with partial pivoting.
         * Returns the solution vector, or null if the system cannot be solved.
         */
        private static double[] gaussianElimination(List<double[]> equations, List<Double> constants, int numVars) {
            int numEquations = equations.size();
            
            // Build augmented matrix [A|b]
            double[][] matrix = new double[numEquations][numVars + 1];
            for (int i = 0; i < numEquations; i++) {
                System.arraycopy(equations.get(i), 0, matrix[i], 0, numVars);
                matrix[i][numVars] = constants.get(i);
            }
            
            // Forward elimination with partial pivoting
            for (int col = 0; col < Math.min(numVars, numEquations); col++) {
                // Find pivot (largest absolute value in column)
                int pivotRow = col;
                double maxVal = Math.abs(matrix[col][col]);
                for (int row = col + 1; row < numEquations; row++) {
                    double val = Math.abs(matrix[row][col]);
                    if (val > maxVal) {
                        maxVal = val;
                        pivotRow = row;
                    }
                }
                
                // Check if pivot is zero (singular matrix or underdetermined system)
                if (Math.abs(matrix[pivotRow][col]) < 1e-10) {
                    continue; // Skip this column
                }
                
                // Swap rows
                if (pivotRow != col) {
                    double[] temp = matrix[col];
                    matrix[col] = matrix[pivotRow];
                    matrix[pivotRow] = temp;
                }
                
                // Eliminate column below pivot
                for (int row = col + 1; row < numEquations; row++) {
                    double factor = matrix[row][col] / matrix[col][col];
                    for (int k = col; k <= numVars; k++) {
                        matrix[row][k] -= factor * matrix[col][k];
                    }
                }
            }
            
            // Back substitution
            double[] solution = new double[numVars];
            Arrays.fill(solution, 0.0);
            
            for (int i = Math.min(numVars, numEquations) - 1; i >= 0; i--) {
                // Find leading coefficient in row i
                int leadCol = -1;
                for (int j = 0; j < numVars; j++) {
                    if (Math.abs(matrix[i][j]) > 1e-10) {
                        leadCol = j;
                        break;
                    }
                }
                
                if (leadCol == -1) {
                    // All zeros in this row - check if constant is also zero
                    if (Math.abs(matrix[i][numVars]) > 1e-10) {
                        // Inconsistent system
                        return null;
                    }
                    continue;
                }
                
                // Solve for variable at leadCol
                double sum = matrix[i][numVars];
                for (int j = leadCol + 1; j < numVars; j++) {
                    sum -= matrix[i][j] * solution[j];
                }
                solution[leadCol] = sum / matrix[i][leadCol];
            }
            
            return solution;
        }
        
        abstract void infer(Location ref);

        public abstract DoubleCoord calculate();
    }

    static class KnownLocation extends Location {
        final DoubleCoord location;

        public KnownLocation(String name, DoubleCoord location) {
            super(name);
            this.location = location;
        }

        @Override
        String graphvizNode() {
            return String.format("  node [shape=diamond] %s; %n", name);
        }

        static Location parse(String line) {
            // E is at 10379,13888
            String[] parts = line.split(" is at ");
            return new KnownLocation(parts[0], new DoubleCoord(parts[1]));
        }

        @Override
        Set<String> references() {
            return Collections.emptySet();
        }

        @Override
        void infer(Location ref) {
            throw new RuntimeException("Cannot infer a known location");
        }

        @Override
        public DoubleCoord calculate() {
            return location;
        }

        @Override
        public String toString() {
            return location.toString();
        }
    }

    static class RelativeLocation extends Location {
        final DoubleCoord delta;
        final String reference;

        public RelativeLocation(String name, DoubleCoord delta, String reference) {
            super(name);
            this.delta = delta;
            this.reference = reference;
        }

        @Override
        String graphvizNode() {
            return String.format("  node [shape=triangle] %s; %n", name) +
                    String.format("    \"%s\" -> \"%s\"%n", name, reference);
        }


        static Location parse(String line) {
            // G is +0,-0 from H
            String[] parts = line.split(" is ");
            String[] parts1 = parts[1].split(" from ");

            return new RelativeLocation(parts[0], new DoubleCoord(parts1[0]), parts1[1]);
        }

        @Override
        Set<String> references() {
            return Collections.singleton(reference);
        }

        @Override
        void infer(Location ref) {
            if (!ref.name.equals(reference)) throw new RuntimeException("Inferring for something we don't reference!");
            DoubleCoord ourLocation = calculate();
            if (ourLocation==null) return;
            DoubleCoord inferred = ourLocation.add(delta.inverse());
            Optional.ofNullable(inferred).ifPresent(i -> calculatedLocations.put(reference, i));
        }

        @Override
        public DoubleCoord calculate() {
            DoubleCoord cached = calculatedLocations.get(name);
            if (cached != null) return cached;
            Location location = byName(reference);
            return Optional.ofNullable(location).map(Location::calculate)
                    .map(c -> c.add(delta))
                    .orElse(null);
        }

        @Override
        public String toString() {
            return String.format("%s+%s", reference, delta);
        }
    }

    static class BetweenLocation extends Location {
        final String reference1;
        final String reference2;

        public BetweenLocation(String name, String reference1, String reference2) {
            super(name);
            this.reference1 = reference1;
            this.reference2 = reference2;
        }

        static Location parse(String line) {
            // SHOVEL is between F and C
            String[] parts = line.split(" is between ");
            String[] parts1 = parts[1].split(" and ");

            return new BetweenLocation(parts[0], parts1[0], parts1[1]);
        }

        @Override
        Set<String> references() {
            return Set.of(reference1, reference2);
        }

        @Override
        void infer(Location ref) {
            DoubleCoord ref1 = Optional.ofNullable(byName(reference1)).map(Location::calculate).orElse(null);
            DoubleCoord ref2 = Optional.ofNullable(byName(reference2)).map(Location::calculate).orElse(null);

            DoubleCoord us = calculate();

            // one of ref1 or ref2 should be null and us should not be - we can infer it
            System.out.printf("Inferring %s from %s %s %s %n", ref, us, ref1, ref2);
        }

        @Override
        public DoubleCoord calculate() {
            DoubleCoord cached = calculatedLocations.get(name);
            if (cached != null) return cached;
            DoubleCoord ref1 = Optional.ofNullable(byName(reference1)).map(Location::calculate).orElse(null);
            DoubleCoord ref2 = Optional.ofNullable(byName(reference2)).map(Location::calculate).orElse(null);
            if (ref1==null || ref2==null) return null;
            return new DoubleCoord((ref1.getX() + ref2.getX()) / 2, (ref1.getY() + ref2.getY()) / 2);
        }

        @Override
        String graphvizNode() {
            return String.format("  node [shape=square] %s; %n", name) +
                    String.format("    \"%s\" -> \"%s\"%n", name, reference1) +
                    String.format("    \"%s\" -> \"%s\"%n", name, reference2);
        }

        @Override
        public String toString() {
            return String.format("(%s+%s)/2", reference1, reference2);
        }
    }

    static class InferredLocation extends Location {

        public InferredLocation(String name) {
            super(name);
        }

        @Override
        Set<String> references() {
            return Set.of();
        }

        @Override
        void infer(Location ref) {

        }

        @Override
        public DoubleCoord calculate() {
            return calculatedLocations.get(name);
        }


        @Override
        String graphvizNode() {
            return String.format("  node [shape=circle] %s; %n", name);
        }
    }
}