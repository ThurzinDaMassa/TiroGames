package com.modulo08.tiro.games;

import com.modulo08.tiro.games.entity.Enemy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CampaignTest {
    @Test void campaignUsesFiveCombatWavesBetweenBosses() {
        assertTrue(Campaign.isBossWave(6));
        assertTrue(Campaign.isBossWave(12));
        assertTrue(Campaign.isBossWave(24));
        assertFalse(Campaign.isBossWave(5));
        assertEquals(Enemy.Type.BOSS_PRESS, Campaign.bossType(6, 24));
        assertEquals(Enemy.Type.BOSS_REACTOR, Campaign.bossType(12, 24));
        assertEquals(Enemy.Type.BOSS_FORGE, Campaign.bossType(18, 24));
        assertEquals(Enemy.Type.BOSS_TUNG, Campaign.bossType(24, 24));
    }

    @Test void invalidBossLookupFailsExplicitly() {
        assertThrows(IllegalArgumentException.class, () -> Campaign.bossType(5, 24));
    }

    @Test void everyPlayableSectorHasAName() {
        for (int wave = 1; wave <= Difficulty.IMPOSSIBLE.maxWave; wave++) {
            assertFalse(Campaign.sectorName(wave).isBlank());
            assertFalse(Campaign.sectorName(wave).contains("DESCONHECIDO"));
        }
    }

    @Test void upgradesAreOfferedEveryOtherSector() {
        assertTrue(Campaign.offersUpgradeAfter(1));
        assertFalse(Campaign.offersUpgradeAfter(2));
        assertTrue(Campaign.offersUpgradeAfter(3));
        assertFalse(Campaign.offersUpgradeAfter(6));
    }
}
