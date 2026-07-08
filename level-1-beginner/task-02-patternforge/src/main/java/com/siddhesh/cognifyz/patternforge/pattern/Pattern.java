package com.siddhesh.cognifyz.patternforge.pattern;

/** Every pattern implements this — polymorphic dispatch from the menu, no giant switch of print logic. */
public interface Pattern {
    String name();

    /** The prompt shown to the user for this pattern's single numeric input. Each pattern owns its own wording. */
    String inputLabel();

    /** Renders the pattern. `value` means exactly what inputLabel() says it means — no hidden reinterpretation. */
    void generate(int value);
}
