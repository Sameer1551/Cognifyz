package com.siddhesh.cognifyz.codequest.ui;

import com.siddhesh.cognifyz.codequest.engine.ScoreManager;
import com.siddhesh.cognifyz.codequest.model.Difficulty;
import com.siddhesh.cognifyz.codequest.model.Player;
import com.siddhesh.cognifyz.codequest.model.Question;
import com.siddhesh.cognifyz.common.ui.AnsiColors;
import com.siddhesh.cognifyz.common.ui.Banner;
import com.siddhesh.cognifyz.common.ui.Symbols;

public final class GameUI {

    public void printHeader() {
        Banner.print("CODEQUEST", "JAVA DEVELOPER CHALLENGE");
    }

    public void printQuestion(int index, int total, Question q) {
        System.out.println();
        System.out.println(Symbols.HEAVY_RULE);
        System.out.println(AnsiColors.bold("QUESTION " + index + " / " + total));
        System.out.println();
        System.out.println(q.getPrompt());
        System.out.println();
        char label = 'A';
        for (String option : q.getOptions()) {
            System.out.println("  " + label + ". " + option);
            label++;
        }
        System.out.println(Symbols.HEAVY_RULE);
    }

    public void printOutcome(boolean correct, Question q, ScoreManager score) {
        if (correct) {
            System.out.println(AnsiColors.success(Symbols.OK + " CORRECT!"));
        } else {
            System.out.println(AnsiColors.error(Symbols.FAIL + " WRONG. Correct answer: " + q.correctAnswerLabel()));
        }
        System.out.println("Score: " + score.getScore() + "   Streak: " + score.getStreak()
                + "   Lives: " + "\u2665 ".repeat(Math.max(score.getLives(), 0)).trim());
    }

    public void printSummary(Player player, Difficulty difficulty, ScoreManager score) {
        int maxScore = score.getTotalCount() * difficulty.getPointsPerQuestion();
        System.out.println();
        Banner.print("GAME COMPLETE",
                "Player     " + player.getName(),
                "Score      " + score.getScore() + " / " + maxScore,
                "Correct    " + score.getCorrectCount() + " / " + score.getTotalCount(),
                String.format("Accuracy   %.1f%%", score.accuracy()),
                "Rank       " + score.rank());
    }
}
