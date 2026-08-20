package com.modulo08.tiro.games.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.modulo08.tiro.games.TiroGamesMain;

public abstract class BaseState implements GameState {
    protected final TiroGamesMain game;
    private final Vector3 pointer = new Vector3();
    private int previousPointerX = Integer.MIN_VALUE;
    private int previousPointerY = Integer.MIN_VALUE;

    protected BaseState(TiroGamesMain game) { this.game = game; }
    @Override public void enter() {}
    @Override public void exit() {}
    @Override public void resize(int width, int height) {}
    @Override public void dispose() {}

    protected void clear() {
        Gdx.gl.glClearColor(0.01f, 0.02f, 0.035f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }

    protected void background(float offset) {
        game.batch.begin();
        game.batch.setColor(0.72f, 0.82f, 0.92f, 1f);
        game.batch.draw(game.assets.background, 0, offset, TiroGamesMain.WORLD_WIDTH, TiroGamesMain.WORLD_HEIGHT);
        game.batch.draw(game.assets.background, 0, offset + TiroGamesMain.WORLD_HEIGHT, TiroGamesMain.WORLD_WIDTH, TiroGamesMain.WORLD_HEIGHT);
        game.batch.setColor(Color.WHITE);
        game.batch.end();
    }

    protected boolean clicked(Rectangle r) {
        if (!Gdx.input.justTouched()) return false;
        updatePointer();
        return r.contains(pointer.x, pointer.y);
    }

    protected boolean hovered(Rectangle r) {
        updatePointer();
        return r.contains(pointer.x, pointer.y);
    }

    /** Mouse hover changes selection only after actual pointer movement, preserving keyboard navigation. */
    protected boolean pointerMoved() {
        int x = Gdx.input.getX();
        int y = Gdx.input.getY();
        boolean moved = x != previousPointerX || y != previousPointerY;
        previousPointerX = x;
        previousPointerY = y;
        return moved;
    }

    private void updatePointer() {
        pointer.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        game.viewport.unproject(pointer);
    }
}
