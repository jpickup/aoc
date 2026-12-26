package com.johnpickup.util;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.List;

@RequiredArgsConstructor
@Data
public class DoubleCoord implements Comparable<DoubleCoord> {
    public static final DoubleCoord ORIGIN = new DoubleCoord(0d, 0d);
    final double x;
    final double y;

    public DoubleCoord(DoubleCoord c) {
        this(c.x, c.y);
    }

    public DoubleCoord(String s) {
        String[] parts = s.split(",");
        x = Double.parseDouble(parts[0].trim());
        y = Double.parseDouble(parts[1].trim());
    }

    public boolean inBounds(double width, double height) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    public DoubleCoord north() {
        return new DoubleCoord(x, y-1);
    }
    public DoubleCoord northEast() {
        return new DoubleCoord(x+1, y-1);
    }
    public DoubleCoord east() {
        return new DoubleCoord(x+1, y);
    }
    public DoubleCoord southEast() {
        return new DoubleCoord(x+1, y+1);
    }
    public DoubleCoord south() {
        return new DoubleCoord(x, y+1);
    }
    public DoubleCoord southWest() {
        return new DoubleCoord(x-1, y+1);
    }
    public DoubleCoord west() {
        return new DoubleCoord(x-1, y);
    }
    public DoubleCoord northWest() {
        return new DoubleCoord(x-1, y-1);
    }

    public List<DoubleCoord> adjacent(boolean includeDiagonal) {
        return includeDiagonal ? adjacent8() : adjacent4();
    }

    public List<DoubleCoord> adjacent4() {
        return Arrays.asList(north(), east(), south(), west());
    }

    public List<DoubleCoord> adjacent8() {
        return Arrays.asList(north(), northEast(), east(), southEast(), south(), southWest(), west(), northWest());
    }
    public boolean isAdjacentTo4(DoubleCoord other) {
        double dx = Math.abs(x - other.x);
        double dy = Math.abs(y - other.y);
        return (!this.equals(other)) && ((dx == 1 && dy == 0) || (dx == 0 && dy == 1));
    }

    public boolean isDiagonallyAdjacentTo(DoubleCoord other) {
        double dx = Math.abs(x - other.x);
        double dy = Math.abs(y - other.y);
        return (!this.equals(other)) && (dx == 1 && dy == 1);
    }

    public boolean isAdjacentTo8(DoubleCoord other) {
        double dx = Math.abs(x - other.x);
        double dy = Math.abs(y - other.y);
        return (!this.equals(other)) && (dx <= 1 && dy <= 1);
    }
    public double distanceFrom(DoubleCoord other) {
        double dX = Math.abs(x - other.x);
        double dY = Math.abs(y - other.y);
        return dX + dY;
    }

    @Override
    public String toString() {
        return "(" + x +
                "," + y +
                ')';
    }

    @Override
    public int compareTo(DoubleCoord o) {
        if (this.equals(o)) return 0;
        else if (this.y == o.y) return Double.compare(this.x, o.x);
        return Double.compare(this.y, o.y);
    }

    public DoubleCoord moveBy(double dx, double dy) {
        return new DoubleCoord(x + dx, y + dy);
    }

    /**
     * Rotate by the given number of right angles around the centre point
     * Right angles is +ve for clockwise, -ve for anticlockwise
     * Assumes regular cartesian plane, i.e. E is +ve X, N is +ve Y (Y is opposite to that often used in grids),
     * @param centre    centre around which to rotate
     * @param rightAngles number of right-angle turns, where clockwise is +ve
     * @return new, rotated location
     */
    @SuppressWarnings("SuspiciousNameCombination")
    public DoubleCoord rotateAround(DoubleCoord centre, int rightAngles) {
        DoubleCoord offset = new DoubleCoord(x - centre.x, y - centre.y);
        while (rightAngles > 0) {
            offset = new DoubleCoord(offset.y, -offset.x);
            rightAngles--;
        }
        while (rightAngles < 0) {
            offset = new DoubleCoord(-offset.y, offset.x);
            rightAngles++;
        }
        return new DoubleCoord(centre.x + offset.x, centre.y + offset.y);
    }

    public DoubleCoord move(Direction direction, double distance) {
        return switch (direction) {
            case NORTH -> add(new DoubleCoord(0, -distance));
            case SOUTH -> add(new DoubleCoord(0, distance));
            case EAST -> add(new DoubleCoord(-distance, 0));
            case WEST -> add(new DoubleCoord(distance, 0));
        };
    }

    public DoubleCoord add(DoubleCoord coord) {
        return new DoubleCoord(this.x + coord.x, this.y + coord.y);
    }

    public DoubleCoord calcDelta(DoubleCoord coord) {
        return new DoubleCoord(coord.x - this.x, coord.y - this.y);
    }

    public Direction directionTo(DoubleCoord other) {
        double dx = x - other.x;
        double dy = y - other.y;
        if (dx == 1 && dy == 0) return Direction.WEST;
        if (dx == -1 && dy == 0) return Direction.EAST;
        if (dx == 0 && dy == 1) return Direction.NORTH;
        if (dx == 0 && dy == -1) return Direction.SOUTH;
        throw new RuntimeException("Other coordinate is not adjacent");
    }

    public DoubleCoord inverse() {
        return new DoubleCoord(-x, -y);
    }
}
