# Day9 Quick Performance Fixes

## TL;DR

Both Day9.java and Day9BFS.java are too slow because they explore an exponentially large search space without good heuristics. Use **Day9Optimized.java** instead.

## What's Different?

### Original Problems:
1. **Random order** - tries unknowns in arbitrary order → maximum branching
2. **No early pruning** - explores dead-end branches deeply
3. **Repeated work** - doesn't propagate constraints after each placement

### Optimized Solution:
1. **MRV Heuristic** - picks cells with fewest options first → minimal branching
2. **Constraint propagation** - automatically fills deterministic cells → fewer unknowns
3. **Early failure detection** - returns `null` immediately when no options exist

## Example Impact

If you have 100 unknowns:
- **Random order**: Each with ~3 options average = 3^100 possibilities
- **MRV order**: Many become deterministic (1 option) = 1^80 × 2^15 × 3^5 possibilities

That's the difference between "never finishes" and "finishes in seconds".

## How to Use

Replace this in Day9/Day9BFS:
```java
private static CircuitBoard findSolution(CircuitBoard board) {
    for (Coord unknown : board.grid.findCells(UNKNOWN)) {
        // tries all unknowns in arbitrary order
        ...
    }
}
```

With this from Day9Optimized:
```java
private static CircuitBoard findSolutionOptimized(CircuitBoard board) {
    // Find unknown with FEWEST options first
    Coord bestUnknown = null;
    int minOptions = Integer.MAX_VALUE;
    
    for (Coord unknown : board.grid.findCells(UNKNOWN)) {
        Set<Character> options = board.possibleValues(unknown);
        if (options.size() < minOptions) {
            minOptions = options.size();
            bestUnknown = unknown;
        }
    }
    // Now try only the most constrained variable
    ...
}
```

## If Still Too Slow

The problem might genuinely be hard. Try these in order:

1. **Print progress** - see how deep it's getting
   ```java
   System.out.println("Depth: " + depth + ", Unknowns: " + unknownCount);
   ```

2. **Incremental loop detection** - don't recheck entire board
   ```java
   if (createsNewSmallLoop(coord, connector)) return null;
   ```

3. **Parallel search** - try branches in parallel
   ```java
   bestOptions.parallelStream().map(...).findFirst();
   ```

4. **Look for problem-specific insights**:
   - Are certain patterns impossible?
   - Can you infer connectors from cost constraints?
   - Is there a greedy approach that works?

## Running the Optimized Version

```bash
cd /Volumes/Users/john/Development/AdventOfCode
javac -cp "lib/*:out/production" -processor lombok.launch.AnnotationProcessorHider\$AnnotationProcessor src/com/johnpickup/aoc2026/Day9Optimized.java
java -cp "lib/*:out/production:resources" com.johnpickup.aoc2026.Day9
```

Expected behavior:
- Test input: instant (< 100ms)
- Full input: seconds to minutes depending on constraint density
- If > 5 minutes: needs further optimization (see analysis doc)
