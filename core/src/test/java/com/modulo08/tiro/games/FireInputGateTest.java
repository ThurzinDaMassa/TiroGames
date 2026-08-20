package com.modulo08.tiro.games;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FireInputGateTest {
    @Test void heldMenuClickDoesNotFireUntilItHasBeenReleased() {
        FireInputGate gate = new FireInputGate();

        assertFalse(gate.updateMouse(true));
        assertFalse(gate.updateMouse(true));
        assertFalse(gate.updateMouse(false));
        assertTrue(gate.mouseArmed());
        assertTrue(gate.updateMouse(true));
    }
}
