package com.johnpickup.mark;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * --- Day 8: Resonant Collinearity ---
 * 
 * You find yourselves on the roof of a top-secret Easter Bunny installation.
 * 
 * While The Historians do their thing, you take a look at the familiar huge
 * antenna. Much to your surprise, it seems to have been reconfigured to emit a
 * signal that makes people 0.1% more likely to buy Easter Bunny brand Imitation
 * Mediocre Chocolate as a Christmas gift! Unthinkable!
 * 
 * Scanning across the city, you find that there are actually many such
 * antennas. Each antenna is tuned to a specific frequency indicated by a single
 * lowercase letter, uppercase letter, or digit. You create a map (your puzzle
 * input) of these antennas. For example:
 *
 * ............
 * ........0...
 * .....0......
 * .......0....
 * ....0.......
 * ......A.....
 * ............
 * ............
 * ........A...
 * .........A..
 * ............
 * ............
 *
 * The signal only applies its nefarious effect at specific antinodes based on
 * the resonant frequencies of the antennas. In particular, an antinode occurs
 * at any point that is perfectly in line with two antennas of the same
 * frequency - but only when one of the antennas is twice as far away as the
 * other. This means that for any pair of antennas with the same frequency,
 * there are two antinodes, one on either side of them.
 * 
 * So, for these two antennas with frequency a, they create the two antinodes
 * marked with #:
 *
 * ..........
 * ...#......
 * ..........
 * ....a.....
 * ..........
 * .....a....
 * ..........
 * ......#...
 * ..........
 * ..........
 *
 * Adding a third antenna with the same frequency creates several more
 * antinodes. It would ideally add four antinodes, but two are off the right
 * side of the map, so instead it adds only two:
 *
 * ..........
 * ...#......
 * #.........
 * ....a.....
 * ........a.
 * .....a....
 * ..#.......
 * ......#...
 * ..........
 * ..........
 *
 * Antennas with different frequencies don't create antinodes; A and a count as
 * different frequencies. However, antinodes can occur at locations that contain
 * antennas. In this diagram, the lone antenna with frequency capital A creates
 * no antinodes but has a lowercase-a-frequency antinode at its location:
 *
 * ..........
 * ...#......
 * #.........
 * ....a.....
 * ........a.
 * .....a....
 * ..#.......
 * ......A...
 * ..........
 * ..........
 *
 * The first example has antennas with two different frequencies, so the
 * antinodes they create look like this, plus an antinode overlapping the
 * topmost A-frequency antenna:
 *
 * ......#....#
 * ...#....0...
 * ....#0....#.
 * ..#....0....
 * ....0....#..
 * .#....A.....
 * ...#........
 * #......#....
 * ........A...
 * .........A..
 * ..........#.
 * ..........#.
 *
 * Because the topmost A-frequency antenna overlaps with a 0-frequency antinode,
 * there are 14 total unique locations that contain an antinode within the
 * bounds of the map.
 * 
 * Calculate the impact of the signal. How many unique locations within the
 * bounds of the map contain an antinode?
 */
public class Day8a {

	public static void main(String[] args) {
		long time = System.currentTimeMillis();
		//long answer = solve(Day8Inputs.exampleLines);
		//System.out.println("Example result: " + answer + ", Actual: 14 " + (answer == 14 ? "(correct)" : "(wrong)") + " " + (System.currentTimeMillis() - time) + "ms");
		time = System.currentTimeMillis();
		long answer = solve(Day8Inputs.puzzleLines);
		System.out.println("Puzzle result: " + answer + ", Actual: 214 " + (answer == 214 ? "(correct)" : "(wrong)") + " " + (System.currentTimeMillis() - time) + "ms");
	}

	static long solve(String puzzleLines) {
		Map<Character, List<Point>> antennas = new HashMap<>();
		String[] lines = puzzleLines.split("\r\n");
		for (int x = 0; x < lines.length; x++) {
			for (int y = 0; y < lines[x].length(); y++) {
				if (lines[x].charAt(y) != '.') {
					antennas.computeIfAbsent(lines[x].charAt(y), k -> new ArrayList<>()).add(new Point(x, y));
				}
			}
		}
		
		Set<Point> antinodes = new HashSet<>();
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
		Point point = new Point(first.x - dx, first.y - dy);
		if (inMap(point, size)) antinodes.add(point);
		point = new Point(second.x + dx, second.y + dy);
		if (inMap(point, size)) antinodes.add(point);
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
