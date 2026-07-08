package com.siddhesh.cognifyz.patternforge.pattern;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class PascalTriangleTest {

    @Test
    void singleRowIsJustOne() {
        String output = capture(() -> new PascalTriangle().generate(1));
        assertTrue(output.trim().equals("1"));
    }

    @Test
    void fifthRowContainsBinomialCoefficients() {
        String output = capture(() -> new PascalTriangle().generate(5));
        String lastLine = output.strip().lines().toList().get(4).trim();
        // Row 5 (0-indexed row 4) of Pascal's triangle: 1 4 6 4 1
        assertTrue(lastLine.replaceAll("\\s+", " ").contains("1 4 6 4 1"));
    }

    private interface Runnable2 { void run(); }

    private String capture(Runnable2 action) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(buffer));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString();
    }
}
