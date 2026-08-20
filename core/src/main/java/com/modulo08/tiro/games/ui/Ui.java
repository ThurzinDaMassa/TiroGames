package com.modulo08.tiro.games.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Rectangle;
import com.modulo08.tiro.games.TiroGamesMain;

public final class Ui {
    public static final Color NAVY = new Color(0.025f, 0.055f, 0.08f, 0.96f);
    public static final Color CYAN = new Color(0.05f, 0.82f, 1f, 1f);
    public static final Color ORANGE = new Color(1f, 0.34f, 0.05f, 1f);
    public static final Color GREEN = new Color(0.2f, 1f, 0.48f, 1f);
    public static final Color RED = new Color(.8f, .12f, .08f, 1f);
    public static final Color ENGINE = new Color(.05f, .35f, .58f, 1f);
    public static final Color HUD_BACKGROUND = new Color(.008f, .02f, .035f, .97f);
    public static final Color HUD_LINE = new Color(.05f, .12f, .16f, 1f);
    public static final Color HUD_DIVIDER = new Color(.08f, .18f, .22f, 1f);
    public static final Color BAR_BACKGROUND = new Color(.035f, .08f, .1f, 1f);
    public static final Color BAR_EMPTY = new Color(.08f, .16f, .17f, 1f);
    public static final Color SECTOR_EMPTY = new Color(.12f, .18f, .2f, 1f);
    public static final Color LIFE_EMPTY = new Color(.18f, .23f, .25f, .65f);
    public static final Color BOSS_PANEL = new Color(.025f, .02f, .025f, .95f);
    public static final Color BOSS_BAR = new Color(.16f, .035f, .02f, 1f);
    public static final Color WARNING = new Color(1f, .78f, .2f, 1f);
    public static final Color PANEL_METAL = new Color(.018f, .045f, .065f, 1f);
    public static final Color PANEL_RECESS = new Color(.004f, .014f, .024f, 1f);
    private static final GlyphLayout layout = new GlyphLayout();
    private Ui() {}

    public static void panel(TiroGamesMain g, float x, float y, float w, float h, Color edge) {
        g.shapes.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        g.shapes.setColor(NAVY); g.shapes.rect(x, y, w, h);
        g.shapes.setColor(edge);
        g.shapes.rect(x, y + h - 3, w, 3); g.shapes.rect(x, y, 3, h);
        g.shapes.rect(x, y, w, 2); g.shapes.rect(x + w - 2, y, 2, h);
        g.shapes.rect(x + 10, y + h - 8, 28, 2);
        g.shapes.end();
    }

    public static void button(TiroGamesMain g, Rectangle r, String text, Color edge) {
        button(g, r, text, edge, false);
    }

    public static void button(TiroGamesMain g, Rectangle r, String text, Color edge, boolean highlighted) {
        g.shapes.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        if (highlighted) {
            g.shapes.setColor(edge.r, edge.g, edge.b, .18f);
            g.shapes.rect(r.x - 4, r.y - 4, r.width + 8, r.height + 8);
        }
        panelOpen(g, r.x, r.y, r.width, r.height, edge);
        if (highlighted) {
            g.shapes.setColor(edge);
            g.shapes.rect(r.x + 12, r.y + r.height / 2f - 3, 12, 6);
            g.shapes.rect(r.x + r.width - 24, r.y + r.height / 2f - 3, 12, 6);
        }
        g.shapes.end();
        float scale = text.length() > 25 ? 1.02f : text.length() > 19 ? 1.15f : 1.35f;
        textCentered(g, text, r.x + r.width / 2, r.y + r.height / 2 + 8, scale, Color.WHITE);
    }

    public static void textCentered(TiroGamesMain g, String text, float x, float y, float scale, Color color) {
        g.batch.begin();
        textCenteredOpen(g, text, x, y, scale, color);
        g.batch.end();
    }

    /** Draws text while the caller already has the SpriteBatch open. */
    public static void textCenteredOpen(TiroGamesMain g, String text, float x, float y, float scale, Color color) {
        BitmapFont font = g.fonts.get(scale);
        font.setColor(color);
        layout.setText(font, text);
        font.draw(g.batch, text, Math.round(x - layout.width / 2f), Math.round(y + layout.height / 2f));
    }

    public static void text(TiroGamesMain g, String text, float x, float y, float scale, Color color) {
        g.batch.begin();
        textOpen(g, text, x, y, scale, color);
        g.batch.end();
    }

    /** Draws text while the caller already has the SpriteBatch open. */
    public static void textOpen(TiroGamesMain g, String text, float x, float y, float scale, Color color) {
        BitmapFont font = g.fonts.get(scale);
        font.setColor(color);
        font.draw(g.batch, text, Math.round(x), Math.round(y));
    }

    /** Draws a panel while the caller already has the ShapeRenderer open. */
    public static void panelOpen(TiroGamesMain g, float x, float y, float w, float h, Color edge) {
        g.shapes.setColor(NAVY); g.shapes.rect(x, y, w, h);
        g.shapes.setColor(edge);
        g.shapes.rect(x, y + h - 3, w, 3); g.shapes.rect(x, y, 3, h);
        g.shapes.rect(x, y, w, 2); g.shapes.rect(x + w - 2, y, 2, h);
        g.shapes.rect(x + 10, y + h - 8, 28, 2);
    }

    /** Draws a labelled HUD resource as discrete cells so state remains readable without color alone. */
    public static void segmentedBarOpen(TiroGamesMain g, float x, float y, float width, float height,
                                        int segments, float ratio, Color filled) {
        float safeRatio = Math.max(0f, Math.min(1f, ratio));
        float gap = 3f;
        float cellWidth = (width - gap * (segments - 1)) / segments;
        g.shapes.setColor(BAR_BACKGROUND);
        g.shapes.rect(x - 3, y - 3, width + 6, height + 6);
        int active = (int)Math.ceil(safeRatio * segments);
        for (int i = 0; i < segments; i++) {
            g.shapes.setColor(i < active ? filled : BAR_EMPTY);
            g.shapes.rect(x + i * (cellWidth + gap), y, cellWidth, height);
        }
    }

    /** Asymmetric industrial module with a physical key socket and clipped-corner detailing. */
    public static void techModuleOpen(TiroGamesMain g, float x, float y, float width, float height, Color accent) {
        g.shapes.setColor(PANEL_RECESS); g.shapes.rect(x, y, width, height);
        g.shapes.setColor(PANEL_METAL); g.shapes.rect(x + 3, y + 3, width - 6, height - 6);
        g.shapes.setColor(accent);
        g.shapes.rect(x, y + height - 2, width - 12, 2);
        g.shapes.rect(x, y, 2, height - 8);
        g.shapes.rect(x + width - 12, y + height - 5, 12, 5);
        g.shapes.setColor(PANEL_RECESS); g.shapes.rect(x + 7, y + 9, 28, 25);
        g.shapes.setColor(accent); g.shapes.rect(x + 7, y + 9, 2, 25); g.shapes.rect(x + 7, y + 32, 28, 2);
        g.shapes.setColor(HUD_DIVIDER);
        g.shapes.rect(x + width - 7, y + 7, 3, 3);
        g.shapes.rect(x + width - 13, y + 7, 3, 3);
    }
}
