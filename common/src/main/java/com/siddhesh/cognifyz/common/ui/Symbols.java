package com.siddhesh.cognifyz.common.ui;

/** Consistent status glyphs used across every task's console output. */
public final class Symbols {
    public static final String OK    = "[\u2713]"; // [✓]
    public static final String FAIL  = "[\u2717]"; // [✗]
    public static final String WARN  = "[!]";
    public static final String INPUT = "[>]";
    public static final String RULE  = "\u2500".repeat(56); // ─────
    public static final String HEAVY_RULE = "\u2501".repeat(56); // ━━━━━

    private Symbols() {}
}
