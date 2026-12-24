# Day 7 Part 2 Solution: Finding X

## The Problem

Part 2 asks: "What are the coordinates of the X?"

However, `X` is not directly defined in the input file - it only appears as a reference in another location's definition.

## The Key Insight

The input contains **duplicate definitions** for many locations. This is intentional and provides the information needed to solve for unknowns like `X`.

### Example from the Input

Looking at JHH:
```
JHH is between HNJ and WQG
JHH is between X and WQG
```

This gives us two equations:
1. `JHH = (HNJ + WQG) / 2`
2. `JHH = (X + WQG) / 2`

Since both equal JHH:
```
(HNJ + WQG) / 2 = (X + WQG) / 2
HNJ + WQG = X + WQG
X = HNJ
```

**Therefore, if we can calculate HNJ, we have X!**

## The Solution Strategy

1. **Keep all definitions** - The original code only kept one definition per location (the last one), discarding duplicates. We need to keep ALL definitions.

2. **Build a dependency graph** - Calculate all locations that can be determined from the given "is at" locations.

3. **Use duplicate definitions to create equations** - For any location with multiple "between" definitions:
   - If `loc = (A + B) / 2` and `loc = (C + D) / 2`
   - Then `A + B = C + D`
   - We can solve for one unknown if the other three are known

4. **Iteratively solve** - Keep propagating known values and solving equations until we find X.

## Implementation Changes

### 1. Store All Definitions
```java
static Map<String, List<Location>> allDefinitions = new HashMap<>();

Location(String name) {
    this.name = name;
    locations.put(name, this);
    allDefinitions.computeIfAbsent(name, k -> new ArrayList<>()).add(this);
}
```

### 2. Solve with Duplicate Definitions
```java
private static void solveWithDuplicateDefinitions() {
    for (Map.Entry<String, List<Location>> entry : allDefinitions.entrySet()) {
        if (entry.getValue().size() < 2) continue;
        
        List<BetweenLocation> betweens = entry.getValue().stream()
                .filter(d -> d instanceof BetweenLocation)
                .map(d -> (BetweenLocation) d)
                .toList();
        
        if (betweens.size() >= 2) {
            tryInferFromBetweenPair(betweens.get(0), betweens.get(1));
        }
    }
}
```

### 3. Infer Unknown from Equation
```java
private static void tryInferFromBetweenPair(BetweenLocation def1, BetweenLocation def2) {
    // def1: loc = (A + B) / 2
    // def2: loc = (C + D) / 2
    // Therefore: A + B = C + D
    
    Coord a = getCoord(def1.reference1);
    Coord b = getCoord(def1.reference2);
    Coord c = getCoord(def2.reference1);
    Coord d = getCoord(def2.reference2);
    
    // If we know 3 of 4, solve for the 4th
    if (a != null && b != null && c != null && d == null) {
        // D = A + B - C
        Coord inferred = new Coord(a.getX() + b.getX() - c.getX(), 
                                   a.getY() + b.getY() - c.getY());
        Location unknownLoc = byName(def2.reference2);
        if (unknownLoc != null) {
            unknownLoc.calculatedLocation = inferred;
        }
    }
    // ... (similar for other combinations)
}
```

## Why the Original Approach Failed

The original code had:
```java
locations.put(name, this);  // This OVERWRITES previous definitions!
```

When it parsed:
1. `JHH is between HNJ and WQG` - stored JHH
2. `JHH is between X and WQG` - **overwrote** the previous JHH definition

This lost the critical information needed to solve for X.

## Verification

After the fix:
1. Parse all 800 lines, keeping duplicate definitions
2. Calculate all deterministic locations from "is at" statements
3. Use duplicate "between" definitions to infer unknowns
4. X should be calculable as HNJ's coordinates

## Other Duplicates

The input has ~200 locations with duplicate definitions. Many of these create a system of equations that can be solved to find all unknown locations referenced but not directly defined.

## Running the Fixed Version

```bash
cd /Volumes/Users/john/Development/AdventOfCode
javac -cp "lib/*:out/production" -processor lombok.launch.AnnotationProcessorHider\$AnnotationProcessor -d out/production src/com/johnpickup/aoc2026/Day7.java
java -cp "lib/*:out/production:resources" com.johnpickup.aoc2026.Day7
```

The output should now show:
```
Part 1: <SHOVEL coordinates>
Inferred X = <coordinates>
Part 2: <X coordinates>
```
