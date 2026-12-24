#!/usr/bin/env python3

import re
import sys
from collections.abc import Callable
from typing import Self

#import aoc


class Locations:
    def __init__(self: Self) -> None:
        self.locations: dict[str, Callable] = {}

    def lookup(self: Self, id: str) -> tuple[int, int]:
        return self.locations[id]()

    def add_location(self: Self, id: str, x: int, y: int) -> None:
        self.locations[id] = lambda: (x, y)

    def add_relative_location(self: Self, id: str, src: str, dx: int, dy: int) -> None:
        def relative_lookup() -> tuple[int, int]:
            x, y = self.lookup(src)
            return (x + dx, y + dy)
        self.locations[id] = relative_lookup

    def add_between_location(self: Self, id: str, a: str, b: str) -> None:
        def between_lookup() -> tuple[int, int]:
            ax, ay = self.lookup(a)
            bx, by = self.lookup(b)
            return (ax + (bx - ax) // 2, ay + (by - ay) // 2)
        self.locations[id] = between_lookup

def run() -> None:
    locs = Locations()
    matrix: list[dict[str, float]] = []

    with open('input.txt') as f:
        for line in f:
            if m := re.search(r'^(\S+) is at ([-0-9]+),([-0-9]+)$', line):
                id, x, y = m.groups()
                locs.add_location(id, int(x), int(y))
                matrix.append({id: 1.0, "~x": int(x), "~y": int(y)})
            elif m := re.search(r'^(\S+) is ([-+]?[-0-9]+),([-+]?[-0-9]+) from (\S+)$', line):
                id, dx, dy, src = m.groups()
                locs.add_relative_location(id, src, int(dx), int(dy))
                matrix.append({id: 1.0, str(src): -1, "~x": int(dx), "~y": int(dy)})
            elif m := re.search(r'^(\S+) is between (\S+) and (\S+)$', line):
                id, a, b = m.groups()
                locs.add_between_location(id, a, b)
                matrix.append({id: 2.0, str(a): -1, str(b): -1, "~x": 0, "~y": 0})

    for row in matrix:
        pivot_col = min(row)
        if pivot_col in ("~x", "~y"):
            continue

        for transform in matrix:
            if row is transform or pivot_col not in transform:
                continue
            factor = transform[pivot_col] / row[pivot_col]
            for id, val in row.items():
                transform[id] = transform.get(id, 0) - factor * val
                if transform[id] == 0 and id not in ("~x", "~y"):
                    del(transform[id])

    values = {
        f"{id}.{axis}": int(row[f"~{axis}"] / row[id])
        for axis in ("x", "y")
        for row in matrix
        if (id := min(row)) not in ("~x", "~y")
    }

    print(f"SHOVEL coordinates: {','.join(str(n) for n in locs.lookup('SHOVEL'))}")
    print(f"X coordinates: {values['X.x']},{values['X.y']}")
    print(f"VGTSJ coordinates: {values['VGTSJ.x']},{values['VGTSJ.y']}")

if __name__ == '__main__':
    run()
    sys.exit(0)
