package com.modulo08.tiro.games;

import com.badlogic.gdx.Preferences;

/** Small persistence boundary for records, isolated from screens and combat rules. */
public final class GameRecords {
    private static final String BEST_SCORE = "bestScore";
    private final Preferences preferences;

    public GameRecords(Preferences preferences) {
        this.preferences = preferences;
    }

    public int bestScore() {
        return Math.max(0, preferences.getInteger(BEST_SCORE, 0));
    }

    public int bestScore(Difficulty difficulty) {
        return Math.max(0, preferences.getInteger(key(difficulty), 0));
    }

    public boolean submit(int score) {
        if (score <= bestScore()) return false;
        preferences.putInteger(BEST_SCORE, score).flush();
        return true;
    }

    public boolean submit(int score, Difficulty difficulty) {
        boolean difficultyRecord = score > bestScore(difficulty);
        boolean overallRecord = score > bestScore();
        if (difficultyRecord) preferences.putInteger(key(difficulty), score);
        if (overallRecord) preferences.putInteger(BEST_SCORE, score);
        if (difficultyRecord || overallRecord) preferences.flush();
        return difficultyRecord;
    }

    private String key(Difficulty difficulty) { return "bestScore." + difficulty.name(); }
}
