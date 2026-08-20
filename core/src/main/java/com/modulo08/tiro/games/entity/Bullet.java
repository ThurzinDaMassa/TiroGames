package com.modulo08.tiro.games.entity;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Pool;

public class Bullet implements Pool.Poolable {
    public float x, y, dx, dy, speed, damage, age, visualPhase;
    private float fadeRemaining, fadeDuration;
    public boolean active, playerOwned, grazed;
    public final Rectangle bounds = new Rectangle();

    public void init(float x, float y, float dx, float dy, float speed, float damage, boolean playerOwned) {
        this.x = x; this.y = y; this.dx = dx; this.dy = dy;
        this.speed = speed; this.damage = damage; this.playerOwned = playerOwned; active = true;
        visualPhase = (x * .071f + y * .037f) % 6.28318f;
        syncBounds();
    }

    public void update(float delta) {
        age += delta;
        x += dx * speed * delta; y += dy * speed * delta;
        if (fadeDuration > 0f) fadeRemaining = Math.max(0f, fadeRemaining - delta);
        syncBounds();
    }

    public void beginFade(float duration) {
        if (fadeDuration > 0f) return;
        fadeDuration = Math.max(.01f, duration);
        fadeRemaining = fadeDuration;
    }

    public boolean fading() { return fadeDuration > 0f; }
    public boolean faded() { return fadeDuration > 0f && fadeRemaining <= 0f; }
    public float alpha() { return fading() ? fadeRemaining / fadeDuration : 1f; }

    private void syncBounds() {
        // Energy tails are visual only; damage comes from the bright central core.
        if (playerOwned) bounds.set(x - 2, y - 8, 4, 16);
        else bounds.set(x - 2, y - 6, 4, 12);
    }

    @Override public void reset() {
        x = y = dx = dy = speed = damage = age = visualPhase = fadeRemaining = fadeDuration = 0;
        active = false; playerOwned = false; grazed = false; bounds.set(0, 0, 0, 0);
    }
}
