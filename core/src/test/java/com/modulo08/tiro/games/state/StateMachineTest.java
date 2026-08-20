package com.modulo08.tiro.games.state;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class StateMachineTest {
    @Test void setDisposesTheStateItReplaces() {
        StateMachine machine = new StateMachine();
        FakeState first = new FakeState();
        FakeState second = new FakeState();

        machine.set(first);
        machine.set(second);

        assertEquals(1, first.exits);
        assertEquals(1, first.disposals);
        assertSame(second, machine.current());
    }

    @Test void overlayPreservesThenResumesTheUnderlyingState() {
        StateMachine machine = new StateMachine();
        FakeState gameplay = new FakeState();
        FakeState pause = new FakeState();

        machine.set(gameplay);
        machine.push(pause);
        assertEquals(1, gameplay.exits);
        assertEquals(0, gameplay.disposals);

        machine.pop();

        assertEquals(1, pause.disposals);
        assertEquals(2, gameplay.entries);
        assertSame(gameplay, machine.current());
    }

    private static final class FakeState implements GameState {
        int entries;
        int exits;
        int disposals;

        @Override public void enter() { entries++; }
        @Override public void render(float delta) {}
        @Override public void resize(int width, int height) {}
        @Override public void exit() { exits++; }
        @Override public void dispose() { disposals++; }
    }
}
