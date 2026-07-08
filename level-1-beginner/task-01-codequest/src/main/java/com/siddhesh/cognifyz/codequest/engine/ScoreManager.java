package com.siddhesh.cognifyz.codequest.engine;

public final class ScoreManager {

    private int score = 0;
    private int streak = 0;
    private int correctCount = 0;
    private int totalCount = 0;
    private int lives;

    public ScoreManager(int startingLives) {
        this.lives = startingLives;
    }

    public void recordAnswer(boolean correct, int pointsPerQuestion) {
        totalCount++;
        if (correct) {
            correctCount++;
            streak++;
            int streakBonus = (streak >= 3) ? pointsPerQuestion / 2 : 0; // bonus every streak of 3+
            score += pointsPerQuestion + streakBonus;
        } else {
            streak = 0;
            lives--;
        }
    }

    public boolean isGameOver() { return lives <= 0; }

    public int getScore() { return score; }
    public int getStreak() { return streak; }
    public int getLives() { return lives; }
    public int getCorrectCount() { return correctCount; }
    public int getTotalCount() { return totalCount; }

    public double accuracy() {
        return totalCount == 0 ? 0.0 : (correctCount * 100.0) / totalCount;
    }

    /** Conditional logic (objective requirement): rank derived purely from if/else chain. */
    public String rank() {
        double acc = accuracy();
        if (acc >= 90) {
            return "JAVA GRANDMASTER";
        } else if (acc >= 75) {
            return "JAVA EXPERT";
        } else if (acc >= 50) {
            return "JAVA EXPLORER";
        } else if (acc >= 25) {
            return "JAVA APPRENTICE";
        } else {
            return "JAVA NOVICE";
        }
    }
}
