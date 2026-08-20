package com.modulo08.tiro.games;

import com.modulo08.tiro.games.entity.Enemy;

/** Central campaign map so progression, UI and tests share the same rules. */
public final class Campaign {
    public static final int WAVES_PER_BOSS = 6;
    public static final int DEFAULT_MAX_WAVE = 24;

    private Campaign() {}

    public static boolean isBossWave(int wave) {
        return wave > 0 && wave % WAVES_PER_BOSS == 0;
    }

    /** Field upgrades are intentionally offered every other cleared sector, starting with sector one. */
    public static boolean offersUpgradeAfter(int clearedWave) {
        return clearedWave > 0 && (clearedWave & 1) == 1;
    }

    public static Enemy.Type bossType(int wave, int finalWave) {
        if (!isBossWave(wave)) throw new IllegalArgumentException("Wave " + wave + " is not a boss wave");
        if (wave == finalWave) return Enemy.Type.BOSS_TUNG;
        return switch ((wave / WAVES_PER_BOSS - 1) % 3) {
            case 0 -> Enemy.Type.BOSS_PRESS;
            case 1 -> Enemy.Type.BOSS_REACTOR;
            default -> Enemy.Type.BOSS_FORGE;
        };
    }

    public static String sectorName(int wave) {
        int slot = (wave - 1) % WAVES_PER_BOSS;
        if (slot == 5) return "CÂMARA DO CHEFE";
        return switch (slot) {
            case 0 -> "LINHA DE MONTAGEM";
            case 1 -> "CÂMARA DE SEGURANÇA";
            case 2 -> "CORREDOR DAS SERRAS";
            case 3 -> "NÚCLEO DE PRODUÇÃO";
            default -> "PROTOCOLO DE CERCO";
        };
    }
}
