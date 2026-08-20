package com.modulo08.tiro.games;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.modulo08.tiro.games.state.MenuState;
import com.modulo08.tiro.games.state.StateMachine;
import com.modulo08.tiro.games.ui.GameFonts;

public class TiroGamesMain extends ApplicationAdapter {
    public static final float WORLD_WIDTH = 540f;
    public static final float WORLD_HEIGHT = 960f;

    public SpriteBatch batch;
    public ShapeRenderer shapes;
    public GameFonts fonts;
    public OrthographicCamera camera;
    public FitViewport viewport;
    public GameAssets assets;
    public GameAudio audio;
    public GameRecords records;
    public GameControls controls;
    public StateMachine states;

    @Override
    public void create() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        viewport.apply(true);
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
        fonts = new GameFonts();
        // Generate all recurrent sizes during loading instead of during combat.
        for (float scale : new float[]{.5f, .58f, .6f, .67f, .7f, .75f, .78f, .82f, .85f, .9f,
            .95f, 1f, 1.02f, 1.05f, 1.15f, 1.18f, 1.35f, 1.55f, 1.7f, 2.15f, 2.2f, 2.4f, 3.15f}) {
            fonts.get(scale);
        }
        assets = new GameAssets();
        audio = new GameAudio();
        records = new GameRecords(Gdx.app.getPreferences("fabrica-404"));
        controls = new GameControls(Gdx.app.getPreferences("fabrica-404-controls"));
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        states = new StateMachine();
        states.set(new MenuState(this));
    }

    @Override
    public void render() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) audio.toggleMuted();
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        shapes.setProjectionMatrix(camera.combined);
        states.render(Math.min(Gdx.graphics.getDeltaTime(), 1f / 30f));
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        states.resize(width, height);
    }

    @Override
    public void dispose() {
        states.dispose();
        audio.dispose();
        assets.dispose();
        batch.dispose();
        shapes.dispose();
        fonts.dispose();
    }
}
