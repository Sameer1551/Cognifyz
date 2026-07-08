package com.siddhesh.cognifyz.patternforge.pattern;

public final class DiamondPattern implements Pattern {

    @Override
    public String name() { return "Diamond Number Pattern"; }

    @Override
    public String inputLabel() { return "Enter Rows [1-15] > "; }

    @Override
    public void generate(int rows) {
        // top half, growing
        for (int i = 1; i <= rows; i++) {
            printRow(i, 2 * rows - 1);
        }
        // bottom half, shrinking (mirrors the top, excluding the middle row)
        for (int i = rows - 1; i >= 1; i--) {
            printRow(i, 2 * rows - 1);
        }
    }

    private void printRow(int i, int width) {
        StringBuilder line = new StringBuilder();
        for (int n = 1; n <= i; n++) line.append(n);
        int padding = (width - line.length()) / 2;
        System.out.println(" ".repeat(Math.max(padding, 0)) + line);
    }
}
