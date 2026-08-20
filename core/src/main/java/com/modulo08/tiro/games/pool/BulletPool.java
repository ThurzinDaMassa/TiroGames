package com.modulo08.tiro.games.pool;

import com.badlogic.gdx.utils.Pool;
import com.modulo08.tiro.games.entity.Bullet;

public class BulletPool extends Pool<Bullet> {
    public BulletPool() { super(64, 512); }
    @Override protected Bullet newObject() { return new Bullet(); }
}
