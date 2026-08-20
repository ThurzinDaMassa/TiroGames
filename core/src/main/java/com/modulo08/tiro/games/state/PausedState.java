package com.modulo08.tiro.games.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.modulo08.tiro.games.TiroGamesMain;
import com.modulo08.tiro.games.GameControls;
import com.modulo08.tiro.games.ui.Ui;

public class PausedState extends BaseState {
    private final PlayingState playing;
    private final Rectangle resume = new Rectangle(100, 455, 340, 62);
    private final Rectangle controls = new Rectangle(100, 375, 340, 58);
    private final Rectangle restart = new Rectangle(100, 295, 340, 58);
    private final Rectangle menu = new Rectangle(100, 215, 340, 58);
    private final Rectangle exit = new Rectangle(100, 135, 340, 58);
    private int selection;
    public PausedState(TiroGamesMain game, PlayingState playing) { super(game); this.playing = playing; }

    @Override public void render(float delta) {
        playing.drawScene();
        game.shapes.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        game.shapes.setColor(0, 0, 0, .78f); game.shapes.rect(0, 0, 540, 960); game.shapes.end();
        Ui.textCentered(game, "SISTEMA PAUSADO", 270, 650, 2.2f, Ui.CYAN);
        Ui.textCentered(game, playing.progressLabel(), 270, 600, .85f, Color.LIGHT_GRAY);
        Ui.textCentered(game, game.controls.hudKeyName(GameControls.Action.SHIELD) + " ESCUDO   ·   "
            + game.controls.hudKeyName(GameControls.Action.EMP) + " EMP   ·   "
            + game.controls.hudKeyName(GameControls.Action.OVERDRIVE) + " SOBRECARGA", 270, 555, .58f, Ui.GREEN);
        updateSelection();
        Ui.button(game, resume, "CONTINUAR", Ui.CYAN, selection == 0 || hovered(resume));
        Ui.button(game, controls, "CONTROLES", Ui.GREEN, selection == 1 || hovered(controls));
        Ui.button(game, restart, "REINICIAR", Ui.ORANGE, selection == 2 || hovered(restart));
        Ui.button(game, menu, "MENU PRINCIPAL", Color.GRAY, selection == 3 || hovered(menu));
        Ui.button(game, exit, "SAIR DO JOGO", Ui.RED, selection == 4 || hovered(exit));
        boolean enter = Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
        if (clicked(resume) || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || (enter && selection == 0)) game.states.pop();
        else if (clicked(controls) || (enter && selection == 1)) game.states.push(new ControlsState(game));
        else if (clicked(restart) || (enter && selection == 2)) game.states.set(new PlayingState(game, playing.difficulty()));
        else if (clicked(menu) || (enter && selection == 3)) game.states.set(new MenuState(game));
        else if (clicked(exit) || (enter && selection == 4)) Gdx.app.exit();
    }

    private void updateSelection() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) selection = (selection + 4) % 5;
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) selection = (selection + 1) % 5;
        if (pointerMoved()) {
            if (hovered(resume)) selection = 0;
            else if (hovered(controls)) selection = 1;
            else if (hovered(restart)) selection = 2;
            else if (hovered(menu)) selection = 3;
            else if (hovered(exit)) selection = 4;
        }
    }
}
