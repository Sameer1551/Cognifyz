package com.siddhesh.cognifyz.patternforge.pattern;

public final class PalindromePyramid implements Pattern {

    @Override
    public String name() { return "Palindrome Pyramid"; }

    @Override
    public String inputLabel() { return "Enter Rows [1-15] > "; }

    @Override
    public void generate(int rows) {
        int width = 2 * rows - 1;
        for (int i = 1; i <= rows; i++) {
            StringBuilder line = new StringBuilder();
            for (int n = i; n >= 1; n--) line.append(n);
            for (int n = 2; n <= i; n++) line.append(n);
            int padding = (width - line.length()) / 2;
            System.out.println(" ".repeat(Math.max(padding, 0)) + line);
        }
    }
}
