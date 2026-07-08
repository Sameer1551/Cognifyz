package com.siddhesh.cognifyz.codequest;

import com.siddhesh.cognifyz.codequest.data.QuestionBank;
import com.siddhesh.cognifyz.codequest.engine.ScoreManager;
import com.siddhesh.cognifyz.codequest.model.Difficulty;
import com.siddhesh.cognifyz.codequest.model.Player;
import com.siddhesh.cognifyz.codequest.model.Question;
import com.siddhesh.cognifyz.codequest.ui.GameUI;
import com.siddhesh.cognifyz.common.io.InputReader;

import java.util.List;
import java.util.Scanner;

public final class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        InputReader input = new InputReader(scanner);
        GameUI ui = new GameUI();

        ui.printHeader();
        String name = input.readNonEmptyString("Player Name: ");
        Player player = new Player(name);

        boolean playAgain = true;
        while (playAgain) {
            System.out.println();
            System.out.println("Select Difficulty");
            System.out.println("[1] Beginner");
            System.out.println("[2] Intermediate");
            System.out.println("[3] Advanced");
            int choice = input.readInt("> ", 1, 3);

            Difficulty difficulty = switch (choice) {
                case 1 -> Difficulty.BEGINNER;
                case 2 -> Difficulty.INTERMEDIATE;
                default -> Difficulty.ADVANCED;
            };

            runRound(difficulty, player, ui, input);

            String again = input.readLine("\nPlay again? (y/n) > ");
            playAgain = again.equalsIgnoreCase("y");
        }

        System.out.println("\nThanks for playing, " + player.getName() + "!");
    }

    private static void runRound(Difficulty difficulty, Player player, GameUI ui, InputReader input) {
        List<Question> questions = QuestionBank.forDifficulty(difficulty);
        ScoreManager score = new ScoreManager(difficulty.getStartingLives());

        for (int i = 0; i < questions.size(); i++) {
            if (score.isGameOver()) {
                System.out.println("\nOut of lives! Ending round early.");
                break;
            }
            Question q = questions.get(i);
            ui.printQuestion(i + 1, questions.size(), q);

            int answerIndex = input.readInt("Your Answer (1-4) > ", 1, 4) - 1;
            boolean correct = q.isCorrect(answerIndex);
            score.recordAnswer(correct, difficulty.getPointsPerQuestion());
            ui.printOutcome(correct, q, score);
        }

        ui.printSummary(player, difficulty, score);
    }
}
