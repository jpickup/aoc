package com.johnpickup.mark;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * --- Part Two ---
 * 
 * Watching over your shoulder as you work, one of The Historians asks if you
 * took the effects of resonant harmonics into your calculations.
 * 
 * Whoops!
 * 
 * After updating your model, it turns out that an antinode occurs at any grid
 * position exactly in line with at least two antennas of the same frequency,
 * regardless of distance. This means that some of the new antinodes will occur
 * at the position of each antenna (unless that antenna is the only one of its
 * frequency).
 * 
 * So, these three T-frequency antennas now create many antinodes:
 *
 * T....#....
 * ...T......
 * .T....#...
 * .........#
 * ..#.......
 * ..........
 * ...#......
 * ..........
 * ....#.....
 * ..........
 *
 * In fact, the three T-frequency antennas are all exactly in line with two
 * antennas, so they are all also antinodes! This brings the total number of
 * antinodes in the above example to 9.
 * 
 * The original example now has 34 antinodes, including the antinodes that
 * appear on every antenna:
 *
 * ##....#....#
 * .#.#....0...
 * ..#.#0....#.
 * ..##...0....
 * ....0....#..
 * .#...#A....#
 * ...#..#.....
 * #....#.#....
 * ..#.....A...
 * ....#....A..
 * .#........#.
 * ...#......##
 *
 * Calculate the impact of the signal using this updated model. How many unique
 * locations within the bounds of the map contain an antinode?
 */
public class Day8b {

	public static void main(String[] args) {
		long time = System.currentTimeMillis();
//		long answer = solve(Day8Inputs.exampleLines);
//		System.out.println("Example result: " + answer + ", Actual: 34 " + (answer == 34 ? "(correct)" : "(wrong)") + " " + (System.currentTimeMillis() - time) + "ms");
		time = System.currentTimeMillis();
		long answer = solve(Day8Inputs.puzzleLines);
		System.out.println("Puzzle result: " + answer + ", Actual: 809 " + (answer == 809 ? "(correct)" : "(wrong)") + " " + (System.currentTimeMillis() - time) + "ms");
	}

	static long solve(String puzzleLines) {
		Set<Point> antinodes = new HashSet<>();

		Map<Character, List<Point>> antennas = new HashMap<>();
		String[] lines = puzzleLines.split("\r\n");
		for (int x = 0; x < lines.length; x++) {
			for (int y = 0; y < lines[x].length(); y++) {
				if (lines[x].charAt(y) != '.') {
					antennas.computeIfAbsent(lines[x].charAt(y), k -> new ArrayList<>()).add(new Point(x, y));
				}
			}
		}
		
		for (List<Point> points : antennas.values()) {
			int len = points.size();
			for (int i = 0; i < len; i++) {
				Point first = points.remove(0);
				for (Point second : points) {
					calc(first, second, antinodes, lines.length);
				}
			}
		}
		
		return antinodes.size();
	}
	
	static void calc(Point first, Point second, Set<Point> antinodes, int size) {
		int dx = second.x - first.x;
		int dy = second.y - first.y;
		Point point = first;
		do {
			antinodes.add(point);
			point = new Point(point.x - dx, point.y - dy);
		} while (inMap(point, size));
		point = second;
		do {
			antinodes.add(point);
			point = new Point(point.x + dx, point.y + dy);
		} while (inMap(point, size));
	}
	
	static boolean inMap(Point point, int size) {
		return point.x >= 0 && point.x < size && point.y >= 0 && point.y < size;
	}
	
	static class Point {
		int x, y;
		Point(int x, int y) {
			this.x = x;
			this.y = y;
		}
		@Override
		public int hashCode() {
			return Objects.hash(x, y);
		}
		@Override
		public boolean equals(Object obj) {
			Point other = (Point) obj;
			return x == other.x && y == other.y;
		}
	}
}
