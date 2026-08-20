package com.modulo08.tiro.games;

/** Permanent upgrades chosen between campaign waves. */
public enum UpgradeType {
    HEALTH("NÚCLEO REFORÇADO", "+1 de vida máxima e cura 1 ponto", "VIDA"),
    DAMAGE("MUNIÇÃO PERFURANTE", "+35% de dano dos disparos", "DANO"),
    CADENCE("CÂMARA ACELERADA", "+12% de cadência de tiro", "CADÊNCIA"),
    SPEED("TURBINAS VETORIAIS", "+24 de velocidade de movimento", "VELOCIDADE"),
    SHIELD("MALHA HEXAGONAL", "+0,75 s de duração do escudo", "ESCUDO");

    public final String title;
    public final String description;
    public final String shortLabel;

    UpgradeType(String title, String description, String shortLabel) {
        this.title = title;
        this.description = description;
        this.shortLabel = shortLabel;
    }
}
