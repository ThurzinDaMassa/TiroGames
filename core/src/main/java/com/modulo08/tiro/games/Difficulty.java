package com.modulo08.tiro.games;

public enum Difficulty {
    EASY("FÁCIL", .82f, .72f, 1.30f, 2, 12, 72, .46f, .85f, 18, 0, .80f),
    NORMAL("NORMAL", 1f, 1f, 1f, 4, 24, 96, .34f, 1f, 24, 0, 1f),
    HARD("DIFÍCIL", 1.38f, 1.32f, .60f, 12, 56, 174, .20f, 1.65f, 30, 2, 1.72f),
    IMPOSSIBLE("IMPOSSÍVEL", 1.92f, 1.76f, .31f, 20, 96, 290, .10f, 3.00f, 36, 3, 2.75f);

    public final String label;
    public final float formationSpeed;
    public final float bulletSpeed;
    public final float shotInterval;
    public final int maxEnemyBullets;
    public final int maxBossBullets;
    public final int bossHp;
    public final float pickupChance;
    public final float scoreMultiplier;
    public final int maxWave;
    public final int formationBonus;
    public final float enemyHpMultiplier;

    Difficulty(String label, float formationSpeed, float bulletSpeed, float shotInterval,
               int maxEnemyBullets, int maxBossBullets, int bossHp, float pickupChance,
               float scoreMultiplier, int maxWave, int formationBonus, float enemyHpMultiplier) {
        this.label = label;
        this.formationSpeed = formationSpeed;
        this.bulletSpeed = bulletSpeed;
        this.shotInterval = shotInterval;
        this.maxEnemyBullets = maxEnemyBullets;
        this.maxBossBullets = maxBossBullets;
        this.bossHp = bossHp;
        this.pickupChance = pickupChance;
        this.scoreMultiplier = scoreMultiplier;
        this.maxWave = maxWave;
        this.formationBonus = formationBonus;
        this.enemyHpMultiplier = enemyHpMultiplier;
    }

    public Difficulty next() { return values()[(ordinal() + 1) % values().length]; }
    public Difficulty previous() { return values()[(ordinal() + values().length - 1) % values().length]; }
}
