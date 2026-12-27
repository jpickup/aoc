package com.johnpickup.aoc2015;

import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day8 {
    static boolean isTest;
    public static void main(String[] args) {
        List<String> inputFilenames = getInputFilenames(new Object(){});
        for (String inputFilename : inputFilenames) {
            
            long start = System.currentTimeMillis();
            System.out.println(inputFilename);
            isTest = inputFilename.contains("test");
            try (Stream<String> stream = Files.lines(Paths.get(inputFilename))) {
                List<String> lines = stream
                        .filter(s -> !s.isEmpty())
                        .toList();

                List<EscapedString> escapedStrings = lines.stream().map(EscapedString::new).toList();

                long part1 = escapedStrings.stream().map(EscapedString::part1).reduce(0L, Long::sum);
                System.out.println("Part 1: " + part1);
                long part2 = escapedStrings.stream().map(EscapedString::part2).reduce(0L, Long::sum);
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    @RequiredArgsConstructor
    static class EscapedString {
        final String input;

        public long part1() {
            return input.length() - unescapedOutput().length();
        }

        private String unescapedOutput() {
            String out = removeOuterQuotes(input);
            out = removeEscapes(out);
            return out;
        }

        private String removeOuterQuotes(String s) {
            String o = s.substring(1); // chop initial "
            o = o.substring(0, o.length()-1);
            return o;
        }

        private String removeEscapes(String s) {
            StringBuilder sb = new StringBuilder();
            for (int idx = 0; idx < s.length(); idx++) {
                if (s.charAt(idx) == '\\') {
                    if (s.charAt(idx+1) == '\\') {  // escaped backslash
                        sb.append('\\');
                        idx++;
                    }
                    else if (s.charAt(idx+1) == '"') {  // escaped quote
                        sb.append('"');
                        idx++;
                    }
                    else if (s.charAt(idx+1) == 'x') {  // escaped hex
                        char d1 = s.charAt(idx+2);
                        char d2 = s.charAt(idx+3);
                        int hexValue = (d1 - '0') * 16 + (d2 - '0');
                        char ch = (char)hexValue;
                        sb.append(ch);
                        idx+=3;
                    }
                } else {
                    sb.append(s.charAt(idx));
                }
            }
            return sb.toString();
        }

        public long part2() {
            return escapedOutput().length() - input.length();
        }

        private String escapedOutput() {
            String out = addEscapes(input);
            out = addOuterQuotes(out);;
            return out;
        }

        private String addEscapes(String s) {
            StringBuilder result = new StringBuilder();

            for (int idx = 0; idx < s.length(); idx++) {
                if (s.charAt(idx) == '\"') {
                    result.append("\\\"");
                } else if (s.charAt(idx) == '\\') {
                    result.append("\\\\");
                }
                else {
                    result.append(s.charAt(idx));
                }
            }

            return result.toString();
        }

        private String addOuterQuotes(String s) {
            return "\"" + s + "\"";
        }
    }
}
