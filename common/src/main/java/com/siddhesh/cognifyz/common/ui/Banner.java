package com.siddhesh.cognifyz.common.ui;

/**
 * Draws the boxed header used by every app in the portfolio. Width is computed
 * from the longest supplied line, so the box always aligns regardless of title
 * length — no hand-counted ASCII art to maintain in six different places.
 */
public final class Banner {

    private Banner() {}

    public static void print(String... lines) {
        int width = 0;
        for (String line : lines) {
            width = Math.max(width, line.length());
        }
        width += 4; // 2 spaces padding each side

        String top = "\u2554" + "\u2550".repeat(width) + "\u2557";
        String bottom = "\u255A" + "\u2550".repeat(width) + "\u255D";

        System.out.println(AnsiColors.CYAN + top);
        for (String line : lines) {
            int pad = width - line.length();
            int left = pad / 2;
            int right = pad - left;
            System.out.println("\u2551" + " ".repeat(left) + AnsiColors.BOLD + line
                    + AnsiColors.RESET + AnsiColors.CYAN + " ".repeat(right) + "\u2551");
        }
        System.out.println(bottom + AnsiColors.RESET);
    }
}
