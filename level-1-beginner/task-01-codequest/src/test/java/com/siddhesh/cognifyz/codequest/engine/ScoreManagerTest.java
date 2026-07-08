package com.siddhesh.cognifyz.codequest.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScoreManagerTest {

    @Test
    void correctAnswerIncreasesScoreAndStreak() {
        ScoreManager sm = new ScoreManager(3);
        sm.recordAnswer(true, 100);
        assertEquals(100, sm.getScore());
        assertEquals(1, sm.getStreak());
    }

    @Test
    void wrongAnswerResetsStreakAndLosesLife() {
        ScoreManager sm = new ScoreManager(3);
        sm.recordAnswer(true, 100);
        sm.recordAnswer(false, 100);
        assertEquals(0, sm.getStreak());
        assertEquals(2, sm.getLives());
    }

    @Test
    void gameOverWhenLivesReachZero() {
        ScoreManager sm = new ScoreManager(1);
        sm.recordAnswer(false, 100);
        assertTrue(sm.isGameOver());
    }

    @Test
    void streakOfThreeGrantsBonusPoints() {
        ScoreManager sm = new ScoreManager(5);
        sm.recordAnswer(true, 100);
        sm.recordAnswer(true, 100);
        sm.recordAnswer(true, 100); // 3rd correct in a row triggers bonus
        assertEquals(350, sm.getScore()); // 100+100+(100+50)
    }

    @Test
    void rankReflectsAccuracyThresholds() {
        ScoreManager sm = new ScoreManager(10);
        for (int i = 0; i < 10; i++) sm.recordAnswer(true, 100);
        assertEquals("JAVA GRANDMASTER", sm.rank());
    }
}
