package com.modulo08.tiro.games.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnemyTypeTest {
    @Test void onlyBossVariantsAreMarkedAsBosses() {
        assertFalse(Enemy.Type.WORKER.boss);
        assertFalse(Enemy.Type.SAW_DRONE.boss);
        assertFalse(Enemy.Type.ARMORED.boss);
        assertFalse(Enemy.Type.JAMMER.boss);
        assertTrue(Enemy.Type.BOSS_PRESS.boss);
        assertTrue(Enemy.Type.BOSS_REACTOR.boss);
        assertTrue(Enemy.Type.BOSS_FORGE.boss);
        assertTrue(Enemy.Type.BOSS_TUNG.boss);
    }

    @Test void laterBossesAwardMoreScore() {
        assertTrue(Enemy.Type.BOSS_FORGE.score > Enemy.Type.BOSS_PRESS.score);
        assertTrue(Enemy.Type.BOSS_TUNG.score > Enemy.Type.BOSS_FORGE.score);
    }
}
