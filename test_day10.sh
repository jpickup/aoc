#!/bin/bash
cd /Volumes/Users/john/Development/AdventOfCode
javac -cp "lib/*" -processor lombok.launch.AnnotationProcessorHider\$AnnotationProcessor -d out/production src/com/johnpickup/util/*.java src/com/johnpickup/aoc2026/Day10.java 2>&1 | grep -v WARNING
java -cp "lib/*:out/production:resources" com.johnpickup.aoc2026.Day10
