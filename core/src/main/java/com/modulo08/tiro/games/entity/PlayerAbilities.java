package com.modulo08.tiro.games.entity;

import com.badlogic.gdx.math.MathUtils;

/** Deterministic ability resources, independent from rendering and input. */
public final class PlayerAbilities {
    public static final float MAX_SHIELD = 100f;
    public static final float SHIELD_DURATION = 4f;
    public static final int MAX_EMP = 2;

    private float shieldCharge = MAX_SHIELD;
    private float shieldTime;
    private float shieldDuration = SHIELD_DURATION;
    private int empCharges = 1;

    public void update(float delta) {
        shieldTime = Math.max(0f, shieldTime - Math.max(0f, delta));
    }

    public boolean activateShield() {
        if (shieldActive() || shieldCharge < MAX_SHIELD) return false;
        shieldCharge = 0f;
        shieldTime = shieldDuration;
        return true;
    }

    public boolean useEmp() {
        if (empCharges <= 0) return false;
        empCharges--;
        return true;
    }

    public void chargeShield(float amount) {
        if (!shieldActive()) shieldCharge = MathUtils.clamp(shieldCharge + Math.max(0f, amount), 0f, MAX_SHIELD);
    }

    public void addEmp() { empCharges = Math.min(MAX_EMP, empCharges + 1); }
    public void upgradeShieldDuration() { shieldDuration = Math.min(9f, shieldDuration + .75f); }

    public boolean shieldActive() { return shieldTime > 0f; }
    public float shieldCharge() { return shieldCharge; }
    public float shieldTime() { return shieldTime; }
    public float shieldRatio() { return shieldActive() ? shieldTime / shieldDuration : shieldCharge / MAX_SHIELD; }
    public float shieldDuration() { return shieldDuration; }
    public int empCharges() { return empCharges; }
}
