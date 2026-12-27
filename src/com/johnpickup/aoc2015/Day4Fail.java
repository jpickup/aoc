package com.johnpickup.aoc2015;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.johnpickup.util.FileUtils.getInputFilenames;

public class Day4Fail {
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
                        .collect(Collectors.toList());

                System.out.println(MD5.compute(""));
                System.out.println(MD5.compute("The quick brown fox jumps over the lazy dog"));
                System.exit(0);

                String key = lines.getFirst();

                long part1 = MD5.part1(key);
                System.out.println("Part 1: " + part1);
                long part2 = 0L;
                System.out.println("Part 2: " + part2);

            } catch (IOException e) {
                e.printStackTrace();
            }
            long end = System.currentTimeMillis();
            System.out.println("Time: " + (end - start) + "ms");
        }
    }

    /**
     * // : All variables are unsigned 32 bit and wrap modulo 2^32 when calculating
     * var int s[64], K[64]
     * var int i
     *
     * // s specifies the per-round shift amounts
     * s[ 0..15] := { 7, 12, 17, 22,  7, 12, 17, 22,  7, 12, 17, 22,  7, 12, 17, 22 }
     * s[16..31] := { 5,  9, 14, 20,  5,  9, 14, 20,  5,  9, 14, 20,  5,  9, 14, 20 }
     * s[32..47] := { 4, 11, 16, 23,  4, 11, 16, 23,  4, 11, 16, 23,  4, 11, 16, 23 }
     * s[48..63] := { 6, 10, 15, 21,  6, 10, 15, 21,  6, 10, 15, 21,  6, 10, 15, 21 }
     *
     * // Use binary integer part of the sines of integers (Radians) as constants:
     * for i from 0 to 63 do
     *     K[i] := floor(232 × abs(sin(i + 1)))
     * end for
     * // (Or just use the following precomputed table):
     * K[ 0.. 3] := { 0xd76aa478, 0xe8c7b756, 0x242070db, 0xc1bdceee }
     * K[ 4.. 7] := { 0xf57c0faf, 0x4787c62a, 0xa8304613, 0xfd469501 }
     * K[ 8..11] := { 0x698098d8, 0x8b44f7af, 0xffff5bb1, 0x895cd7be }
     * K[12..15] := { 0x6b901122, 0xfd987193, 0xa679438e, 0x49b40821 }
     * K[16..19] := { 0xf61e2562, 0xc040b340, 0x265e5a51, 0xe9b6c7aa }
     * K[20..23] := { 0xd62f105d, 0x02441453, 0xd8a1e681, 0xe7d3fbc8 }
     * K[24..27] := { 0x21e1cde6, 0xc33707d6, 0xf4d50d87, 0x455a14ed }
     * K[28..31] := { 0xa9e3e905, 0xfcefa3f8, 0x676f02d9, 0x8d2a4c8a }
     * K[32..35] := { 0xfffa3942, 0x8771f681, 0x6d9d6122, 0xfde5380c }
     * K[36..39] := { 0xa4beea44, 0x4bdecfa9, 0xf6bb4b60, 0xbebfbc70 }
     * K[40..43] := { 0x289b7ec6, 0xeaa127fa, 0xd4ef3085, 0x04881d05 }
     * K[44..47] := { 0xd9d4d039, 0xe6db99e5, 0x1fa27cf8, 0xc4ac5665 }
     * K[48..51] := { 0xf4292244, 0x432aff97, 0xab9423a7, 0xfc93a039 }
     * K[52..55] := { 0x655b59c3, 0x8f0ccc92, 0xffeff47d, 0x85845dd1 }
     * K[56..59] := { 0x6fa87e4f, 0xfe2ce6e0, 0xa3014314, 0x4e0811a1 }
     * K[60..63] := { 0xf7537e82, 0xbd3af235, 0x2ad7d2bb, 0xeb86d391 }
     *
     * // Initialize variables:
     * var int a0 := 0x67452301   // A
     * var int b0 := 0xefcdab89   // B
     * var int c0 := 0x98badcfe   // C
     * var int d0 := 0x10325476   // D
     *
     * // Pre-processing: adding a single 1 bit
     * append "1" bit to message<
     *  // Notice: the input bytes are considered as bit strings,
     *  //  where the first bit is the most significant bit of the byte.[56]
     *
     * // Pre-processing: padding with zeros
     * append "0" bit until message length in bits ≡ 448 (mod 512)
     *
     * // Notice: the two padding steps above are implemented in a simpler way
     *   //  in implementations that only work with complete bytes: append 0x80
     *   //  and pad with 0x00 bytes so that the message length in bytes ≡ 56 (mod 64).
     *
     * append original length in bits mod 264 to message
     *
     * // Process the message in successive 512-bit chunks:
     * for each 512-bit chunk of padded message do
     *     break chunk into sixteen 32-bit words M[j], 0 ≤ j ≤ 15
     *     // Initialize hash value for this chunk:
     *     var int A := a0
     *     var int B := b0
     *     var int C := c0
     *     var int D := d0
     *     // Main loop:
     *     for i from 0 to 63 do
     *         var int F, g
     *         if 0 ≤ i ≤ 15 then
     *             F := (B and C) or ((not B) and D)
     *             g := i
     *         else if 16 ≤ i ≤ 31 then
     *             F := (D and B) or ((not D) and C)
     *             g := (5×i + 1) mod 16
     *         else if 32 ≤ i ≤ 47 then
     *             F := B xor C xor D
     *             g := (3×i + 5) mod 16
     *         else if 48 ≤ i ≤ 63 then
     *             F := C xor (B or (not D))
     *             g := (7×i) mod 16
     *         // Be wary of the below definitions of a,b,c,d
     *         F := F + A + K[i] + M[g]  // M[g] must be a 32-bit block
     *         A := D
     *         D := C
     *         C := B
     *         B := B + leftrotate(F, s[i])
     *     end for
     *     // Add this chunk's hash to result so far:
     *     a0 := a0 + A
     *     b0 := b0 + B
     *     c0 := c0 + C
     *     d0 := d0 + D
     * end for
     *
     * var char digest[16] := a0 append b0 append c0 append d0 // (Output is in little-endian)
     */
    static class MD5 {
        static int[] s = new int[] {
                7, 12, 17, 22, 7, 12, 17, 22, 7, 12, 17, 22, 7, 12, 17, 22,
                5,  9, 14, 20, 5,  9, 14, 20, 5,  9, 14, 20, 5,  9, 14, 20,
                4, 11, 16, 23, 4, 11, 16, 23, 4, 11, 16, 23, 4, 11, 16, 23,
                6, 10, 15, 21, 6, 10, 15, 21, 6, 10, 15, 21, 6, 10, 15, 21 };

        static int[] K = new int[] {
                0xd76aa478, 0xe8c7b756, 0x242070db, 0xc1bdceee,
                0xf57c0faf, 0x4787c62a, 0xa8304613, 0xfd469501,
                0x698098d8, 0x8b44f7af, 0xffff5bb1, 0x895cd7be,
                0x6b901122, 0xfd987193, 0xa679438e, 0x49b40821,
                0xf61e2562, 0xc040b340, 0x265e5a51, 0xe9b6c7aa,
                0xd62f105d, 0x02441453, 0xd8a1e681, 0xe7d3fbc8,
                0x21e1cde6, 0xc33707d6, 0xf4d50d87, 0x455a14ed,
                0xa9e3e905, 0xfcefa3f8, 0x676f02d9, 0x8d2a4c8a,
                0xfffa3942, 0x8771f681, 0x6d9d6122, 0xfde5380c,
                0xa4beea44, 0x4bdecfa9, 0xf6bb4b60, 0xbebfbc70,
                0x289b7ec6, 0xeaa127fa, 0xd4ef3085, 0x04881d05,
                0xd9d4d039, 0xe6db99e5, 0x1fa27cf8, 0xc4ac5665,
                0xf4292244, 0x432aff97, 0xab9423a7, 0xfc93a039,
                0x655b59c3, 0x8f0ccc92, 0xffeff47d, 0x85845dd1,
                0x6fa87e4f, 0xfe2ce6e0, 0xa3014314, 0x4e0811a1,
                0xf7537e82, 0xbd3af235, 0x2ad7d2bb, 0xeb86d391};
        static String compute(String input) {
            int a0 = 0x67452301;   // A
            int b0 = 0xefcdab89;   // B
            int c0 = 0x98badcfe;   // C
            int d0 = 0x10325476;   // D
            char[] inputChars = input.toCharArray();
            int padding = 64 - (inputChars.length % 64);
            char[] paddedChars = Arrays.copyOf(inputChars, inputChars.length + padding);

            long originalLengthBits = input.length() * 8L;

            paddedChars[inputChars.length] = (char)0x00;
            for (int i = 1; i < padding; i++) {
                paddedChars[inputChars.length + i] = (char) 0x00;
            }

            paddedChars[paddedChars.length-8] = (char)((originalLengthBits & 0xFFL));
            paddedChars[paddedChars.length-7] = (char)((originalLengthBits & 0xFF00L) >> 8);
            paddedChars[paddedChars.length-6] = (char)((originalLengthBits & 0xFF0000L) >> 16);
            paddedChars[paddedChars.length-5] = (char)((originalLengthBits & 0xFF000000L) >> 24);
            paddedChars[paddedChars.length-4] = (char)((originalLengthBits & 0xFF00000000L) >> 32);
            paddedChars[paddedChars.length-3] = (char)((originalLengthBits & 0xFF0000000000L) >> 40);
            paddedChars[paddedChars.length-2] = (char)((originalLengthBits & 0xFF000000000000L) >> 48);
            paddedChars[paddedChars.length-1] = (char)((originalLengthBits & 0xFF00000000000000L) >> 56);

            int chunkIdx = 0;
            while (chunkIdx < paddedChars.length) {
                byte[] chunkBytes = new byte[64];
                for (int i = 0; i < 64; i++) {
                    chunkBytes[i]=(byte)paddedChars[chunkIdx + i];
                }
                chunkIdx += 64;

                int[] M = new int[16];
                M[0] = chunkBytes[0] | (chunkBytes[1] >> 8) | (chunkBytes[2] >> 16) | (chunkBytes[3] >> 24);
                M[1] = chunkBytes[4] | (chunkBytes[5] >> 8) | (chunkBytes[6] >> 16) | (chunkBytes[7] >> 24);
                M[2] = chunkBytes[8] | (chunkBytes[9] >> 8) | (chunkBytes[10] >> 16) | (chunkBytes[11] >> 24);
                M[3] = chunkBytes[12] | (chunkBytes[13] >> 8) | (chunkBytes[14] >> 16) | (chunkBytes[15] >> 24);
                M[4] = chunkBytes[16] | (chunkBytes[17] >> 8) | (chunkBytes[18] >> 16) | (chunkBytes[19] >> 24);
                M[5] = chunkBytes[20] | (chunkBytes[21] >> 8) | (chunkBytes[22] >> 16) | (chunkBytes[23] >> 24);
                M[6] = chunkBytes[24] | (chunkBytes[25] >> 8) | (chunkBytes[26] >> 16) | (chunkBytes[27] >> 24);
                M[7] = chunkBytes[28] | (chunkBytes[29] >> 8) | (chunkBytes[30] >> 16) | (chunkBytes[31] >> 24);
                M[8] = chunkBytes[32] | (chunkBytes[33] >> 8) | (chunkBytes[34] >> 16) | (chunkBytes[35] >> 24);
                M[9] = chunkBytes[36] | (chunkBytes[37] >> 8) | (chunkBytes[38] >> 16) | (chunkBytes[39] >> 24);
                M[10] = chunkBytes[40] | (chunkBytes[41] >> 8) | (chunkBytes[42] >> 16) | (chunkBytes[43] >> 24);
                M[11] = chunkBytes[44] | (chunkBytes[45] >> 8) | (chunkBytes[46] >> 16) | (chunkBytes[47] >> 24);
                M[12] = chunkBytes[48] | (chunkBytes[49] >> 8) | (chunkBytes[50] >> 16) | (chunkBytes[51] >> 24);
                M[13] = chunkBytes[52] | (chunkBytes[53] >> 8) | (chunkBytes[54] >> 16) | (chunkBytes[55] >> 24);
                M[14] = chunkBytes[56] | (chunkBytes[57] >> 8) | (chunkBytes[58] >> 16) | (chunkBytes[59] >> 24);
                M[15] = chunkBytes[60] | (chunkBytes[61] >> 8) | (chunkBytes[62] >> 16) | (chunkBytes[63] >> 24);

                int A = a0;
                int B = b0;
                int C = c0;
                int D = d0;

                for (int i = 0 ; i < 64; i++) {
                    int F;
                    int g;
                    if (i <= 15) {
                        F = (B & C) | (~B & D);
                        g = i;
                    } else if (i <= 31) {
                        F = (D & B) | (~D & C);
                        g = (5 * i + 1) % 16;
                    } else if (i <= 47) {
                        F = B ^ C ^ D;
                        g = (3 * i + 5) % 16;
                    } else  {
                        F = C ^ (B | ~D);
                        g = (7*i) % 16;
                    }
                    F = F + A + K[i] + M[g];
                    A = D;
                    D = C;
                    C = B;
                    B = B + Integer.rotateLeft(F, s[i]);
                }
                a0 += A;
                b0 += B;
                c0 += C;
                d0 += D;
            }
            return String.format("%08x", a0) +
                String.format("%08x", b0) +
                String.format("%08x", c0) +
                String.format("%08x", d0);
        }

        public static long part1(String key) {
            long result = 1;
            while (startsWithFiveZeros(compute(key+result))) result++;
            return result;
        }

        private static boolean startsWithFiveZeros(String s) {
            return s.startsWith("00000");
        }
    }
}
