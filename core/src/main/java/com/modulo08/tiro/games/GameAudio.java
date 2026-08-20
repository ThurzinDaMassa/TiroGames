package com.modulo08.tiro.games;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;

/** Owns the game's small procedural sound bank and keeps noisy effects rate-limited. */
public final class GameAudio implements Disposable {
    private final Sound playerShot = sound("audio/sfx/player-shot.wav");
    private final Sound enemyShot = sound("audio/sfx/enemy-shot.wav");
    private final Sound impact = sound("audio/sfx/impact.wav");
    private final Sound explosion = sound("audio/sfx/explosion.wav");
    private final Sound pickup = sound("audio/sfx/pickup.wav");
    private final Sound shieldOn = sound("audio/sfx/shield-on.wav");
    private final Sound shieldHit = sound("audio/sfx/shield-hit.wav");
    private final Sound emp = sound("audio/sfx/emp.wav");
    private final Sound waveClear = sound("audio/sfx/wave-clear.wav");
    private final Sound bossAlert = sound("audio/sfx/boss-alert.wav");
    private final Sound uiConfirm = sound("audio/sfx/ui-confirm.wav");
    private final Music music = Gdx.audio.newMusic(Gdx.files.internal("audio/music/factory-revolt-loop.wav"));
    private boolean muted;
    private long lastImpactNanos;
    private long lastShieldHitNanos;
    private long lastExplosionNanos;

    public GameAudio() {
        music.setLooping(true);
        music.setVolume(.22f);
        music.play();
    }

    private Sound sound(String path) { return Gdx.audio.newSound(Gdx.files.internal(path)); }

    private void play(Sound sound, float volume, float pitch) {
        if (!muted) sound.play(volume, pitch, 0f);
    }

    private boolean rateLimit(long previous, long intervalNanos) {
        return System.nanoTime() - previous >= intervalNanos;
    }

    public void playerShot(boolean overload) {
        play(playerShot, overload ? .19f : .13f, overload ? .82f : MathUtils.random(.96f, 1.04f));
    }

    public void enemyShot() { play(enemyShot, .11f, MathUtils.random(.88f, 1.05f)); }

    public void impact() {
        if (!rateLimit(lastImpactNanos, 28_000_000L)) return;
        lastImpactNanos = System.nanoTime();
        play(impact, .12f, MathUtils.random(.9f, 1.12f));
    }

    public void explosion(boolean boss) {
        if (!boss && !rateLimit(lastExplosionNanos, 42_000_000L)) return;
        lastExplosionNanos = System.nanoTime();
        play(explosion, boss ? .52f : .24f, boss ? .72f : MathUtils.random(.92f, 1.15f));
    }

    public void pickup() { play(pickup, .34f, 1f); }
    public void shieldOn() { play(shieldOn, .40f, 1f); }
    public void overdrive() { play(shieldOn, .32f, .72f); }

    public void shieldHit() {
        if (!rateLimit(lastShieldHitNanos, 55_000_000L)) return;
        lastShieldHitNanos = System.nanoTime();
        play(shieldHit, .20f, MathUtils.random(.94f, 1.08f));
    }

    public void emp() { play(emp, .48f, 1f); }
    public void waveClear() { play(waveClear, .38f, 1f); }
    public void bossAlert() { play(bossAlert, .46f, 1f); }
    public void uiConfirm() { play(uiConfirm, .25f, 1f); }

    public void toggleMuted() {
        muted = !muted;
        music.setVolume(muted ? 0f : .22f);
    }

    public boolean muted() { return muted; }

    @Override public void dispose() {
        music.stop();
        music.dispose();
        playerShot.dispose(); enemyShot.dispose(); impact.dispose(); explosion.dispose(); pickup.dispose();
        shieldOn.dispose(); shieldHit.dispose(); emp.dispose(); waveClear.dispose(); bossAlert.dispose(); uiConfirm.dispose();
    }
}
