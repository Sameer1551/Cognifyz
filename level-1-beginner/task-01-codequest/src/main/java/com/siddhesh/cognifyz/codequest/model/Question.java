package com.siddhesh.cognifyz.codequest.model;

import java.util.List;

public final class Question {
    private final String prompt;
    private final List<String> options; // exactly 4, index 0..3 == A..D
    private final int correctIndex;

    public Question(String prompt, List<String> options, int correctIndex) {
        if (options.size() != 4) {
            throw new IllegalArgumentException("Question must have exactly 4 options.");
        }
        this.prompt = prompt;
        this.options = options;
        this.correctIndex = correctIndex;
    }

    public String getPrompt() { return prompt; }
    public List<String> getOptions() { return options; }

    public boolean isCorrect(int chosenIndex) {
        return chosenIndex == correctIndex;
    }

    public String correctAnswerLabel() {
        return String.valueOf((char) ('A' + correctIndex));
    }
}
