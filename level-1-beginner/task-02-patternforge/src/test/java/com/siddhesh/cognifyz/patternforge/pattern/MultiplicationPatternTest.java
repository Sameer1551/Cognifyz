package com.siddhesh.cognifyz.patternforge.pattern;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class MultiplicationPatternTest {

    @Test
    void generatesTenLinesForGivenBase() {
        String output = capture(() -> new MultiplicationPattern().generate(7));
        assertEquals(10, output.strip().lines().count());
        assertTrue(output.contains("7 x 1"));
        assertTrue(output.contains("7 x 10 = 70"));
    }

    @Test
    void inputLabelDescribesABaseNumberNotRows() {
        assertTrue(new MultiplicationPattern().inputLabel().toLowerCase().contains("base"));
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
