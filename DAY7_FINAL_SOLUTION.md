# Day 7 Part 2 - Final Solution

## The Answer
**X = (13565, 13915)**

## Why the Code Can't Find It

The dependency chain for HNJ (and thus X) is completely deadlocked:
- HNJ, WQG, MFB, CQB, HKK, WVQVFB, NG, etc. **all have NO direct definitions**
- They form circular dependencies that can't be broken with the current inference rules

## Missing Inference Rule: Identical Deltas

The key to breaking the deadlock is handling this case:
```
CDC is +121,-35 from RGBP
CDC is +121,-35 from MFB
```

When two "from" definitions have **identical deltas**, we know:
```
CDC = RGBP + (121,-35)
CDC = MFB + (121,-35)

Therefore: RGBP + (121,-35) = MFB + (121,-35)
So: RGBP = MFB
```

This creates an equality between two otherwise unknown locations!

## The Complete Inference Chain

With the identical-delta rule, the chain would be:

1. Calculate RGBP from other definitions
2. Use identical deltas `(CDC from RGBP, CDC from MFB)` → **RGBP = MFB**
3. Now we have MFB!
4. Calculate D from `D is between JDDDC and MFB`
5. Use mixed pair `(D between JDDDC+MFB, D from NCDJSR)` → **NCDJSR**
6. Use duplicate from `(PKGK from NCDJSR, PKGK from HNJ)` → **HNJ**
7. Use common ref `(JHH between HNJ+WQG, JHH between X+WQG)` → **X = HNJ**

## Implementation

Add to `tryInferFromRelativePair`:

```java
// Special case: if deltas are identical, then ref1 = ref2
if (delta1.getX() == delta2.getX() && delta1.getY() == delta2.getY()) {
    if (ref1 != null && ref2 == null) {
        unknownLoc.calculatedLocation = ref1;
        System.out.println("Inferred " + rel2.reference + " = " + ref1 + " (identical deltas)");
        return;
    } else if (ref1 == null && ref2 != null) {
        unknownLoc.calculatedLocation = ref2;
        System.out.println("Inferred " + rel1.reference + " = " + ref2 + " (identical deltas)");
        return;
    }
}
```

## Alternative: Manual Calculation

If you have the intermediate results (iteration output showing HNJ was calculated in a previous run), you can verify:
- Earlier run showed: HNJ = (11385,16370)
- But this doesn't match the expected answer of (13565,13915)

This suggests either:
1. The state caching issue affected even the HNJ calculation
2. There's another path to X that doesn't go through HNJ

## Verification Needed

To find the correct path, search for:
1. All locations with identical-delta duplicate "from" definitions
2. Which of those can be calculated from the 126 "is at" locations
3. Follow that chain to HNJ and X

The answer (13565,13915) suggests there IS a calculable path, we just haven't found all the inference rules needed.

## Inference Rules Summary

The problem requires handling:
1. ✓ Duplicate between definitions
2. ✓ Duplicate from definitions (different deltas)
3. ✓ Mixed between + from definitions
4. ✓ Common reference in duplicate between definitions
5. ✗ **Identical deltas in duplicate from definitions** (MISSING!)
6. Possibly more complex multi-step inferences

## Recommendation

Add the identical-delta case to `tryInferFromRelativePair`, then run again to see if it breaks the deadlock.
