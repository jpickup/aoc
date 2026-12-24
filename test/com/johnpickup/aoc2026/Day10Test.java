package com.johnpickup.aoc2026;

import com.johnpickup.util.*;
import org.junit.Test;

import java.util.*;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

public class Day10Test {

    @Test
    public void testSimpleRobotMaze() {
        // Create a simple test case: robot at (1,1) needs to reach shelter at (1,3)
        // Grid:
        // #####
        // #@..#
        // #...#  
        // #.S.#
        // #####
        
        List<String> lines = Arrays.asList(
            "#####",
            "#@..#",
            "#...#",
            "#.S.#",
            "#####"
        );
        
        CharGrid grid = new CharGrid(lines);
        
        // Single robot test
        Coord robot = new Coord(1, 1);
        Coord shelter = new Coord(2, 3);
        
        Day10.RobotSolver solver = new Day10.RobotSolver(robot, shelter, grid);
        long cost = solver.lowestCost();
        
        // Manhattan distance is 3 (1 right, 2 down), and there's a clear path
        assertThat("Robot should reach shelter in 3 moves", cost, is(equalTo(3L)));
    }
    
    @Test
    public void testMultiRobotSimultaneousMovement() {
        // Test that delta_g returns 1 for simultaneous movement
        List<String> lines = Arrays.asList(
            "#########",
            "#@..#@..#",
            "#...#...#",
            "#.S.#.S.#",
            "#########"
        );
        
        CharGrid grid = new CharGrid(lines);
        Map<Coord, Set<List<Coord>>> routesByRobot = new HashMap<>();
        
        Coord robot1 = new Coord(1, 1);
        Coord robot2 = new Coord(5, 1);
        Coord shelter1 = new Coord(2, 3);
        Coord shelter2 = new Coord(6, 3);
        
        // Get routes for each robot
        Day10.RobotSolver solver1 = new Day10.RobotSolver(robot1, shelter1, grid);
        Set<List<Coord>> routes1 = solver1.findRoutes();
        routesByRobot.put(robot1, routes1);
        
        Day10.RobotSolver solver2 = new Day10.RobotSolver(robot2, shelter2, grid);
        Set<List<Coord>> routes2 = solver2.findRoutes();
        routesByRobot.put(robot2, routes2);
        
        Day10.MazeSolver mazeSolver = new Day10.MazeSolver(grid, routesByRobot);
        mazeSolver.init();
        
        List<List<Coord>> path = mazeSolver.solve();
        
        // Both robots need 3 moves each, but they move simultaneously
        // So total should be 3 moves, not 6
        assertThat("Path length should be number of simultaneous moves", 
                   path.size() - 1, is(equalTo(3))); // -1 because path includes initial state
    }
}
