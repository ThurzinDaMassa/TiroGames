package com.modulo08.tiro.games.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.modulo08.tiro.games.GameControls;
import com.modulo08.tiro.games.TiroGamesMain;
import com.modulo08.tiro.games.ui.Ui;

/** Keyboard remapping screen with conflict-safe swapping and persistent preferences. */
public final class ControlsState extends BaseState {
    private final Rectangle[] rows = new Rectangle[GameControls.Action.values().length];
    private final Rectangle reset = new Rectangle(54, 92, 205, 58);
    private final Rectangle back = new Rectangle(281, 92, 205, 58);
    private int selection;
    private boolean capturing;
    private float scroll;

    public ControlsState(TiroGamesMain game) {
        super(game);
        for (int i = 0; i < rows.length; i++) rows[i] = new Rectangle(54, 690 - i * 51, 432, 43);
    }

    @Override public void render(float delta) {
        clear();
        scroll = (scroll - 14f * delta) % TiroGamesMain.WORLD_HEIGHT;
        background(scroll);
        game.shapes.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        game.shapes.setColor(0.004f, .015f, .025f, .94f); game.shapes.rect(30, 52, 480, 846);
        game.shapes.setColor(Ui.CYAN); game.shapes.rect(30, 895, 480, 3); game.shapes.rect(30, 52, 480, 3);
        game.shapes.end();
        Ui.textCentered(game, "CONFIGURAÇÃO DE CONTROLES", 270, 850, 1.55f, Ui.CYAN);
        Ui.textCentered(game, capturing ? "PRESSIONE UMA TECLA · ESC CANCELA · M RESERVADO" : "ENTER OU CLIQUE PARA ALTERAR",
            270, 808, .67f, capturing ? Ui.WARNING : Color.LIGHT_GRAY);

        if (!capturing) updateSelection();
        GameControls.Action[] actions = GameControls.Action.values();
        for (int i = 0; i < rows.length; i++) {
            boolean active = selection == i || hovered(rows[i]);
            Ui.panel(game, rows[i].x, rows[i].y, rows[i].width, rows[i].height,
                capturing && selection == i ? Ui.WARNING : active ? Ui.CYAN : Ui.HUD_DIVIDER);
            Ui.text(game, actions[i].label, 70, rows[i].y + 27, .67f, active ? Color.WHITE : Color.LIGHT_GRAY);
            Ui.textCentered(game, capturing && selection == i ? "..." : game.controls.keyName(actions[i]),
                414, rows[i].y + 22, .67f, capturing && selection == i ? Ui.WARNING : Ui.GREEN);
            if (!capturing && clicked(rows[i])) { selection = i; capturing = true; game.audio.uiConfirm(); }
        }

        Ui.button(game, reset, "RESTAURAR PADRÃO", Ui.ORANGE, !capturing && selection == rows.length);
        Ui.button(game, back, "VOLTAR", Ui.CYAN, !capturing && selection == rows.length + 1);

        if (capturing) {
            captureKey(actions[selection]);
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            if (selection < rows.length) { capturing = true; game.audio.uiConfirm(); }
            else if (selection == rows.length) { game.controls.resetDefaults(); game.audio.uiConfirm(); }
            else game.states.pop();
        }
        if (clicked(reset)) { game.controls.resetDefaults(); game.audio.uiConfirm(); }
        if (clicked(back) || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) game.states.pop();
    }

    private void updateSelection() {
        int count = rows.length + 2;
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) selection = (selection + count - 1) % count;
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) selection = (selection + 1) % count;
        if (pointerMoved()) {
            for (int i = 0; i < rows.length; i++) if (hovered(rows[i])) selection = i;
            if (hovered(reset)) selection = rows.length;
            if (hovered(back)) selection = rows.length + 1;
        }
    }

    private void captureKey(GameControls.Action action) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) { capturing = false; return; }
        for (int keycode = 0; keycode <= Input.Keys.MAX_KEYCODE; keycode++) {
            if (keycode != Input.Keys.ESCAPE && keycode != Input.Keys.M && Gdx.input.isKeyJustPressed(keycode)) {
                game.controls.bind(action, keycode);
                capturing = false;
                game.audio.uiConfirm();
                return;
            }
        }
    }
}
