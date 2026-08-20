package com.modulo08.tiro.games.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.modulo08.tiro.games.TiroGamesMain;
import com.modulo08.tiro.games.UpgradeType;
import com.modulo08.tiro.games.ui.Ui;

/** Mandatory between-wave choice that evolves the same player for the full campaign run. */
public final class UpgradeState extends BaseState {
    private final PlayingState playing;
    private final int clearedWave;
    private final Rectangle[] options = new Rectangle[UpgradeType.values().length];
    private int selection;
    private float reveal;

    public UpgradeState(TiroGamesMain game, PlayingState playing, int clearedWave) {
        super(game);
        this.playing = playing;
        this.clearedWave = clearedWave;
        for (int i = 0; i < options.length; i++) options[i] = new Rectangle(65, 560 - i * 86, 410, 72);
    }

    @Override public void render(float delta) {
        reveal = Math.min(1.2f, reveal + delta);
        playing.drawScene();
        game.shapes.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        game.shapes.setColor(0f, .01f, .02f, .90f * Math.min(1f, reveal * 2.4f));
        game.shapes.rect(0, 0, 540, 960);
        if (reveal < .78f) {
            float scanY = MathUtils.lerp(180f, 790f, Math.min(1f, reveal / .78f));
            game.shapes.setColor(Ui.CYAN.r, Ui.CYAN.g, Ui.CYAN.b, .65f);
            game.shapes.rect(45, scanY, 450, 3);
        }
        game.shapes.end();

        float titleEase = Interpolation.pow3Out.apply(Math.min(1f, reveal / .45f));
        Ui.textCentered(game, "APRIMORAMENTO DE CAMPO", 270, 790 - (1f - titleEase) * 45f, 1.7f, Ui.CYAN);
        Ui.textCentered(game, "SETOR " + clearedWave + " CONCLUÍDO · MÓDULO PRONTO", 270, 746, .72f, Ui.GREEN);
        Ui.textCentered(game, "ESCOLHA 1 · NOVA OFERTA EM 2 SETORES", 270, 716, .60f, Color.LIGHT_GRAY);
        if (reveal >= .60f) updateSelection();
        UpgradeType[] values = UpgradeType.values();
        for (int i = 0; i < values.length; i++) {
            UpgradeType type = values[i];
            float local = MathUtils.clamp((reveal - .20f - i * .07f) / .42f, 0f, 1f);
            float ease = Interpolation.pow3Out.apply(local);
            float slide = (1f - ease) * (i % 2 == 0 ? -460f : 460f);
            float x = options[i].x + slide;
            boolean selected = selection == i || (local >= 1f && hovered(options[i]));
            Ui.panel(game, x, options[i].y, options[i].width, options[i].height,
                selected ? Ui.ORANGE : Ui.CYAN);
            Ui.text(game, (i + 1) + "  " + type.title, x + 17, options[i].y + 50, .90f,
                selected ? Ui.WARNING : Color.WHITE);
            Ui.text(game, type.description, x + 17, options[i].y + 25, .67f, Color.LIGHT_GRAY);
            Ui.text(game, "NV " + playing.upgradeLevel(type) + " > " + (playing.upgradeLevel(type) + 1),
                x + 342, options[i].y + 25, .58f, Ui.GREEN);
        }
        Ui.textCentered(game, reveal < .72f ? "SINCRONIZANDO MÓDULOS..." : "↑ ↓ + ENTER  ·  ou clique",
            270, 90, .67f, reveal < .72f ? Ui.CYAN : Color.LIGHT_GRAY);

        if (reveal < .72f) return;
        boolean enter = Gdx.input.isKeyJustPressed(Input.Keys.ENTER);
        for (int i = 0; i < options.length; i++) {
            if (clicked(options[i]) || (enter && selection == i)
                || Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + i)) {
                playing.applyUpgrade(values[i]);
                game.audio.uiConfirm();
                game.states.pop();
                return;
            }
        }
    }

    private void updateSelection() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.UP)) selection = (selection + options.length - 1) % options.length;
        if (Gdx.input.isKeyJustPressed(Input.Keys.DOWN)) selection = (selection + 1) % options.length;
        if (pointerMoved()) for (int i = 0; i < options.length; i++) if (hovered(options[i])) selection = i;
    }
}
