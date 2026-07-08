package com.siddhesh.cognifyz.tempx;

import com.siddhesh.cognifyz.common.io.InputReader;
import com.siddhesh.cognifyz.common.ui.Banner;

import java.util.Scanner;

public final class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        InputReader input = new InputReader(scanner);

        Banner.print("TEMPX", "TEMPERATURE CONVERSION UTILITY");

        boolean running = true;
        while (running) {
            System.out.println("\nSelect Conversion\n");
            System.out.println("[1] Celsius    -> Fahrenheit");
            System.out.println("[2] Fahrenheit -> Celsius");
            System.out.println("[0] Exit");

            int choice = input.readInt("\nSelect > ", 0, 2);
            if (choice == 0) {
                running = false;
                continue;
            }

            double value = input.readDouble("Enter Temperature > ");

            double celsius;
            double fahrenheit;
            String formula;

            if (choice == 1) {
                celsius = value;
                fahrenheit = TemperatureConverter.celsiusToFahrenheit(value);
                formula = "F = (C x 9/5) + 32";
            } else {
                fahrenheit = value;
                celsius = TemperatureConverter.fahrenheitToCelsius(value);
                formula = "C = (F - 32) x 5/9";
            }

            System.out.println();
            Banner.print("CONVERSION RESULT",
                    String.format("%.2f %s", choice == 1 ? celsius : fahrenheit, choice == 1 ? "C" : "F"),
                    "|",
                    String.format("%.2f %s", choice == 1 ? fahrenheit : celsius, choice == 1 ? "F" : "C"));

            System.out.println("\nFormula: " + formula);
            System.out.println("Classification: " + TemperatureClassifier.classify(celsius));
        }

        System.out.println("\nGoodbye!");
    }
}
