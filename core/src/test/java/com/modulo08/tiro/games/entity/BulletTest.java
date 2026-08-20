package com.modulo08.tiro.games.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BulletTest {
    @Test void updateMovesAndSynchronizesTheDamageCore() {
        Bullet bullet = new Bullet();
        bullet.init(20f, 30f, 0f, 1f, 100f, 1f, true);

        bullet.update(.5f);

        assertEquals(80f, bullet.y);
        assertEquals(72f, bullet.bounds.y);
        assertEquals(16f, bullet.bounds.height);
    }

    @Test void resetClearsPooledStateIncludingGraze() {
        Bullet bullet = new Bullet();
        bullet.init(20f, 30f, 0f, 1f, 100f, 1f, false);
        bullet.grazed = true;

        bullet.reset();

        assertFalse(bullet.active);
        assertFalse(bullet.playerOwned);
        assertFalse(bullet.grazed);
        assertEquals(0f, bullet.bounds.width);
    }

    @Test void transitionFadeCompletesOnlyAfterItsDuration() {
        Bullet bullet = new Bullet();
        bullet.init(10, 10, 0, 1, 100, 1, true);

        bullet.beginFade(.4f);
        bullet.update(.1f);
        assertTrue(bullet.fading());
        assertFalse(bullet.faded());
        assertEquals(.75f, bullet.alpha(), .001f);

        bullet.update(.3f);
        assertTrue(bullet.faded());
        assertEquals(0f, bullet.alpha(), .001f);
    }
}
