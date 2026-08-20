package com.modulo08.tiro.games.entity;

import com.badlogic.gdx.graphics.Color;

public class Spark {
    public float x, y, vx, vy, life, maxLife, size;
    public final Color color = new Color();

    public Spark(float x, float y, float vx, float vy, float life, float size, Color color) {
        this.x = x; this.y = y; this.vx = vx; this.vy = vy;
        this.life = this.maxLife = life; this.size = size; this.color.set(color);
    }
}
