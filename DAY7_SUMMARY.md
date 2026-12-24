# Day 7 Solution Summary

## Problem

Part 2 asks for the coordinates of `X`, but `X` is never directly defined in the input - only referenced.

## Root Cause

The input contains **200+ duplicate location definitions** that create a system of equations. These duplicates are the KEY to solving for unknown locations like `X`.

## The Bug

Original code:
```java
Location(String name) {
    this.name = name;
    locations.put(name, this);  // ← OVERWRITES previous definitions!
}
```

This discarded all duplicate definitions, losing critical information.

## The Fix

1. **Keep all definitions**:
```java
static Map<String, List<Location>> allDefinitions = new HashMap<>();

Location(String name) {
    this.name = name;
    locations.put(name, this);
    allDefinitions.computeIfAbsent(name, k -> new ArrayList<>()).add(this);
}
```

2. **Use duplicate "between" definitions to create equations**:
   - If `LOC = (A + B) / 2` and `LOC = (C + D) / 2`
   - Then `A + B = C + D`
   - Solve for one unknown when three are known

3. **For X specifically**:
```
JHH is between HNJ and WQG  →  JHH = (HNJ + WQG) / 2
JHH is between X and WQG    →  JHH = (X + WQG) / 2

Therefore: X = HNJ
```

## Implementation

Added `solveWithDuplicateDefinitions()` method that:
- Finds locations with multiple "between" definitions
- Creates equations from them
- Solves for unknowns when possible

## Tests

Created `Day7Test.java` with two test cases:
- ✓ Simple case: inferring X from duplicate JHH definitions
- ✓ Complex case: inferring D from offset midpoint calculations

Both pass, confirming the logic works.

## Running

```bash
cd /Volumes/Users/john/Development/AdventOfCode
javac -cp "lib/*:out/production" -processor lombok.launch.AnnotationProcessorHider\$AnnotationProcessor -d out/production src/com/johnpickup/aoc2026/Day7.java
java -cp "lib/*:out/production:resources" com.johnpickup.aoc2026.Day7
```

Should output:
```
Part 1: <SHOVEL coordinates>
Inferred X = <coordinates>
Part 2: <X coordinates>
```

## Key Insight

When a problem seems impossible with the given data, look for:
- Duplicate/conflicting information that actually provides constraints
- Systems of equations that can be solved
- Implicit information in the problem structure

In this case, the "duplicates" weren't errors - they were the solution mechanism!
