package com.modulo08.tiro.games.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.IntMap;

/** Generates every requested size natively, avoiding blurry scaled glyphs. */
public class GameFonts implements Disposable {
    private final FreeTypeFontGenerator generator = new FreeTypeFontGenerator(
        com.badlogic.gdx.Gdx.files.internal("fonts/CascadiaMono.ttf"));
    private final IntMap<BitmapFont> cache = new IntMap<>();

    public BitmapFont get(float legacyScale) {
        int pixels = Math.max(11, Math.round(15f * legacyScale));
        BitmapFont cached = cache.get(pixels);
        if (cached != null) return cached;

        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = pixels;
        p.color = Color.WHITE;
        p.borderWidth = pixels >= 28 ? 1f : 0f;
        p.borderColor = new Color(.01f, .02f, .03f, 1f);
        p.minFilter = Texture.TextureFilter.Nearest;
        p.magFilter = Texture.TextureFilter.Nearest;
        p.characters = FreeTypeFontGenerator.DEFAULT_CHARS + "ÁÀÂÃÇÉÊÍÓÔÕÚáàâãçéêíóôõú·";
        BitmapFont font = generator.generateFont(p);
        font.getData().markupEnabled = false;
        font.setUseIntegerPositions(true);
        cache.put(pixels, font);
        return font;
    }

    @Override public void dispose() {
        for (BitmapFont font : cache.values()) font.dispose();
        generator.dispose();
    }
}
