package com.siddhesh.cognifyz.codequest.model;

public enum Difficulty {
    BEGINNER(100, 3),
    INTERMEDIATE(150, 3),
    ADVANCED(200, 2);

    private final int pointsPerQuestion;
    private final int startingLives;

    Difficulty(int pointsPerQuestion, int startingLives) {
        this.pointsPerQuestion = pointsPerQuestion;
        this.startingLives = startingLives;
    }

    public int getPointsPerQuestion() { return pointsPerQuestion; }
    public int getStartingLives() { return startingLives; }
}
