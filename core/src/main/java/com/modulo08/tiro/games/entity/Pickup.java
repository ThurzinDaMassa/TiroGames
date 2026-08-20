package com.modulo08.tiro.games.entity;

public final class Pickup {
    public enum Type {
        OVERLOAD("O"), SHIELD("S"), REPAIR("+"), EMP("X");

        public final String symbol;
        Type(String symbol) { this.symbol = symbol; }
    }

    public final Type type;
    public float x, y;

    public Pickup(Type type, float x, float y) {
        this.type = type;
        this.x = x;
        this.y = y;
    }
}
