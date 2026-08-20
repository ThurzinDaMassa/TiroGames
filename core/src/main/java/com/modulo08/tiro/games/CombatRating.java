package com.modulo08.tiro.games;

/**
 * Pure gameplay rules for score chains. Keeping this independent from rendering and input
 * makes balance changes deterministic and easy to test.
 */
public final class CombatRating {
    public static final float CHAIN_DURATION = 2.6f;
    private static final int MAX_CHAIN = 12;

    private int chain;
    private int bestChain;
    private float remaining;

    public void update(float delta) {
        remaining = Math.max(0f, remaining - Math.max(0f, delta));
        if (remaining == 0f) chain = 0;
    }

    public int registerKill(int baseScore) {
        chain = Math.min(MAX_CHAIN, chain + 1);
        bestChain = Math.max(bestChain, chain);
        remaining = CHAIN_DURATION;
        return Math.max(0, baseScore) * multiplier();
    }

    public int registerGraze() {
        if (chain > 0) remaining = Math.min(CHAIN_DURATION, remaining + .3f);
        return 25 * multiplier();
    }

    public void breakChain() {
        chain = 0;
        remaining = 0f;
    }

    public int multiplier() {
        return 1 + chain / 3;
    }

    public int chain() { return chain; }
    public int bestChain() { return bestChain; }
    public float remainingRatio() { return remaining / CHAIN_DURATION; }
}
