# Day10 Bug Fix Summary

## Problem
Day10 part2 was returning incorrect (suboptimal) results:
- Expected: 11424 (21 * 16 * 34)
- Got: 16720 (22 * 20 * 38) initially, then 18720 (26 * 20 * 36)

The paths found were longer than optimal.

## Root Cause
The bug was **NOT in the A* algorithm itself**, but in how Day10's `MazeSolver` was using it. There were two critical bugs in the cost and heuristic functions:

### Bug 1: Incorrect Cost Function (delta_g)

**Buggy code:**
```java
protected long delta_g(List<Coord> fromState, List<Coord> toState) {
    long result = 0L;
    for (int r=0; r < fromState.size(); r++) {
        result += toState.get(r).distanceFrom(fromState.get(r));
    }
    return result;  // Returns SUM of all robot movements
}
```

**Problem:** This sums the Manhattan distances of all robots. If 3 robots each move 1 step, it returns cost = 3.

**Reality:** All robots move **simultaneously** in the same direction. Each state transition is **one timestep**, regardless of how many robots move.

**Fix:**
```java
protected long delta_g(List<Coord> fromState, List<Coord> toState) {
    // All robots move simultaneously - cost is 1 per move
    return 1;
}
```

### Bug 2: Inadmissible Heuristic (h)

**Buggy code:**
```java
protected long h(List<Coord> mazeState) {
    long result = Long.MAX_VALUE;
    for (int r=0; r < mazeState.size(); r++) {
        long d = calcDistanceBetween(mazeState.get(r), shelters.get(r));
        if (d < result) result = d;  // Taking MINIMUM
    }
    return result;
}
```

**Problem:** The heuristic returns the **minimum** distance among all robots to their shelters. But the actual remaining cost is determined by the **slowest** (furthest) robot, since all must reach their shelters.

**Example:**
- Robot 1: 5 steps from shelter
- Robot 2: 20 steps from shelter
- Buggy heuristic: h = min(5, 20) = 5
- Actual remaining cost: ≈ 20 (must wait for Robot 2)
- **Underestimation: ~15 steps!**

This creates an **inadmissible heuristic** (overestimates remaining cost), causing A* to explore suboptimal paths that look better according to f = g + h.

**Fix:**
```java
protected long h(List<Coord> mazeState) {
    // Heuristic: maximum distance any robot needs to travel
    // (since all move simultaneously, we need the longest path)
    long result = 0;
    for (int r=0; r < mazeState.size(); r++) {
        long d = calcDistanceBetween(mazeState.get(r), shelters.get(r));
        if (d > result) result = d;  // Taking MAXIMUM
    }
    return result;
}
```

## Why These Bugs Caused Longer Paths

1. **Inflated g-scores**: By summing robot movements, the actual cost (g) grew faster than reality
2. **Underestimated h-scores**: By taking minimum distance, paths that left robots far behind looked deceptively good
3. **Combined effect**: The f-score (g + h) for suboptimal paths appeared better than optimal paths

## Verification

Created unit tests in `Day10Test.java` that verify:
- ✓ Single robot pathfinding works correctly
- ✓ Multi-robot simultaneous movement results in correct path length (number of moves, not sum)

Both tests pass with the fixed implementation.

## A* Algorithm Status

The A* implementation in `AStar.java` is **correct** after the earlier fix that:
- Used lazy deletion instead of trying to update nodes in the priority queue
- Tracks best g-scores separately to skip stale entries
- Always creates new nodes rather than modifying existing ones

All 8 A* algorithm tests pass, confirming optimal pathfinding works when given correct cost and heuristic functions.

## Lesson

For multi-agent simultaneous movement problems:
- **Cost function**: Should reflect actual time/moves, not sum of individual movements
- **Heuristic**: Must consider the constraint that all agents must complete (use MAX), not just one (MIN)
- **Admissibility**: Heuristic must never overestimate remaining cost for A* optimality
