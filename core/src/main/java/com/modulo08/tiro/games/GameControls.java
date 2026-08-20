package com.modulo08.tiro.games;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;

/** Persistent, remappable gameplay controls. Menu navigation deliberately stays on arrows/enter. */
public final class GameControls {
    public enum Action {
        MOVE_UP("MOVER PARA CIMA", Input.Keys.W),
        MOVE_DOWN("MOVER PARA BAIXO", Input.Keys.S),
        MOVE_LEFT("MOVER À ESQUERDA", Input.Keys.A),
        MOVE_RIGHT("MOVER À DIREITA", Input.Keys.D),
        FIRE("DISPARAR", Input.Keys.SPACE),
        PRECISION("MODO PRECISÃO", Input.Keys.CONTROL_LEFT),
        OVERDRIVE("SOBRECARGA", Input.Keys.SHIFT_LEFT),
        SHIELD("ESCUDO", Input.Keys.Q),
        EMP("PULSO EMP", Input.Keys.X),
        PAUSE("PAUSAR", Input.Keys.P);

        public final String label;
        public final int defaultKey;

        Action(String label, int defaultKey) {
            this.label = label;
            this.defaultKey = defaultKey;
        }
    }

    private final Preferences preferences;
    private final int[] keys = new int[Action.values().length];

    public GameControls(Preferences preferences) {
        this.preferences = preferences;
        for (Action action : Action.values()) {
            keys[action.ordinal()] = preferences.getInteger(prefKey(action), action.defaultKey);
        }
    }

    public int key(Action action) { return keys[action.ordinal()]; }
    public boolean pressed(Action action) { return Gdx.input.isKeyPressed(key(action)); }
    public boolean justPressed(Action action) { return Gdx.input.isKeyJustPressed(key(action)); }

    /** Assigns the key and swaps a conflicting action instead of silently creating ambiguous controls. */
    public void bind(Action action, int keycode) {
        int oldKey = key(action);
        for (Action other : Action.values()) {
            if (other != action && key(other) == keycode) {
                keys[other.ordinal()] = oldKey;
                preferences.putInteger(prefKey(other), oldKey);
                break;
            }
        }
        keys[action.ordinal()] = keycode;
        preferences.putInteger(prefKey(action), keycode).flush();
    }

    public void resetDefaults() {
        for (Action action : Action.values()) {
            keys[action.ordinal()] = action.defaultKey;
            preferences.putInteger(prefKey(action), action.defaultKey);
        }
        preferences.flush();
    }

    public String keyName(Action action) {
        int key = key(action);
        if (key == Input.Keys.SPACE) return "ESPAÇO";
        if (key == Input.Keys.CONTROL_LEFT) return "CTRL ESQ";
        if (key == Input.Keys.CONTROL_RIGHT) return "CTRL DIR";
        if (key == Input.Keys.SHIFT_LEFT) return "SHIFT ESQ";
        if (key == Input.Keys.SHIFT_RIGHT) return "SHIFT DIR";
        String name = Input.Keys.toString(key);
        if (name == null || name.isBlank()) return "TECLA " + key(action);
        return name.toUpperCase();
    }

    public String hudKeyName(Action action) {
        String name = keyName(action).replace(" ESQ", "").replace(" DIR", "");
        return name.length() <= 5 ? name : name.substring(0, 5);
    }

    private String prefKey(Action action) { return "control." + action.name(); }
}
