package com.siddhesh.cognifyz.common.io;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class InputReaderTest {

    private InputReader readerFor(String simulatedInput) {
        Scanner scanner = new Scanner(new ByteArrayInputStream(simulatedInput.getBytes()));
        return new InputReader(scanner);
    }

    @Test
    void readIntRejectsOutOfRangeThenAcceptsValidValue() {
        InputReader reader = readerFor("50\n3\n");
        assertEquals(3, reader.readInt("> ", 1, 4));
    }

    @Test
    void readIntRejectsNonNumericThenAcceptsValidValue() {
        InputReader reader = readerFor("abc\n7\n");
        assertEquals(7, reader.readInt("> ", 1, 10));
    }

    @Test
    void readDateParsesIsoFormat() {
        InputReader reader = readerFor("2026-07-15\n");
        assertEquals(LocalDate.of(2026, 7, 15), reader.readDate("> ", false));
    }

    @Test
    void readDateAllowsBlankWhenPermitted() {
        InputReader reader = readerFor("\n");
        assertNull(reader.readDate("> ", true));
    }

    @Test
    void readNonEmptyStringRejectsBlankThenAcceptsValue() {
        InputReader reader = readerFor("\nHello\n");
        assertEquals("Hello", reader.readNonEmptyString("> "));
    }
}
