package com.johnpickup.aoc2015;

import com.johnpickup.util.Pair;
import com.johnpickup.util.Sets;
import com.johnpickup.util.Triple;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day24 {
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

                Sleigh sleigh = new Sleigh(lines);

                System.out.println("Part 1: " + sleigh.solve(3));
                System.out.println("Part 2: " + sleigh.solve(4));

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static class Sleigh {
        final Set<Integer> packages;
        Sleigh(List<String> lines) {
            packages = lines.stream().map(Integer::parseInt).collect(Collectors.toSet());
        }

        public long solve(int numberOfGroups) {
            // get all ways of grouping the packages into N groups
            Set<Triple<Set<Integer>, Set<Integer>, Set<Integer>>> groupings = findGroupings(packages, numberOfGroups);

            Integer smallestFirstGroupSize = groupings.stream().map(g -> g.getValue1().size()).min(Integer::compareTo).orElseThrow();
            return groupings.stream()
                    .filter(t -> t.getValue1().size() == smallestFirstGroupSize)
                    .map(Triple::getValue1)
                    .map(this::quantumEntanglement)
                    .min(Long::compareTo)
                    .orElseThrow();
        }

        private long quantumEntanglement(Set<Integer> integers) {
            return integers.stream().map(i -> (long)i).reduce(1L, (a,b) -> a*b);
        }

        /**
         * return every triple of three sets where the total value in each is the same
         */
        private Set<Triple<Set<Integer>, Set<Integer>, Set<Integer>>> findGroupings(Set<Integer> packages, int numberOfGroups) {
            int total = packages.stream().reduce(0, Integer::sum);
            int setTotal = total / numberOfGroups;       // each set must add up to this if they all have the same combined value

            Set<Set<Integer>> groupOnes = findGroup1SubsetsWithTotal(packages, setTotal);

//            Set<Triple<Set<Integer>, Set<Integer>, Set<Integer>>> result = new HashSet<>();
//            for (Set<Integer> subset : groupOnes) {
//                Set<Pair<Set<Integer>, Set<Integer>>> otherTwoGroups = findOtherTwoGroups(subset, packages);
//                for (Pair<Set<Integer>, Set<Integer>> otherTwoGroup : otherTwoGroups) {
//                    Triple<Set<Integer>, Set<Integer>, Set<Integer>> threeGroup = new Triple<>(subset, otherTwoGroup.getValue1(), otherTwoGroup.getValue2());
//                    result.add(threeGroup);
//                }
//            }
            // the other two sets don't actually matter, or at least you get the correct answer if you don't even both looking to see if they can be constructed
            // from the remaining elements
            return groupOnes.stream().map(g -> new Triple<>(g, g, g)).collect(Collectors.toSet());

//            for (Set<Integer> s1 : subsets) {
//                for (Set<Integer> s2 : subsets) {
//                    for (Set<Integer> s3 : subsets) {
//                        if (unionIsComplete(s1, s2, s3, packages)) {
//                            result.add(new Triple<>(s1, s2, s3));
//                        }
//                    }
//                }
//            }
//            return result;
        }

        private Set<Pair<Set<Integer>, Set<Integer>>> findOtherTwoGroups(Set<Integer> groupOne, Set<Integer> packages) {
            Set<Integer> remaining = new HashSet<>(packages);
            remaining.removeAll(groupOne);
            return null;
        }

        private boolean unionIsComplete(Set<Integer> s1, Set<Integer> s2, Set<Integer> s3, Set<Integer> target) {
            Set<Integer> combined = new HashSet<>(s1);
            combined.addAll(s2);
            combined.addAll(s3);
            return combined.equals(target);
        }

        private Set<Set<Integer>> findGroup1SubsetsWithTotal(Set<Integer> packages, int total) {
            // every package must be in one of three different sets, so we need all ways of partitioning the packages into three groups, not every subset
            int minSetSize =2;// Math.floorDiv(largest, 3);

            Set<Set<Integer>> group1Sets = Collections.emptySet();
            while (group1Sets.isEmpty())
                group1Sets = findSizedSubsetWithTotal(packages, total, minSetSize++);

            Integer smallestFirstGroupSize = group1Sets.stream().map(Set::size).min(Integer::compareTo).orElseThrow();
            long qe = group1Sets.stream()
                    .filter(g -> g.size() == smallestFirstGroupSize)
                    .map(this::quantumEntanglement)
                    .min(Long::compareTo)
                    .orElseThrow();

            return group1Sets;
        }

        private Set<Set<Integer>> findSizedSubsetWithTotal(Set<Integer> packages, int total, int size) {
            Set<Set<Integer>> inProgress = new HashSet<>(seedSets(packages, size));
            Set<Set<Integer>> result = new HashSet<>();
            int iterations = 0;
            for (int i : packages) {
                Set<Set<Integer>> next = new HashSet<>();
                for (Set<Integer> p : inProgress) {
                    iterations++;
                    if (p.contains(i)) continue;            // don't add the same
                    Set<Integer> with = new HashSet<>(p);
                    with.add(i);
                    int withTotal = with.stream().reduce(0, Integer::sum);
                    if (withTotal < total && with.size() < size) next.add(with);
                    if (withTotal == total) result.add(with);
                }
                inProgress.addAll(next);
            }
            //System.out.printf("%d -> %d%n", packages.size(), iterations);
            return result;
        }

// TOO SLOW
//        private Set<Set<Integer>> findSubsetsWithTotal(Set<Integer> packages, int total) {
//            Set<Set<Integer>> result = new HashSet<>();
//            List<Integer> packageList = new ArrayList<>(packages);
//
//            System.out.println("State size " + Math.powExact(2, packages.size()));
//            for (int i=1; i < Math.powExact(2, packages.size())-1; i++) {
//                Set<Integer> potential = new HashSet<>();
//                for (int j = 0; j < packages.size(); j++) {
//                    if ((i & Math.powExact(2, j)) != 0) {
//                        potential.add(packageList.get(j));
//                    }
//                }
//                if (potential.stream().reduce(0, Integer::sum) == total) result.add(potential);
//            }
//            return result;
//        }

// Also too slow!
//        private Set<Set<Integer>> findSubsetsWithTotal(Set<Integer> packages, int total) {
//            int largest = packages.stream().max(Integer::compareTo).orElseThrow();
//            int minSetSize = total / largest + 1;
//            int maxSetSize = minSetSize * 3;
//
//            Set<Set<Integer>> inProgress = new HashSet<>(seedSets(packages, minSetSize));
//            Set<Set<Integer>> result = new HashSet<>();
//            int iterations = 0;
//            for (int i : packages) {
//                Set<Set<Integer>> next = new HashSet<>();
//                for (Set<Integer> p : inProgress) {
//                    iterations++;
//                    if (p.contains(i)) continue;            // don't add the same
//                    Set<Integer> with = new HashSet<>(p);
//                    with.add(i);
//                    int withTotal = with.stream().reduce(0, Integer::sum);
//                    if (withTotal < total && with.size() < maxSetSize) next.add(with);
//                    if (withTotal == total) result.add(with);
//                }
//                inProgress.addAll(next);
//            }
//            System.out.printf("%d -> %d%n", packages.size(), iterations);
//            return result;
//        }
//
        // seed with sets of min size
        private Set<Set<Integer>> seedSets(Set<Integer> packages, int minSetSize) {
            Set<Set<Integer>> result = new HashSet<>();
            result.add(Collections.emptySet());

            for (int i = 0; i < minSetSize; i++) {
                Set<Set<Integer>> next = new HashSet<>();
                for (int p : packages) {
                    for (Set<Integer> partial : result) {
                        next.add(Sets.addElement(partial, p));
                    }
                }
                result = next;
            }
            return result;
        }
    }
}
