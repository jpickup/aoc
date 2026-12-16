package com.johnpickup.aoc2026;

import com.johnpickup.util.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day12 {
    static boolean isTest;
    public static void main(String[] args) {
        List<String> inputFilenames = getInputFilenames(new Object(){});
        for (String inputFilename : inputFilenames) {
            long start = System.currentTimeMillis();
            System.out.println(inputFilename);
            isTest = inputFilename.contains("test");
            try (Stream<String> stream = Files.lines(Paths.get(inputFilename))) {
                List<String> lines = stream
                        .toList();

                Workshop workshop = new Workshop(lines);
                Room.init();
                System.out.println("Part 1 (single) : " + workshop.solve(1));
                System.out.println("Part 1 (full)   : " + workshop.solve(9));
            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    static class Workshop {
        final Map<Character, RoomData> roomDataByName;
        Workshop(List<String> lines) {
            roomDataByName = new HashMap<>();
            List<String> block = new ArrayList<>();
            for (String line : lines) {
                if (line.startsWith("Room")) {
                    if (!block.isEmpty()) {
                        RoomData roomData = new RoomData(block);
                        roomDataByName.put(roomData.name, roomData);
                    }
                    block.clear();
                }
                block.add(line);
            }
            if (!block.isEmpty()) {
                RoomData roomData = new RoomData(block);
                roomDataByName.put(roomData.name, roomData);
            }
        }

        @Override
        public String toString() {
            return roomDataByName.values().stream().map(RoomData::toString).reduce("", (a, b) -> a + "\n" + b);
        }

        public long solve(int recursiveLevel) {
            Room topRoom = Room.build(Coord.ORIGIN, 'T', roomDataByName, recursiveLevel);
            return topRoom.solveFor(Side.LEFT, Side.RIGHT).steps;
        }
    }

    interface Room {
        Map<Pair<Character, Integer>, Room> roomLevelCache = new HashMap<>();
        static Room build(Coord c, Character name, Map<Character, RoomData> roomDataByName, int recursiveLevel) {
            Pair<Character, Integer> cacheKey = new Pair<>(name, recursiveLevel);
            if (!roomLevelCache.containsKey(cacheKey)) {
                RoomData roomData = roomDataByName.get(name);
                if (recursiveLevel == 0) {
                    roomLevelCache.put(cacheKey, new MundaneRoom(roomData));
                } else {
                    roomLevelCache.put(cacheKey, new RecursiveRoom(roomData, roomDataByName, recursiveLevel));
                }
            }
            return roomLevelCache.get(cacheKey);
        }

        static void init() {
            roomLevelCache.clear();
        }

        Solution solveFor(Side in, Side out);
    }

    @RequiredArgsConstructor
    static class RecursiveRoom implements Room {
        final RoomData room;
        final Map<Character, RoomData> roomDataByName;
        final int recursiveLevel;
        Map<Pair<Side, Side>, Solution> cache = new HashMap<>();
        SparseGrid<Room> grid = null;

        void initGrid() {
            if (recursiveLevel == 0) throw new RuntimeException("Should not have a recursive room at this level " + recursiveLevel);

            grid = new SparseGrid<>();

            room.recursive.allCells().forEach(c -> {
                //Coord realCoord = localToReal(c);
                grid.setCell(c,
                        Room.build(c, room.recursive.getCell(c), roomDataByName, recursiveLevel - 1));
            });
        }

        @Override
        public Solution solveFor(Side in, Side out) {
            Pair<Side, Side> key = new Pair<>(in, out);
            if (!cache.containsKey(key)) {
                //System.out.printf("Solving %s:%d from %s-->%s%n", room.name, recursiveLevel, in, out);
                if (grid == null) initGrid();
                RecursiveState inState = new RecursiveState(room.doors.get(in), in);
                RecursiveState outState = new RecursiveState(room.doors.get(out), out);
                RecursiveRoomSolver recursiveRoomSolver = new RecursiveRoomSolver(grid, inState, outState, roomDataByName);
                long cost = Long.MAX_VALUE;
                try {
                    cost = recursiveRoomSolver.lowestCost();
                } catch (RuntimeException ex) {
                    // NOOP
                }
                Solution inOutSolution = new Solution(in, out, cost);
                cache.put(new Pair<>(in, out), inOutSolution);
                Solution outInSolution = new Solution(out, in, cost);
                cache.put(new Pair<>(out, in), outInSolution);
                //System.out.printf("Solved %s:%d from %s-->%s = %d%n", room.name, recursiveLevel, in, out, cost);
            }
            return cache.get(key);
        }
    }

    @Data
    static class RecursiveState {
        final Coord coord;
        final Side side;
    }

    @RequiredArgsConstructor
    static class RecursiveRoomSolver extends Dijkstra<RecursiveState> {
        final SparseGrid<Room> grid;
        final RecursiveState start;
        final RecursiveState end;
        final Map<Character, RoomData> roomDataByName;
        Map<Pair<RecursiveState, RecursiveState>, Long> costCache = new HashMap<>();

        @Override
        protected Set<RecursiveState> allStates() {
            Set<RecursiveState> result = new HashSet<>();
            Set<Coord> coords = grid.allCells().collect(Collectors.toSet());
            for (Coord coord : coords) {
                for (Side side : Side.ALL_SIDES) {
                    result.add(new RecursiveState(coord, side));
                }
            }
            return result;
        }

        @Override
        protected RecursiveState initialState() {
            return start;
        }

        @Override
        protected RecursiveState targetState() {
            return end;
        }

        @Override
        protected long calculateCost(RecursiveState fromState, RecursiveState toState) {
            if (!costCache.containsKey(new Pair<>(fromState, toState))) {
                boolean sameCell = toState.coord.equals(fromState.coord);
                boolean adjacentCell = toState.coord.isAdjacentTo4(fromState.coord) && toState.side.isOpposite(fromState.side);
                Long cost = null;
                if (sameCell) {
                    Room room = grid.getCell(fromState.coord);
                    Solution solution = room.solveFor(fromState.side, toState.side);
                    cost = Optional.ofNullable(solution).map(s -> s.steps).orElse(null);
                } else if (adjacentCell) {
                    cost = 1L;
                }
                costCache.put(new Pair<>(fromState, toState), cost);
                costCache.put(new Pair<>(toState, fromState), cost);
            }
            return Optional.ofNullable(costCache.get(new Pair<>(fromState, toState))).orElse(Long.MAX_VALUE);
        }

        @Override
        protected boolean statesAreConnected(RecursiveState toState, RecursiveState fromState) {
            boolean sameCell = toState.coord.equals(fromState.coord) && calculateCost(fromState, toState) != Long.MAX_VALUE;

            boolean adjacentCell = toState.side.isOpposite(fromState.side) &&
                    switch (fromState.side) {
                        case TOP -> toState.coord.equals(fromState.coord.north());
                        case BOTTOM -> toState.coord.equals(fromState.coord.south());
                        case LEFT -> toState.coord.equals(fromState.coord.west());
                        case RIGHT -> toState.coord.equals(fromState.coord.east());
                    };

            return sameCell || adjacentCell;
        }

        @Override
        protected boolean findAllRoutes() {
            return false;
        }
    }

    @RequiredArgsConstructor
    static class MundaneRoom implements Room {
        final RoomData room;

        @Override
        public Solution solveFor(Side in, Side out) {
            long steps = room.shortestRoutes.getOrDefault(new Pair<>(in, out), Long.MAX_VALUE);
            return new Solution(in, out, steps);
        }
    }

    @Data
    static class Solution {
        final Side from;
        final Side to;
        final long steps;
    }

    enum Side {
        TOP,
        BOTTOM,
        LEFT,
        RIGHT;

        static final List<Side> ALL_SIDES = List.of(LEFT, TOP, RIGHT, BOTTOM);

        public Side opposite() {
            return switch (this) {
                case TOP -> BOTTOM;
                case BOTTOM -> TOP;
                case LEFT -> RIGHT;
                case RIGHT -> LEFT;
            };
        }

        public boolean isOpposite(Side other) {
            return this.opposite() == other;
        }
    }

    static class RoomData {
        final char name;
        final CharGrid mundane;
        final CharGrid recursive;
        Map<Pair<Side, Side>, Long> shortestRoutes;
        Map<Side, Coord> doors;

        RoomData(List<String > lines) {
            Character name = null;
            List<String> recursiveLines = new ArrayList<>();
            List<String> mundaneLines = new ArrayList<>();
            int section = 0;
            for (String line : lines) {
                if (line.startsWith("Room")) {
                    name = line.split("\"")[1].charAt(0);
                }
                if (line.isEmpty()) {
                    section++;
                } else {
                    switch (section) {
                        case 1:
                            recursiveLines.add(line);
                            break;
                        case 2:
                            mundaneLines.add(line);
                            break;
                    }
                }
            }
            this.name = name;
            this.mundane = new CharGrid(mundaneLines);
            this.recursive = new CharGrid(recursiveLines);
            init();
        }

        void init() {
            doors = new HashMap<>();
            doors.put(Side.TOP, new Coord(mundane.getWidth()/2, 0));
            doors.put(Side.LEFT, new Coord(0, mundane.getHeight()/2));
            doors.put(Side.BOTTOM, new Coord(mundane.getWidth()/2, mundane.getHeight()-1));
            doors.put(Side.RIGHT, new Coord(mundane.getWidth()-1, mundane.getHeight()/2));

            shortestRoutes = new HashMap<>();
            for (Map.Entry<Side, Coord> in : doors.entrySet()) {
                for (Map.Entry<Side, Coord> out : doors.entrySet()) {
                    MundaneRoomSolver solver = new MundaneRoomSolver(mundane, in.getValue(), out.getValue());
                    if (in.getValue().compareTo(out.getValue())<0)
                        try {
                            long cost = solver.lowestCost();
                            shortestRoutes.put(new Pair<>(in.getKey(), out.getKey()), cost);
                            shortestRoutes.put(new Pair<>(out.getKey(), in.getKey()), cost);
                        } catch (RuntimeException e) {
                            // NOOP
                        }
                }
            }
        }

        @Override
        public String toString() {
            return String.format("%s%n%n%s%n%n%s%n%s%n", name, recursive, mundane, shortestRoutes);
        }
    }

    @RequiredArgsConstructor
    static class MundaneRoomSolver extends Dijkstra<Coord> {
        final CharGrid grid;
        final Coord start;
        final Coord end;
        @Override
        protected Set<Coord> allStates() {
            return grid.findCells('.');
        }

        @Override
        protected Coord initialState() {
            return start;
        }

        @Override
        protected Coord targetState() {
            return end;
        }

        @Override
        protected long calculateCost(Coord fromState, Coord toState) {
            return 1;
        }

        @Override
        protected boolean statesAreConnected(Coord toState, Coord fromState) {
            return fromState.isAdjacentTo4(toState);
        }

        @Override
        protected boolean findAllRoutes() {
            return false;
        }
    }
}