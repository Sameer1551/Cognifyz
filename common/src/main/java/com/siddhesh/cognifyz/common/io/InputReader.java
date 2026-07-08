package com.siddhesh.cognifyz.common.io;

import com.siddhesh.cognifyz.common.ui.AnsiColors;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * Wraps Scanner with validation loops so every task shares one implementation
 * of "keep asking until the input is valid" instead of six copies of it.
 */
public final class InputReader {

    private final Scanner scanner;

    public InputReader(Scanner scanner) {
        this.scanner = scanner;
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.println(AnsiColors.error("  Enter a number between " + min + " and " + max + "."));
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println(AnsiColors.error("  That isn't a valid whole number. Try again."));
            }
        }
    }

    public double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println(AnsiColors.error("  That isn't a valid number. Try again."));
            }
        }
    }

    public String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println(AnsiColors.error("  This field can't be empty."));
        }
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /** Returns null if the user submits a blank line and blanks are allowed. */
    public LocalDate readDate(String prompt, boolean allowBlank) {
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (line.isEmpty() && allowBlank) {
                return null;
            }
            try {
                return LocalDate.parse(line, fmt);
            } catch (DateTimeParseException e) {
                System.out.println(AnsiColors.error("  Use format yyyy-MM-dd, e.g. 2026-07-15."));
            }
        }
    }
}
