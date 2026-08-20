package com.modulo08.tiro.games;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;

public class GameAssets implements Disposable {
    public final Texture background = texture("backgrounds/factory.png");
    public final Texture player = texture("sprites/player-interceptor.png");
    public final Texture worker = texture("sprites/worker.png");
    public final Texture sentinel = texture("sprites/sentinel.png");
    public final Texture unstable = texture("sprites/unstable.png");
    public final Texture boss = texture("sprites/boss.png");
    public final Texture bossForge = texture("sprites/boss-forge-warden.png");
    public final Texture bossReactor = texture("sprites/boss-tung-sahur.png");
    public final Texture bossTung = texture("sprites/boss-tung-sahur-cyborg.png");
    public final Texture sawDrone = texture("sprites/saw-drone.png");
    public final Texture energy = texture("sprites/energy.png");
    public final Texture lifeCore = texture("ui/life-core.png");
    public final Texture emblem = texture("ui/factory-404-emblem.png");
    public final Texture playerBolt = texture("projectiles/player-bolt.png");
    public final Texture enemyBolt = texture("projectiles/enemy-bolt.png");
    public final Texture shieldRing = texture("effects/shield-containment-v2.png");
    public final Texture playerThruster = texture("effects/player-thruster-v2.png");
    public final Texture empShockwave = texture("effects/emp-shockwave.png");
    public final Texture[] explosion = new Texture[8];

    public GameAssets() {
        for (int i = 0; i < explosion.length; i++) explosion[i] = texture("effects/explosion-" + i + ".png");
    }

    private Texture texture(String path) {
        Texture texture = new Texture(path);
        texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        return texture;
    }

    @Override
    public void dispose() {
        background.dispose(); player.dispose(); worker.dispose(); sentinel.dispose();
        unstable.dispose(); sawDrone.dispose(); boss.dispose(); bossForge.dispose(); bossReactor.dispose(); bossTung.dispose(); energy.dispose();
        lifeCore.dispose(); emblem.dispose();
        playerBolt.dispose(); enemyBolt.dispose(); shieldRing.dispose(); playerThruster.dispose(); empShockwave.dispose();
        for (Texture frame : explosion) frame.dispose();
    }
}
