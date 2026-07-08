package com.siddhesh.cognifyz.tempx;

public final class TemperatureClassifier {

    private TemperatureClassifier() {}

    /** Classification always operates on the Celsius value regardless of input direction. */
    public static String classify(double celsius) {
        if (celsius < 0) {
            return "FREEZING";
        } else if (celsius <= 15) {
            return "COLD";
        } else if (celsius <= 25) {
            return "MODERATE";
        } else if (celsius <= 35) {
            return "WARM";
        } else {
            return "HOT";
        }
    }
}
