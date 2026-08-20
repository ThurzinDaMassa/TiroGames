package com.modulo08.tiro.games.entity;

import com.badlogic.gdx.math.Rectangle;

public class Player {
    public float x = 238, y = 85, width = 64, height = 64;
    public int hp = 3, maxHp = 3;
    public float damage = 1f;
    public float fireCadence = .135f;
    public float moveSpeed = 285f;
    public float fireCooldown, invulnerable, overload, lean, recoil, thrust;
    public boolean overloadActive;
    public final PlayerAbilities abilities = new PlayerAbilities();
    public final Rectangle bounds = new Rectangle();

    public void upgradeHealth() {
        if (maxHp < 6) maxHp++;
        hp = Math.min(maxHp, hp + 1);
    }

    public void upgradeDamage() { damage = Math.min(3.5f, damage + .35f); }
    public void upgradeCadence() { fireCadence = Math.max(.065f, fireCadence * .88f); }
    public void upgradeSpeed() { moveSpeed = Math.min(410f, moveSpeed + 24f); }
    /** Only the bright central cockpit is vulnerable, as expected in a bullet-hell game. */
    public void sync() { bounds.set(x + 22, y + 18, 20, 28); }
}
