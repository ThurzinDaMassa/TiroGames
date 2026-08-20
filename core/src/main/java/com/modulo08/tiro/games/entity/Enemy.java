package com.modulo08.tiro.games.entity;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;

public class Enemy {
    public enum Type {
        WORKER(false, 100, "OPERÁRIO"),
        SENTINEL(false, 250, "SENTINELA"),
        UNSTABLE(false, 150, "INSTÁVEL"),
        SAW_DRONE(false, 300, "DRONE-SERRA"),
        ARMORED(false, 420, "BLINDADO"),
        JAMMER(false, 360, "INTERFERIDOR"),
        BOSS_PRESS(true, 5000, "PRENSA-MÃE 404"),
        BOSS_REACTOR(true, 6500, "REATOR HEXAGONAL"),
        BOSS_FORGE(true, 7000, "GUARDIÃO DA FORJA"),
        BOSS_TUNG(true, 10000, "TUNG TUNG TUNG SAHUR");

        public final boolean boss;
        public final int score;
        public final String label;

        Type(boolean boss, int score, String label) {
            this.boss = boss;
            this.score = score;
            this.label = label;
        }
    }
    public final Type type;
    public final Texture texture;
    public float x, y, formationY, width, height, hp, maxHp, shootTimer, hitFlash, warning;
    public final float animationSeed;
    public int patternStep;
    public boolean alive = true;
    public final Rectangle bounds = new Rectangle();

    public Enemy(Type type, Texture texture, float x, float y, float width, float height, float hp) {
        this.type = type; this.texture = texture; this.x = x; this.y = y;
        this.formationY = y; this.width = width; this.height = height; this.hp = hp; this.maxHp = hp;
        animationSeed = (x * .037f + y * .019f) % 6.28318f;
        bounds.set(x, y, width, height);
    }

    public void sync() {
        if (type.boss) bounds.set(x + width * .17f, y + height * .12f, width * .66f, height * .72f);
        else bounds.set(x + width * .22f, y + height * .18f, width * .56f, height * .58f);
    }
    public int score() { return type.score; }
    public boolean isBoss() { return type.boss; }
}
