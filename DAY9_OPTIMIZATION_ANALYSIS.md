# Day9 Performance Analysis & Optimizations

## Problem Scale
- Input: ~139 lines × ~145 chars = ~20,000 cells
- Many cells are UNKNOWN (`.`) that need to be filled with connectors
- Each unknown has up to 6 possible values (6 connector types)
- Search space: potentially 6^n where n = number of unknowns

## Original Implementation Problems

### Day9.java (DFS Backtracking)
**Issues:**
1. **Exponential branching** - tries all possibilities for every unknown
2. **No heuristics** - picks unknowns in arbitrary order
3. **Expensive copying** - creates full `CircuitBoard` copy (via `new CircuitBoard(board)`) for every branch
4. **Expensive validation** - calls `hasSmallLoop()` on every branch, which:
   - Iterates through all known cells
   - Follows connected components
   - Does graph traversal repeatedly
5. **No memoization** - same board states explored multiple times

**Time Complexity:** O(6^n) where n = unknowns, with expensive operations at each node

### Day9BFS.java (Breadth-First Search)
**Issues:**
1. **Memory explosion** - stores entire boards in `Set<CircuitBoard>`
2. **Expensive equality checks** - full grid comparison for every visited check
3. **Still copies entire boards** - no better than DFS in this regard
4. **Ineffective pruning** - visited set doesn't help much because each partial solution is different
5. **Still runs hasSmallLoop()** repeatedly

**Memory:** O(branching_factor × depth) full boards in memory

## Key Optimizations in Day9Optimized.java

### 1. Most Constrained Variable (MRV) Heuristic
```java
// Find unknown with fewest options first
for (Coord unknown : board.grid.findCells(UNKNOWN)) {
    Set<Character> options = board.possibleValues(unknown);
    if (options.size() < minOptions) {
        minOptions = options.size();
        bestUnknown = unknown;
        bestOptions = options;
    }
}
```
**Benefit:** Drastically reduces branching factor by choosing cells with fewer choices first
- If a cell has only 1 option, it's deterministic
- If a cell has 2 options, only 2 branches instead of 6
- Fails fast if any cell has 0 options

### 2. Constraint Propagation
```java
copy.solve(); // Propagate after each placement
```
**Benefit:** After placing each connector, automatically fills in any cells that become deterministic
- Reduces unknowns before recursing
- May discover contradictions early

### 3. Early Pruning
```java
if (copy.hasSmallLoop()) {
    continue; // Skip this branch immediately
}
```
**Benefit:** Prunes invalid branches before recursing deeper

### 4. Minimal State Representation
```java
CircuitBoard copy = new CircuitBoard(board.grid);
```
Still copies the grid, but avoids copying the entire CircuitBoard wrapper repeatedly

### 5. Optimized Loop Detection
```java
private boolean followComponent(Coord start, Set<Coord> component) {
    // Single pass through component
    while (curr != null && !component.contains(curr)) {
        component.add(curr);
        // ... follow connections
    }
    return curr != null && curr.equals(start);
}
```
**Benefit:** Cleaner loop detection that stops as soon as a small loop is found

## Further Optimization Opportunities

### A. Use Grid State Hash Instead of Full Board Storage
Instead of storing full boards, store just the placements made:
```java
// State as a list of decisions
List<Pair<Coord, Character>> decisions;
// Or as a bitmap for compact storage
long[] gridState; // bit array representation
```

### B. Incremental Loop Detection
Don't recheck the entire board - only check if the newly added connector creates a small loop:
```java
boolean createsSmallLoop(Coord newCoord, char newConnector) {
    // Only check components involving newCoord
}
```

### C. Forward Checking
When placing a connector, immediately check if any neighbors now have zero valid options:
```java
if (anyNeighborHasNoValidOptions(coord)) {
    return null; // Prune immediately
}
```

### D. Parallel Search
The search tree is embarrassingly parallel - each branch is independent:
```java
bestOptions.parallelStream()
    .map(option -> tryOption(copy, bestUnknown, option))
    .filter(Objects::nonNull)
    .findFirst();
```

### E. Cost-Based Pruning
If we find a valid solution, track its cost and prune branches that can't beat it:
```java
if (currentCost + minimumRemainingCost >= bestKnownCost) {
    return null; // Can't beat best solution
}
```

### F. Use A* or Best-First Search
Instead of pure DFS, use a priority queue ordered by estimated final cost:
```java
PriorityQueue<State> queue = new PriorityQueue<>(
    Comparator.comparingLong(State::estimatedCost)
);
```

## Recommended Approach

1. **Start with Day9Optimized.java** - It has the essential optimizations
2. **Add incremental loop detection** - Biggest remaining bottleneck
3. **Add forward checking** - Cheap and effective pruning
4. **If still too slow**, consider parallel search or A* approach

## Expected Performance Improvement

- **Original**: May not finish for large inputs (exponential)
- **Optimized**: Should handle inputs with 50-100 unknowns
- **With incremental checking**: Could handle 100-200 unknowns
- **With parallelization**: 2-4x speedup depending on cores

## Testing

Test on progressively larger inputs:
1. Test inputs (5-9 lines) - should be instant
2. Medium inputs (~50 lines) - should finish in seconds
3. Full input (139 lines) - target: under 1 minute

If still too slow on full input, the problem may require domain-specific insights (e.g., recognizing that certain patterns are impossible, or exploiting problem symmetries).
