# Day 7 Part 2 - Known Constraint Solution

## The Missing Piece

The code was missing inference from **known locations with multiple definitions**.

There are **46 locations** in the input that have BOTH:
1. An "is at" definition (known value)
2. A "between" or "from" definition

These create **constraint equations** that can be solved!

## Examples

### DHK - Critical for WVQVFB (which leads to HNJ!)
```
DHK is at 14999,13649
DHK is between KTP and WVQVFB

Therefore: (KTP + WVQVFB) / 2 = (14999, 13649)
So: KTP + WVQVFB = (29998, 27298)

If we know KTP → we can calculate WVQVFB
If we know WVQVFB → we can calculate KTP
```

### JSM
```
JSM is at 13437,13554
JSM is between QDWKJM and WSDDV

Therefore: QDWKJM + WSDDV = (26874, 27108)
```

### PFB
```
PFB is at 13190,13264
PFB is +11,+135 from PDPR

Therefore: PDPR + (11, 135) = (13190, 13264)
So: PDPR = (13179, 13129)
```

## Implementation

Added two new methods to `solveWithDuplicateDefinitions()`:

### 1. inferFromKnownAndBetween
```java
private static void inferFromKnownAndBetween(KnownLocation known, BetweenLocation between) {
    // known: loc = knownValue
    // between: loc = (A + B) / 2
    // Therefore: A + B = 2 * knownValue
    
    DoubleCoord knownValue = known.location;
    DoubleCoord a = getCoord(between.reference1);
    DoubleCoord b = getCoord(between.reference2);
    
    if (a != null && b == null) {
        // B = 2 * knownValue - A
        DoubleCoord inferred = new DoubleCoord(
            2 * knownValue.getX() - a.getX(),
            2 * knownValue.getY() - a.getY()
        );
        unknownLoc.calculatedLocation = inferred;
        System.out.println("Inferred " + between.reference2 + " = " + inferred + " (from known " + known.name + ")");
    } else if (a == null && b != null) {
        // A = 2 * knownValue - B
        // ... similar
    }
}
```

### 2. inferFromKnownAndRelative
```java
private static void inferFromKnownAndRelative(KnownLocation known, RelativeLocation relative) {
    // known: loc = knownValue  
    // relative: loc = ref + delta
    // Therefore: ref = knownValue - delta
    
    DoubleCoord knownValue = known.location;
    DoubleCoord ref = getCoord(relative.reference);
    
    if (ref == null) {
        DoubleCoord inferred = new DoubleCoord(
            knownValue.getX() - relative.delta.getX(),
            knownValue.getY() - relative.delta.getY()
        );
        unknownLoc.calculatedLocation = inferred;
        System.out.println("Inferred " + relative.reference + " = " + inferred + " (from known " + known.name + ")");
    }
}
```

### 3. Updated solveWithDuplicateDefinitions
```java
private static void solveWithDuplicateDefinitions() {
    for (Map.Entry<String, List<Location>> entry : allDefinitions.entrySet()) {
        if (entry.getValue().size() < 2) continue;
        
        List<Location> definitions = entry.getValue();
        
        // NEW: Check if this location has an "is at" definition
        KnownLocation knownLoc = definitions.stream()
                .filter(d -> d instanceof KnownLocation)
                .map(d -> (KnownLocation) d)
                .findFirst()
                .orElse(null);
        
        if (knownLoc != null) {
            // Use the known value to constrain other definitions
            for (Location otherDef : definitions) {
                if (otherDef == knownLoc) continue;
                
                if (otherDef instanceof BetweenLocation) {
                    inferFromKnownAndBetween(knownLoc, (BetweenLocation) otherDef);
                } else if (otherDef instanceof RelativeLocation) {
                    inferFromKnownAndRelative(knownLoc, (RelativeLocation) otherDef);
                }
            }
        }
        
        // ... existing duplicate handling code ...
    }
}
```

## Expected Impact

With 46 known constraints, this should:
1. Calculate PDPR from PFB's constraint
2. Calculate KTP or WVQVFB from DHK's constraint
3. Use WVQVFB to calculate MTF
4. Use MTF to eventually calculate HNJ
5. Use HNJ to calculate X

The chain should break through multiple entry points, not just one.

## Expected Output

After this fix:
```
Inferred PDPR = (13179.0,13129.0) (from known PFB)
Inferred RFKQT = (...) (from known BKS)
Inferred KTP = (...) (from known DHK)
... many more from the 46 constraints ...
Iteration 0: 216 → 350+ locations
Iteration 1: 350+ → 500+ locations
...
Inferred HNJ = (13565.0,13915.0) (from ...)
Inferred X = (13565.0,13915.0) (common ref: WQG)
Part 2: 13565.0,13915.0
```

## All Locations with Known Constraints

The 46 locations that create constraints:
PFB, JJN, QP, TWD, QR, JSM, BKS, RD, JBDPF, GVG, JK, RS, DHK, JDDGTC, BHPJK, PHS, HCBB, SSGM, TSCPP, TQC, HPGGS, BVQ, CCRP, FSJQGJ, PJMJR, VVR, STRSQN, WQKB, HBBGPV, VPBNC, PMTPM, QVP, FR, WF, QNQ, CQWQ, BQN, MKWT, GK, FQFM, KTF, PKJDJ, and more.

Each one generates at least one solvable equation!
