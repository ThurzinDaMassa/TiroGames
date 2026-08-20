package com.modulo08.tiro.games.entity;

public class Explosion {
    public final float x, y, size;
    public float age;
    public final float duration;

    public Explosion(float x, float y, float size) {
        this.x = x; this.y = y; this.size = size;
        duration = .46f;
    }

    public int frame(int frameCount) {
        return Math.min(frameCount - 1, (int)(age / duration * frameCount));
    }
}
