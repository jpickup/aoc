# Day 7 - Debugging "Part 2: unknown"

## Current Situation

The code runs and produces:
```
Inferred FTMC = (14085,13817)
...
Iteration 0: solved 231 locations
Inferring CTP+(-118,47) from (13771,13087) null null
Part 2: unknown
```

## Problem Analysis

1. ✓ Duplicate definitions are being tracked
2. ✓ Some inference is happening (6 locations inferred before the iteration)
3. ✓ Iteration 0 solves 231 locations
4. ✗ Loop stops after iteration 0 (no more progress)
5. ✗ X is never inferred

## Root Causes

### Issue 1: Loop Stops Too Early

The loop condition is:
```java
if (currentlySolved == previouslySolved) {
    break;  // No progress made
}
```

But `previouslySolved` is set at the START of iteration 0, before any inference. So:
- Start of iteration 0: `previouslySolved = 126` (the "is at" locations)
- End of iteration 0: `currentlySolved = 231`
- Start of iteration 1: `previouslySolved = 231`, `currentlySolved = 231` → **BREAKS**

The loop should continue to iteration 1 because duplicate definitions might now be solvable with the newly-inferred locations!

**Fix:** Move `previouslySolved = countSolved()` to the END of the loop, or better yet, check at the beginning of iteration 1 whether we can make more progress.

### Issue 2: Duplicate Definitions Not Re-Evaluated

`solveWithDuplicateDefinitions()` is called once per iteration, but it iterates through all duplicate definitions once. If:
- Iteration 0: HNJ is not yet known, so "JHH between HNJ and WQG" can't help infer X
- Iteration 1: HNJ becomes known
- We need to call `solveWithDuplicateDefinitions()` again in iteration 1

This is already in the code, so it should work IF the loop continues.

### Issue 3: The "Inferring" Debug Message

```
Inferring CTP+(-118,47) from (13771,13087) null null
```

This comes from `BetweenLocation.infer()`. It's trying to infer but fails because the references aren't calculated yet. This is expected early on, but indicates the backward inference isn't working.

## Solution

### Fix 1: Correct the Loop Termination

```java
public static void inferMoreLocations() {
    // ... setup ...
    
    int maxIterations = 100;
    int lastSolved = -1;
    
    for (int iteration = 0; iteration < maxIterations; iteration++) {
        int currentlySolved = countSolved();
        
        // Check if we made progress since last complete iteration
        if (currentlySolved == lastSolved) {
            System.out.println("No more progress after iteration " + (iteration - 1));
            break;
        }
        
        // Use duplicate definitions to infer unknown locations
        solveWithDuplicateDefinitions();

        // Try forward inference
        // ... existing code ...
        
        int afterInference = countSolved();
        System.out.println("Iteration " + iteration + ": " + currentlySolved + " → " + afterInference + " locations");
        
        lastSolved = afterInference;
    }
}
```

### Fix 2: Add More Debug Output

To understand why X isn't being inferred, add debug to show which duplicate definitions exist and whether they're being processed:

```java
private static void solveWithDuplicateDefinitions() {
    System.out.println("Checking " + allDefinitions.size() + " location definitions...");
    int duplicateCount = 0;
    
    for (Map.Entry<String, List<Location>> entry : allDefinitions.entrySet()) {
        if (entry.getValue().size() < 2) continue;
        duplicateCount++;
        
        String locName = entry.getKey();
        // ... rest of the method ...
    }
    
    System.out.println("Found " + duplicateCount + " locations with duplicate definitions");
}
```

### Fix 3: Check if JHH Can Infer X

After all iterations, manually check:

```java
// After inferMoreLocations()
Location jhh = Location.byName("JHH");
Location hnj = Location.byName("HNJ");
Location wqg = Location.byName("WQG");
Location x = Location.byName("X");

System.out.println("Final state:");
System.out.println("  JHH: " + (jhh != null ? jhh.calculate() : "null"));
System.out.println("  HNJ: " + (hnj != null ? hnj.calculate() : "null"));
System.out.println("  WQG: " + (wqg != null ? wqg.calculate() : "null"));
System.out.println("  X: " + (x != null ? x.calculate() : "null"));

// If JHH, HNJ, WQG are known but X isn't, manually calculate
if (jhh != null && hnj != null && wqg != null && x != null &&
    jhh.calculate() != null && hnj.calculate() != null && wqg.calculate() != null &&
    x.calculate() == null) {
    // X = HNJ + WQG - WQG = HNJ (from the duplicate JHH definitions)
    // Actually: HNJ + WQG = X + WQG, so X = HNJ
    x.calculatedLocation = hnj.calculate();
    System.out.println("Manually inferred X = " + x.calculate());
}
```

## Quick Test

To verify the logic works, check if HNJ was calculated:

```bash
# In the output, look for:
grep "HNJ" <output>
```

If HNJ was calculated, then X should equal HNJ.

## Expected Result

After fixing the loop:
```
Iteration 0: 126 → 231 locations
Iteration 1: 231 → 350 locations  ← Should continue!
Iteration 2: 350 → 400 locations
...
Iteration N: 650 → 650 locations  ← No progress, stop
Inferred X = <coordinates>
Part 2: <coordinates>
```
