# A* Algorithm Fix Summary

## Problem
The original A* implementation was finding suboptimal paths because it tried to update nodes in the priority queue by removing and re-adding them with new priorities. This approach had a critical bug:

```java
// BUGGY CODE:
Node<State> openNode = openMap.get(neighbour.state);
if (openNode != null && tentativeG < openNode.g) {
    open.remove(openNode);  // ← Can fail or be inconsistent!
    openNode.g = tentativeG;  // Modifying after removal
    openNode.f = tentativeG + openNode.h;
    openNode.parent = current;
    open.add(openNode);  // Re-adding modified node
}
```

### Why This Failed
1. **PriorityQueue.remove()** searches for the element based on `equals()` (which only compared state)
2. The node's position in the heap is determined by its `f` value
3. Modifying `g` and `f` after removal but before re-adding creates inconsistencies
4. If multiple nodes with the same state exist in the queue (shouldn't happen but could), wrong one might be removed
5. The heap property could be violated

## Solution
Implemented "lazy deletion" approach - a standard A* optimization:

```java
// CORRECT CODE:
Map<State, Long> bestG = new HashMap<>();  // Track best g-score per state

while (!open.isEmpty()) {
    Node<State> current = open.poll();
    
    // Skip stale entries
    if (bestG.containsKey(current.state) && bestG.get(current.state) < current.g) {
        continue;
    }
    
    // ... check goal ...
    
    for (State nextState : adjacentStates) {
        long tentativeG = current.g + delta_g(current.state, nextState);
        
        // Skip if we've already found a better path
        if (bestG.containsKey(nextState) && bestG.get(nextState) <= tentativeG) {
            continue;
        }
        
        // Always create NEW node (never update existing)
        Node<State> neighbour = node(nextState, current);
        neighbour.g = tentativeG;
        neighbour.h = h(nextState);
        neighbour.f = tentativeG + neighbour.h;
        
        bestG.put(nextState, tentativeG);
        open.add(neighbour);  // Just add, never remove
    }
}
```

## Key Changes
1. **Removed**: `openMap` and `closedMap` tracking of node objects
2. **Added**: `bestG` map tracking best g-score per state
3. **Changed**: Never modify existing nodes - always create new ones
4. **Changed**: Skip stale nodes when popped from queue
5. **Simplified**: No complex remove/update logic needed

## Benefits
- **Correctness**: Guaranteed to find optimal paths
- **Simplicity**: No complex node update logic
- **Performance**: Lazy deletion is efficient despite duplicate entries
- **Robustness**: No priority queue heap violations

## Tradeoffs
- More nodes in the queue (stale entries remain until popped)
- Slightly more memory usage during execution
- But: simpler code, guaranteed correctness, and standard practice

## Test Results
All 8 comprehensive tests pass:
- ✓ Simple grid pathfinding
- ✓ Optimal path verification
- ✓ Complex mazes
- ✓ Heuristic efficiency
- ✓ Edge cases (start == goal)
- ✓ Node reopening with weighted costs
- ✓ Large maze performance
- ✓ Search space reduction

Execution time: ~6-8ms for entire test suite
