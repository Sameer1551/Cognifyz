package com.siddhesh.cognifyz.patternforge.pattern;

public final class FloydTriangle implements Pattern {

    @Override
    public String name() { return "Floyd's Triangle"; }

    @Override
    public String inputLabel() { return "Enter Rows [1-15] > "; }

    @Override
    public void generate(int rows) {
        int current = 1;
        for (int i = 1; i <= rows; i++) {
            StringBuilder line = new StringBuilder();
            for (int j = 0; j < i; j++) {
                line.append(String.format("%-3d", current));
                current++;
            }
            System.out.println(line.toString().stripTrailing());
        }
    }
}
