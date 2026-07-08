package com.siddhesh.cognifyz.patternforge.pattern;

public final class PascalTriangle implements Pattern {

    @Override
    public String name() { return "Pascal's Triangle"; }

    @Override
    public String inputLabel() { return "Enter Rows [1-15] > "; }

    @Override
    public void generate(int rows) {
        long[][] triangle = new long[rows][];
        int width = rows * 4;

        for (int i = 0; i < rows; i++) {
            triangle[i] = new long[i + 1];
            triangle[i][0] = 1;
            triangle[i][i] = 1;
            for (int j = 1; j < i; j++) {
                triangle[i][j] = triangle[i - 1][j - 1] + triangle[i - 1][j];
            }
        }

        for (long[] row : triangle) {
            StringBuilder line = new StringBuilder();
            for (long value : row) {
                line.append(String.format("%-4d", value));
            }
            int padding = (width - line.length()) / 2;
            System.out.println(" ".repeat(Math.max(padding, 0)) + line.toString().stripTrailing());
        }
    }
}
