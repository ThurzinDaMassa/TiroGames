package com.modulo08.tiro.games;

/** Prevents the menu click held across a state transition from becoming a gameplay shot. */
public final class FireInputGate {
    private boolean mouseArmed;

    public boolean updateMouse(boolean pressed) {
        if (!pressed) mouseArmed = true;
        return mouseArmed && pressed;
    }

    public boolean mouseArmed() { return mouseArmed; }
}
