package com.modulo08.tiro.games.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.modulo08.tiro.games.TiroGamesMain;
import com.modulo08.tiro.games.Difficulty;
import com.modulo08.tiro.games.ui.Ui;

public class MenuState extends BaseState {
    private final Rectangle difficultyButton = new Rectangle(100, 450, 340, 55);
    private final Rectangle play = new Rectangle(100, 375, 340, 62);
    private final Rectangle controls = new Rectangle(100, 300, 340, 55);
    private final Rectangle help = new Rectangle(100, 225, 340, 55);
    private final Rectangle exit = new Rectangle(100, 150, 340, 55);
    private final Rectangle back = new Rectangle(150, 195, 240, 55);
    private float scroll;
    private boolean instructions;
    private Difficulty difficulty = Difficulty.NORMAL;
    private int selection = 1;

    public MenuState(TiroGamesMain game) { super(game); }

    @Override public void render(float delta) {
        clear(); scroll = (scroll - 20 * delta) % TiroGamesMain.WORLD_HEIGHT; background(scroll);
        game.shapes.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        game.shapes.setColor(0.01f, .025f, .04f, .76f); game.shapes.rect(35, 100, 470, 760); game.shapes.end();
        Ui.textCentered(game, "FÁBRICA 404", 270, 798, 3.15f, Color.WHITE);
        Ui.textCentered(game, "PROTOCOLO DE CONTENÇÃO", 270, 746, 1.15f, Ui.ORANGE);
        Ui.textCentered(game, "SHMUP INDUSTRIAL", 270, 680, .85f, Ui.CYAN);
        if (!instructions) {
            float bob = com.badlogic.gdx.math.MathUtils.sin(scroll * .035f) * 4;
            game.batch.begin();
            game.batch.draw(game.assets.emblem, 206, 540 + Math.round(bob), 64, 64, 128, 128, 1, 1,
                0, 0, 0, game.assets.emblem.getWidth(), game.assets.emblem.getHeight(), false, false);
            game.batch.end();
            updateSelection();
            Ui.button(game, difficultyButton, "<  DIFICULDADE: " + difficulty.label + "  >", Ui.GREEN,
                selection == 0 || hovered(difficultyButton));
            Ui.button(game, play, "INICIAR MISSÃO", Ui.CYAN, selection == 1 || hovered(play));
            Ui.button(game, controls, "PERSONALIZAR CONTROLES", Ui.GREEN, selection == 2 || hovered(controls));
            Ui.button(game, help, "COMO JOGAR", Ui.ORANGE, selection == 3 || hovered(help));
            Ui.button(game, exit, "SAIR", Ui.RED, selection == 4 || hovered(exit));
            Ui.textCentered(game, difficultyDescription(), 270, 525, .67f, Color.LIGHT_GRAY);
            Ui.textCentered(game, "RECORDE " + difficulty.label + "  "
                + String.format("%07d", game.records.bestScore(difficulty)), 270, 120, .72f, Ui.CYAN);
            Ui.textCentered(game, "M  ÁUDIO " + (game.audio.muted() ? "DESLIGADO" : "LIGADO"), 270, 98, .58f,
                game.audio.muted() ? Color.GRAY : Ui.GREEN);
            boolean difficultyClick = clicked(difficultyButton);
            boolean playClick = clicked(play);
            boolean controlsClick = clicked(controls);
            boolean helpClick = clicked(help);
            boolean exitClick = clicked(exit);
            if (difficultyClick) { difficulty = difficulty.next(); game.audio.uiConfirm(); }
            if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) difficulty = difficulty.previous();
            if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) difficulty = difficulty.next();
            if (playClick || enterOn(1)) { game.audio.uiConfirm(); game.states.set(new PlayingState(game, difficulty)); }
            else if (controlsClick || enterOn(2)) { game.audio.uiConfirm(); game.states.push(new ControlsState(game)); }
            else if (helpClick || enterOn(3)) { game.audio.uiConfirm(); instructions = true; }
            else if (exitClick || enterOn(4) || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) Gdx.app.exit();
            else if (enterOn(0)) difficulty = difficulty.next();
        } else {
            Ui.panel(game, 60, 175, 420, 500, Ui.CYAN);
            Ui.textCentered(game, "CONTROLES", 270, 630, 1.7f, Ui.CYAN);
            Ui.text(game, game.controls.hudKeyName(com.modulo08.tiro.games.GameControls.Action.MOVE_UP) + "/"
                + game.controls.hudKeyName(com.modulo08.tiro.games.GameControls.Action.MOVE_DOWN) + "/"
                + game.controls.hudKeyName(com.modulo08.tiro.games.GameControls.Action.MOVE_LEFT) + "/"
                + game.controls.hudKeyName(com.modulo08.tiro.games.GameControls.Action.MOVE_RIGHT) + "  Mover", 105, 575, .90f, Color.WHITE);
            Ui.text(game, game.controls.keyName(com.modulo08.tiro.games.GameControls.Action.FIRE) + "  Disparar", 105, 535, .90f, Color.WHITE);
            Ui.text(game, game.controls.keyName(com.modulo08.tiro.games.GameControls.Action.PRECISION) + "  Modo precisão", 105, 495, .90f, Color.WHITE);
            Ui.text(game, game.controls.keyName(com.modulo08.tiro.games.GameControls.Action.OVERDRIVE) + "  Sobrecarga", 105, 455, .90f, Ui.GREEN);
            Ui.text(game, game.controls.keyName(com.modulo08.tiro.games.GameControls.Action.SHIELD) + "  Escudo", 105, 415, .90f, Ui.CYAN);
            Ui.text(game, game.controls.keyName(com.modulo08.tiro.games.GameControls.Action.EMP) + "  Pulso EMP", 105, 375, .90f, Ui.ORANGE);
            Ui.text(game, game.controls.keyName(com.modulo08.tiro.games.GameControls.Action.PAUSE) + " / ESC  Pausar", 105, 335, .90f, Color.WHITE);
            Ui.textCentered(game, "M alterna áudio · GRAZE recarrega sistemas.", 270, 287, .67f, Ui.GREEN);
            Ui.button(game, back, "VOLTAR", Ui.ORANGE, hovered(back));
            if (clicked(back) || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) instructions = false;
        }
    }

    private void updateSelection() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) selection = (selection + 4) % 5;
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) selection = (selection + 1) % 5;
        if (pointerMoved()) {
            if (hovered(difficultyButton)) selection = 0;
            else if (hovered(play)) selection = 1;
            else if (hovered(controls)) selection = 2;
            else if (hovered(help)) selection = 3;
            else if (hovered(exit)) selection = 4;
        }
    }

    private boolean enterOn(int option) {
        return selection == option && Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
    }

    private String difficultyDescription() {
        return switch (difficulty) {
            case EASY -> "Mais energia, projéteis lentos e ritmo acessível";
            case NORMAL -> "Equilíbrio entre reação, risco e pontuação";
            case HARD -> "Pressão alta, enxames densos e chefes muito reforçados";
            case IMPOSSIBLE -> "36 setores · padrões extremos · sobrevivência improvável";
        };
    }
}
