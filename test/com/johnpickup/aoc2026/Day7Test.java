package com.johnpickup.aoc2026;

import com.johnpickup.util.DoubleCoord;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.junit.Assert.assertThat;

public class Day7Test {

    @Test
    public void testDuplicateDefinitionsInference() {
        // Clear any previous state
        Day7.Location.locations.clear();
        Day7.Location.allDefinitions.clear();
        
        // Create a simple case:
        // JHH is between HNJ and WQG
        // JHH is between X and WQG
        // HNJ is at 100,200
        // WQG is at 300,400
        // Therefore X should equal HNJ = 100,200
        
        new Day7.KnownLocation("HNJ", new DoubleCoord(100, 200));
        new Day7.KnownLocation("WQG", new DoubleCoord(300, 400));
        new Day7.BetweenLocation("JHH", "HNJ", "WQG");
        new Day7.BetweenLocation("JHH", "X", "WQG");
        
        // X should be inferred
        new Day7.InferredLocation("X");
        
        // Run inference
        Day7.Location.inferMoreLocations();
        
        // Check X was inferred
        Day7.Location x = Day7.Location.byName("X");
        assertThat("X should exist", x, is(notNullValue()));
        
        DoubleCoord xCoord = x.calculate();
        assertThat("X should be calculated", xCoord, is(notNullValue()));
        assertThat("X should equal HNJ", xCoord, is(equalTo(new DoubleCoord(100, 200))));
    }
    
    @Test
    public void testDuplicateDefinitionsInferenceComplex() {
        // Clear any previous state
        Day7.Location.locations.clear();
        Day7.Location.allDefinitions.clear();
        
        // A is at 0,0
        // B is at 100,100
        // C is at 200,0
        // M is between A and B => M = (50, 50)
        // M is between C and D => D = A + B - C = 0 + 100 - 200, 0 + 100 - 0 = (-100, 100)
        
        new Day7.KnownLocation("A", new DoubleCoord(0, 0));
        new Day7.KnownLocation("B", new DoubleCoord(100, 100));
        new Day7.KnownLocation("C", new DoubleCoord(200, 0));
        new Day7.BetweenLocation("M", "A", "B");
        new Day7.BetweenLocation("M", "C", "D");
        
        new Day7.InferredLocation("D");
        
        Day7.Location.inferMoreLocations();
        
        Day7.Location d = Day7.Location.byName("D");
        assertThat("D should exist", d, is(notNullValue()));
        
        DoubleCoord dCoord = d.calculate();
        assertThat("D should be calculated", dCoord, is(notNullValue()));
        assertThat("D.x should be -100", dCoord.getX(), is(equalTo(-100.0)));
        assertThat("D.y should be 100", dCoord.getY(), is(equalTo(100.0)));
    }
}
