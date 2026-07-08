package com.siddhesh.cognifyz.patternforge.pattern;

public final class MultiplicationPattern implements Pattern {

    @Override
    public String name() { return "Multiplication Table"; }

    @Override
    public String inputLabel() { return "Enter Base Number [1-15] > "; }

    @Override
    public void generate(int baseNumber) {
        for (int i = 1; i <= 10; i++) {
            System.out.printf("%2d x %-2d = %d%n", baseNumber, i, baseNumber * i);
        }
    }
}
