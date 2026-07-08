package com.siddhesh.cognifyz.tempx;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TemperatureClassifierTest {

    @ParameterizedTest
    @CsvSource({
            "-10, FREEZING",
            "0, COLD",
            "15, COLD",
            "16, MODERATE",
            "25, MODERATE",
            "26, WARM",
            "35, WARM",
            "36, HOT"
    })
    void classifyReturnsCorrectBand(double celsius, String expected) {
        assertEquals(expected, TemperatureClassifier.classify(celsius));
    }
}
