package com.modulo08.tiro.games.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.modulo08.tiro.games.TiroGamesMain;
import com.modulo08.tiro.games.Difficulty;
import com.modulo08.tiro.games.ui.Ui;

public class GameOverState extends BaseState {
    private final int score, wave, bestChain, grazes;
    private final boolean victory;
    private final Difficulty difficulty;
    private final boolean newRecord;
    private final int bestScore;
    private final Rectangle retry = new Rectangle(100, 285, 340, 70);
    private final Rectangle menu = new Rectangle(100, 190, 340, 65);
    private int selection;
    public GameOverState(TiroGamesMain game, int score, int wave, boolean victory, Difficulty difficulty,
                         int bestChain, int grazes) {
        super(game); this.score = score; this.wave = wave; this.victory = victory; this.difficulty = difficulty;
        this.bestChain = bestChain; this.grazes = grazes;
        newRecord = game.records.submit(score, difficulty);
        bestScore = game.records.bestScore(difficulty);
    }
    @Override public void render(float delta) {
        clear(); background(0);
        game.shapes.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        game.shapes.setColor(0.01f, .02f, .035f, .86f); game.shapes.rect(45, 130, 450, 700); game.shapes.end();
        Ui.textCentered(game, victory ? "CONTENÇÃO CONCLUÍDA" : "SINAL PERDIDO", 270, 725, 2.15f, victory ? Ui.GREEN : Ui.ORANGE);
        Ui.textCentered(game, victory ? "A fábrica voltou ao controle." : "O protocolo falhou.", 270, 665, 1f, Color.WHITE);
        Ui.panel(game, 75, 390, 390, 225, Ui.CYAN);
        Ui.textCentered(game, newRecord ? "NOVO RECORDE" : "PONTUAÇÃO", 270, 575, .9f,
            newRecord ? Ui.GREEN : Color.LIGHT_GRAY);
        Ui.textCentered(game, String.format("%07d", score), 270, 530, 2.4f, Color.WHITE);
        Ui.textCentered(game, "RECORDE  " + String.format("%07d", bestScore), 270, 488, .72f, Ui.CYAN);
        Ui.textCentered(game, "SETOR " + wave + "   ·   DIFICULDADE " + difficulty.label, 270, 448, .78f, Ui.ORANGE);
        Ui.textCentered(game, "CADEIA MÁXIMA " + bestChain + "   ·   GRAZES " + grazes, 270, 412, .72f, Ui.GREEN);
        updateSelection();
        Ui.button(game, retry, "NOVA MISSÃO", Ui.CYAN, selection == 0 || hovered(retry));
        Ui.button(game, menu, "MENU PRINCIPAL", Ui.ORANGE, selection == 1 || hovered(menu));
        boolean enter = Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
        if (clicked(retry) || (enter && selection == 0)) game.states.set(new PlayingState(game, difficulty));
        else if (clicked(menu) || Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || (enter && selection == 1))
            game.states.set(new MenuState(game));
    }

    private void updateSelection() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP) || Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) selection = 1 - selection;
        if (pointerMoved()) {
            if (hovered(retry)) selection = 0;
            else if (hovered(menu)) selection = 1;
        }
    }
}
