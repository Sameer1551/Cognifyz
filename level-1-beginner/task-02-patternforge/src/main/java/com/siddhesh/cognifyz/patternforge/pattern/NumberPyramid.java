package com.siddhesh.cognifyz.patternforge.pattern;

public final class NumberPyramid implements Pattern {

    @Override
    public String name() { return "Number Pyramid"; }

    @Override
    public String inputLabel() { return "Enter Rows [1-15] > "; }

    @Override
    public void generate(int rows) {
        int width = rows * 3; // reserve enough room for 2-digit numbers at the widest row
        for (int i = 1; i <= rows; i++) {
            StringBuilder line = new StringBuilder();
            for (int n = 1; n <= i; n++) {
                line.append(String.format("%-3d", n));
            }
            int padding = (width - line.length()) / 2;
            System.out.println(" ".repeat(Math.max(padding, 0)) + line.toString().stripTrailing());
        }
    }
}
