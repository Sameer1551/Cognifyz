package com.siddhesh.cognifyz.tempx;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TemperatureConverterTest {

    private static final double DELTA = 0.001;

    @ParameterizedTest
    @CsvSource({
            "0, 32",
            "100, 212",
            "-40, -40",
            "37, 98.6"
    })
    void celsiusToFahrenheitMatchesKnownValues(double celsius, double expectedFahrenheit) {
        assertEquals(expectedFahrenheit, TemperatureConverter.celsiusToFahrenheit(celsius), DELTA);
    }

    @ParameterizedTest
    @CsvSource({
            "32, 0",
            "212, 100",
            "-40, -40",
            "98.6, 37"
    })
    void fahrenheitToCelsiusMatchesKnownValues(double fahrenheit, double expectedCelsius) {
        assertEquals(expectedCelsius, TemperatureConverter.fahrenheitToCelsius(fahrenheit), DELTA);
    }

    @Test
    void roundTripConversionReturnsOriginalValue() {
        double original = 21.5;
        double roundTripped = TemperatureConverter.fahrenheitToCelsius(
                TemperatureConverter.celsiusToFahrenheit(original));
        assertEquals(original, roundTripped, DELTA);
    }
}
