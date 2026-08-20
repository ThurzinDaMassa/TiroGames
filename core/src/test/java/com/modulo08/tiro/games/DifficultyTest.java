package com.modulo08.tiro.games;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DifficultyTest {
    @Test void navigationWrapsInBothDirections() {
        assertEquals(Difficulty.EASY, Difficulty.IMPOSSIBLE.next());
        assertEquals(Difficulty.IMPOSSIBLE, Difficulty.EASY.previous());
    }

    @Test void harderModesIncreaseRiskAndReward() {
        assertTrue(Difficulty.HARD.bulletSpeed > Difficulty.NORMAL.bulletSpeed);
        assertTrue(Difficulty.HARD.maxEnemyBullets > Difficulty.NORMAL.maxEnemyBullets);
        assertTrue(Difficulty.HARD.scoreMultiplier > Difficulty.NORMAL.scoreMultiplier);
        assertTrue(Difficulty.IMPOSSIBLE.maxWave > Difficulty.HARD.maxWave);
        assertTrue(Difficulty.IMPOSSIBLE.enemyHpMultiplier > Difficulty.HARD.enemyHpMultiplier);
        assertTrue(Difficulty.EASY.scoreMultiplier < Difficulty.NORMAL.scoreMultiplier);
    }
}
