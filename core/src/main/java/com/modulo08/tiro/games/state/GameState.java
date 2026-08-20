package com.modulo08.tiro.games.state;

import com.badlogic.gdx.utils.Disposable;

public interface GameState extends Disposable {
    void enter();
    void render(float delta);
    void resize(int width, int height);
    void exit();
}
