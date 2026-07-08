package com.siddhesh.cognifyz.patternforge;

import com.siddhesh.cognifyz.common.io.InputReader;
import com.siddhesh.cognifyz.common.ui.AnsiColors;
import com.siddhesh.cognifyz.common.ui.Banner;
import com.siddhesh.cognifyz.patternforge.pattern.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

public final class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        InputReader input = new InputReader(scanner);

        Map<Integer, Pattern> patterns = new LinkedHashMap<>();
        patterns.put(1, new NumberPyramid());
        patterns.put(2, new FloydTriangle());
        patterns.put(3, new PascalTriangle());
        patterns.put(4, new PalindromePyramid());
        patterns.put(5, new DiamondPattern());
        patterns.put(6, new MultiplicationPattern());

        Banner.print("PATTERN FORGE", "NUMBER PATTERN VISUALIZER");

        boolean running = true;
        while (running) {
            System.out.println("\nChoose Pattern\n");
            for (Map.Entry<Integer, Pattern> entry : patterns.entrySet()) {
                System.out.println("[" + entry.getKey() + "] " + entry.getValue().name());
            }
            System.out.println("[0] Exit");

            int choice = input.readInt("\nSelect > ", 0, patterns.size());
            if (choice == 0) {
                running = false;
                continue;
            }

            Pattern selected = patterns.get(choice);
            int value = input.readInt(selected.inputLabel(), 1, 15);

            System.out.println();
            selected.generate(value);

            System.out.println(AnsiColors.success("\nPattern generated successfully."));
            System.out.println("Pattern    : " + selected.name());
            System.out.println("Value      : " + value);
        }

        System.out.println("\nGoodbye!");
    }
}
