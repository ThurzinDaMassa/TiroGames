package com.modulo08.tiro.games.state;

import com.badlogic.gdx.utils.Array;

/** Owns states and supports overlays such as pause without leaking abandoned gameplay states. */
public class StateMachine {
    private final Array<GameState> stack = new Array<>(false, 4);

    /** Replaces the entire flow, disposing every state that is no longer reachable. */
    public void set(GameState next) {
        if (next == null) throw new IllegalArgumentException("next state cannot be null");
        if (current() != null) current().exit();
        disposeStack();
        stack.add(next);
        next.enter();
    }

    /** Opens a temporary overlay while preserving the state below it. */
    public void push(GameState overlay) {
        if (overlay == null) throw new IllegalArgumentException("overlay state cannot be null");
        if (current() != null) current().exit();
        stack.add(overlay);
        overlay.enter();
    }

    /** Closes the current overlay and resumes the state below it. */
    public void pop() {
        if (stack.size <= 1) return;
        GameState removed = stack.pop();
        removed.exit();
        removed.dispose();
        current().enter();
    }

    public boolean isCurrent(GameState state) { return current() == state; }
    public GameState current() { return stack.size == 0 ? null : stack.peek(); }
    public void render(float delta) { if (current() != null) current().render(delta); }
    public void resize(int width, int height) { if (current() != null) current().resize(width, height); }

    public void dispose() {
        if (current() != null) current().exit();
        disposeStack();
    }

    private void disposeStack() {
        while (stack.size > 0) stack.pop().dispose();
    }
}
