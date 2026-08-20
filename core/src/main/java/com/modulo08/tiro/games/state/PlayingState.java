package com.modulo08.tiro.games.state;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.modulo08.tiro.games.Campaign;
import com.modulo08.tiro.games.CombatRating;
import com.modulo08.tiro.games.FireInputGate;
import com.modulo08.tiro.games.TiroGamesMain;
import com.modulo08.tiro.games.Difficulty;
import com.modulo08.tiro.games.GameControls;
import com.modulo08.tiro.games.UpgradeType;
import com.modulo08.tiro.games.entity.Bullet;
import com.modulo08.tiro.games.entity.Enemy;
import com.modulo08.tiro.games.entity.Explosion;
import com.modulo08.tiro.games.entity.Player;
import com.modulo08.tiro.games.entity.Pickup;
import com.modulo08.tiro.games.entity.Spark;
import com.modulo08.tiro.games.pool.BulletPool;
import com.modulo08.tiro.games.ui.Ui;

public class PlayingState extends BaseState {
    private static final float FORMATION_LEFT = 28f;
    private static final float FORMATION_RIGHT = 512f;
    private static final float FORMATION_FLOOR = 570f;
    private static final int MAX_SPARKS = 96;
    private static final float GRAZE_RADIUS_SQUARED = 36f * 36f;
    private static final float SHIELD_RADIUS_SQUARED = 48f * 48f;
    private final Player player = new Player();
    private final CombatRating rating = new CombatRating();
    private final BulletPool bulletPool = new BulletPool();
    private final FireInputGate fireInputGate = new FireInputGate();
    private final Array<Bullet> bullets = new Array<>();
    private final Array<Enemy> enemies = new Array<>();
    private final Array<Pickup> pickups = new Array<>();
    private final Array<Explosion> explosions = new Array<>();
    private final Array<Spark> sparks = new Array<>();
    private float scroll, formationDirection = 1, waveDelay, bannerTime = 2.4f;
    private float overloadTime, elapsed, waveGrace = 2.5f, enemyShotCooldown = 2.8f;
    private float empPulse, abilityMessageTime, upgradeRevealDelay;
    private int wave = 1, score;
    private int playerShotSequence;
    private boolean waitingForWave;
    private boolean upgradePending;
    private boolean playerFiring;
    private final Difficulty difficulty;
    private Enemy pendingShooter;
    private float shotTelegraph;
    private float grazeFlash, bonusTime;
    private int grazes, hitsThisWave;
    private String bonusText = "";
    private String abilityMessage = "";
    private String waveCounterText = "SETOR 01 / 8";
    private String bossCounterText = "CHEFE · SETOR 04 / 8";
    private int displayedScore = -1;
    private String scoreText = "0000000";
    private final int[] upgradeLevels = new int[UpgradeType.values().length];

    public PlayingState(TiroGamesMain game, Difficulty difficulty) {
        super(game); this.difficulty = difficulty; spawnWave();
    }

    public Difficulty difficulty() { return difficulty; }
    public String progressLabel() { return "SETOR " + wave + " / " + difficulty.maxWave + "  ·  " + Campaign.sectorName(wave); }

    public int upgradeLevel(UpgradeType type) { return upgradeLevels[type.ordinal()]; }

    public void applyUpgrade(UpgradeType type) {
        upgradeLevels[type.ordinal()]++;
        switch (type) {
            case HEALTH -> player.upgradeHealth();
            case DAMAGE -> player.upgradeDamage();
            case CADENCE -> player.upgradeCadence();
            case SPEED -> player.upgradeSpeed();
            case SHIELD -> player.abilities.upgradeShieldDuration();
        }
        abilityMessage = type.shortLabel + " APRIMORADO";
        abilityMessageTime = 1.5f;
    }

    @Override public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || game.controls.justPressed(GameControls.Action.PAUSE)) {
            game.states.push(new PausedState(game, this)); return;
        }
        update(delta);
        if (game.states.isCurrent(this)) drawScene();
    }

    private void update(float delta) {
        elapsed += delta;
        rating.update(delta);
        grazeFlash = Math.max(0f, grazeFlash - delta);
        bonusTime = Math.max(0f, bonusTime - delta);
        empPulse = Math.max(0f, empPulse - delta);
        abilityMessageTime = Math.max(0f, abilityMessageTime - delta);
        player.abilities.update(delta);
        player.recoil = Math.max(0f, player.recoil - delta * 8f);
        waveGrace = Math.max(0, waveGrace - delta);
        scroll = (scroll - (32 + wave * 4) * delta) % TiroGamesMain.WORLD_HEIGHT;
        updatePlayer(delta);
        updateBullets(delta);
        updateEnemies(delta);
        updatePickups(delta);
        updateEffects(delta);
        collisions();

        if (enemies.size == 0 && !waitingForWave) completeWave();
        if (waitingForWave) {
            waveDelay -= delta;
            if (upgradePending && (upgradeRevealDelay -= delta) <= 0f) {
                upgradePending = false;
                game.states.push(new UpgradeState(game, this, wave));
                return;
            }
            if (waveDelay <= 0) {
                if (wave >= difficulty.maxWave) {
                    game.states.set(new GameOverState(game, score, wave, true, difficulty, rating.bestChain(), grazes));
                    return;
                }
                wave++; waitingForWave = false; bannerTime = playerFiring ? 0f : 2.2f; spawnWave();
            }
        }
        bannerTime -= delta;
    }

    private void updatePlayer(float delta) {
        float dx = 0, dy = 0;
        if (game.controls.pressed(GameControls.Action.MOVE_LEFT)) dx--;
        if (game.controls.pressed(GameControls.Action.MOVE_RIGHT)) dx++;
        if (game.controls.pressed(GameControls.Action.MOVE_DOWN)) dy--;
        if (game.controls.pressed(GameControls.Action.MOVE_UP)) dy++;
        player.lean = MathUtils.lerp(player.lean, dx * -7f, Math.min(1f, delta * 12f));
        boolean precision = precisionMode();
        if (dx != 0 || dy != 0) {
            float length = (float)Math.sqrt(dx * dx + dy * dy); dx /= length; dy /= length;
            float speed = precision ? player.moveSpeed * .52f : player.moveSpeed;
            player.x += dx * speed * delta; player.y += dy * speed * delta;
        }
        player.x = MathUtils.clamp(player.x, 34, 540 - player.width - 34);
        player.y = MathUtils.clamp(player.y, 35, boss() == null ? 560 : 520);
        player.fireCooldown -= delta; player.invulnerable -= delta;
        if (game.controls.justPressed(GameControls.Action.SHIELD)) activateShield();
        if (game.controls.justPressed(GameControls.Action.EMP)) activateEmp();
        if (game.controls.justPressed(GameControls.Action.OVERDRIVE)
            && player.overload >= 100 && !player.overloadActive) {
            player.overload = 0; player.overloadActive = true; overloadTime = 6f;
            game.audio.overdrive();
        }
        if (player.overloadActive && (overloadTime -= delta) <= 0) player.overloadActive = false;
        float cadence = player.overloadActive ? Math.max(.050f, player.fireCadence * .56f) : player.fireCadence;
        boolean mousePressed = Gdx.input.isButtonPressed(Input.Buttons.LEFT);
        boolean mouseFire = fireInputGate.updateMouse(mousePressed);
        boolean firing = !waitingForWave && (game.controls.pressed(GameControls.Action.FIRE) || mouseFire);
        playerFiring = firing;
        if (firing) dismissCombatPopups();
        if (firing && player.fireCooldown <= 0) {
            float cx = player.x + player.width / 2f;
            if (player.overloadActive) {
                spawnBullet(cx - 13f, player.y + 48, -.26f, .966f, 600, player.damage * .85f, true);
                spawnBullet(cx, player.y + 55, 0, 1, 620, player.damage, true);
                spawnBullet(cx + 13f, player.y + 48, .26f, .966f, 600, player.damage * .85f, true);
            } else {
                float gunOffset = (playerShotSequence++ & 1) == 0 ? -12f : 12f;
                spawnBullet(cx + gunOffset, player.y + 49, -gunOffset * .0018f, 1, 660, player.damage, true);
            }
            player.fireCooldown = cadence;
            player.recoil = 1f;
            game.audio.playerShot(player.overloadActive);
        }
        player.thrust = MathUtils.lerp(player.thrust, (dx != 0 || dy != 0) ? 1f : .45f,
            Math.min(1f, delta * 7f));
        player.sync();
    }

    private void dismissCombatPopups() {
        bannerTime = 0f;
        bonusTime = 0f;
        abilityMessageTime = 0f;
    }

    private void activateShield() {
        if (player.abilities.activateShield()) {
            abilityMessage = "ESCUDO ATIVO · " + String.format("%.1f", player.abilities.shieldDuration()) + " SEGUNDOS";
            abilityMessageTime = 1.4f;
            burst(player.x + player.width / 2f, player.y + player.height / 2f, 18, Ui.CYAN);
            game.audio.shieldOn();
        } else if (!player.abilities.shieldActive()) {
            abilityMessage = "ESCUDO CARREGANDO";
            abilityMessageTime = .9f;
        }
    }

    private void activateEmp() {
        if (!player.abilities.useEmp()) {
            abilityMessage = "EMP SEM CARGAS";
            abilityMessageTime = .9f;
            return;
        }
        empPulse = .55f;
        abilityMessage = "PULSO EMP";
        abilityMessageTime = 1.1f;
        disruptEnemyBullets();
        for (int i = enemies.size - 1; i >= 0; i--) {
            Enemy enemy = enemies.get(i);
            enemy.hp -= enemy.isBoss() ? 8f : 4f;
            enemy.hitFlash = .3f;
            if (enemy.hp <= 0f) destroyEnemy(i);
        }
        burst(player.x + player.width / 2f, player.y + player.height / 2f, 28, Ui.ORANGE);
        game.audio.emp();
    }

    private void updateEffects(float delta) {
        for (int i = explosions.size - 1; i >= 0; i--) {
            Explosion e = explosions.get(i); e.age += delta;
            if (e.age >= e.duration) explosions.removeIndex(i);
        }
        for (int i = sparks.size - 1; i >= 0; i--) {
            Spark s = sparks.get(i); s.life -= delta;
            if (s.life <= 0) { sparks.removeIndex(i); continue; }
            s.x += s.vx * delta; s.y += s.vy * delta;
            s.vx *= .96f; s.vy = s.vy * .96f - 35 * delta;
        }
    }

    private void updateBullets(float delta) {
        for (int i = bullets.size - 1; i >= 0; i--) {
            Bullet b = bullets.get(i); b.update(delta);
            if (b.faded() || b.y < -30 || b.y > 990 || b.x < -20 || b.x > 560) freeBullet(i);
        }
    }

    private void updateEnemies(float delta) {
        if (enemies.size == 0) return;
        Enemy boss = boss();
        if (boss != null) { updateBoss(boss, delta); return; }

        // A small acceleration keeps the arcade rhythm without letting the final ships cross the screen wildly.
        float speed = Math.min(96f, (36 + wave * 9 + Math.max(0, 10 - enemies.size) * 2.1f)
            * difficulty.formationSpeed);
        float movement = speed * formationDirection * delta;
        boolean turn = false;
        for (int i = 0; i < enemies.size; i++) {
            Enemy e = enemies.get(i);
            if (e.x + movement < FORMATION_LEFT || e.x + e.width + movement > FORMATION_RIGHT) {
                turn = true;
                break;
            }
        }
        if (turn) {
            formationDirection *= -1;
            float lowestFormationY = Float.MAX_VALUE;
            for (int i = 0; i < enemies.size; i++)
                lowestFormationY = Math.min(lowestFormationY, enemies.get(i).formationY);
            boolean canDescend = lowestFormationY - 18f >= FORMATION_FLOOR;
            for (int i = 0; i < enemies.size; i++) {
                Enemy e = enemies.get(i);
                e.x = MathUtils.clamp(e.x, FORMATION_LEFT, FORMATION_RIGHT - e.width);
                if (canDescend) e.formationY -= 18f;
            }
        } else {
            for (int i = 0; i < enemies.size; i++) enemies.get(i).x += movement;
        }

        for (int i = 0; i < enemies.size; i++) {
            Enemy e = enemies.get(i);
            e.hitFlash = Math.max(0, e.hitFlash - delta);
            e.warning = Math.max(0, e.warning - delta);
            float phase = elapsed + e.animationSeed;
            e.y = e.formationY + switch (e.type) {
                case UNSTABLE -> MathUtils.sin(phase * 4.2f) * 4f;
                case SAW_DRONE -> MathUtils.sin(phase * 5.4f) * 4f;
                case JAMMER -> MathUtils.sin(phase * 6.2f) * 5f;
                case ARMORED -> MathUtils.sin(phase * 2.1f) * 1f;
                case SENTINEL -> MathUtils.sin(phase * 2.7f) * 2f;
                default -> MathUtils.sin(phase * 3.1f) * 1.5f;
            };
            e.sync();
        }
        updateFormationFire(delta);
    }

    /** Only a bottom-most enemy may fire, with a shared cooldown and projectile cap. */
    private void updateFormationFire(float delta) {
        if (pendingShooter != null) {
            shotTelegraph -= delta;
            pendingShooter.warning = Math.max(0, shotTelegraph);
            if (shotTelegraph <= 0) {
                boolean fired = false;
                if (enemies.contains(pendingShooter, true)) {
                    switch (pendingShooter.type) {
                        case SENTINEL -> aimedShot(pendingShooter, 220 + wave * 12);
                        case SAW_DRONE -> {
                            float sx = pendingShooter.x + pendingShooter.width / 2f;
                            spawnBullet(sx - 7, pendingShooter.y, -.18f, -.984f,
                                (210 + wave * 10) * difficulty.bulletSpeed, 1, false);
                            spawnBullet(sx + 7, pendingShooter.y, .18f, -.984f,
                                (210 + wave * 10) * difficulty.bulletSpeed, 1, false);
                        }
                        case ARMORED -> spread(pendingShooter.x + pendingShooter.width / 2f,
                            pendingShooter.y, 3, 24, 220 + wave * 8);
                        case JAMMER -> aimedBurst(pendingShooter, 2, 12f, 215 + wave * 8);
                        case UNSTABLE -> aimedShot(pendingShooter, 195 + wave * 10);
                        default -> spawnBullet(pendingShooter.x + pendingShooter.width / 2, pendingShooter.y, 0, -1,
                            (195 + wave * 10) * difficulty.bulletSpeed, 1, false);
                    }
                    fired = true;
                }
                if (fired) game.audio.enemyShot();
                pendingShooter = null;
                float base = Math.max(.72f, 1.75f - wave * .16f);
                enemyShotCooldown = MathUtils.random(base, base + .65f) * difficulty.shotInterval;
            }
            return;
        }
        enemyShotCooldown -= delta;
        if (waveGrace > 0 || enemyShotCooldown > 0 || activeEnemyBullets() >= difficulty.maxEnemyBullets) return;

        Enemy shooter = null;
        int candidates = 0;
        for (int candidateIndex = 0; candidateIndex < enemies.size; candidateIndex++) {
            Enemy candidate = enemies.get(candidateIndex);
            if (candidate.y >= 840) continue;
            boolean blocked = false;
            float cx = candidate.x + candidate.width / 2f;
            for (int otherIndex = 0; otherIndex < enemies.size; otherIndex++) {
                Enemy other = enemies.get(otherIndex);
                if (other == candidate) continue;
                float ox = other.x + other.width / 2f;
                if (Math.abs(cx - ox) < 24 && other.y < candidate.y) { blocked = true; break; }
            }
            if (!blocked && MathUtils.random(candidates++) == 0) shooter = candidate;
        }
        if (shooter != null) {
            pendingShooter = shooter;
            shotTelegraph = .42f;
            shooter.warning = shotTelegraph;
        }
    }

    private int activeEnemyBullets() {
        int count = 0;
        for (Bullet b : bullets) if (!b.playerOwned && !b.fading()) count++;
        return count;
    }

    private void updateBoss(Enemy boss, float delta) {
        float phase = boss.hp / boss.maxHp;
        boss.hitFlash = Math.max(0, boss.hitFlash - delta);
        float speed = bossMoveSpeed(boss.type, phase) * difficulty.formationSpeed;
        boss.x += speed * formationDirection * delta;
        if (boss.x < 30 || boss.x + boss.width > 510) {
            boss.x = MathUtils.clamp(boss.x, 30, 510 - boss.width);
            formationDirection *= -1;
        }
        boss.shootTimer -= delta;
        if (waveGrace <= 0 && boss.shootTimer <= 0 && activeEnemyBullets() < difficulty.maxBossBullets) {
            switch (boss.type) {
                case BOSS_FORGE -> fireForgePattern(boss, phase);
                case BOSS_REACTOR -> fireReactorPattern(boss, phase);
                case BOSS_TUNG -> fireTungPattern(boss, phase);
                default -> firePressPattern(boss, phase);
            }
            game.audio.enemyShot();
            boss.patternStep++;
        }
        boss.sync();
    }

    private float bossMoveSpeed(Enemy.Type type, float phase) {
        float factor = phase > .7f ? 1f : phase > .3f ? 1.25f : 1.5f;
        return switch (type) {
            case BOSS_FORGE -> 42f * factor;
            case BOSS_REACTOR -> 58f * factor;
            case BOSS_TUNG -> 68f * factor;
            default -> 52f * factor;
        };
    }

    private void firePressPattern(Enemy boss, float phase) {
        float cx = boss.x + boss.width / 2f;
        float sy = boss.y + 15f;
        if (phase > .7f) {
            aimedShot(boss, 225);
            boss.shootTimer = 1.05f * difficulty.shotInterval;
        } else if (phase > .3f) {
            spread(cx, sy, 5, 54, 255);
            boss.shootTimer = .88f * difficulty.shotInterval;
        } else {
            spread(cx, sy, 6, 82, 285);
            boss.shootTimer = .72f * difficulty.shotInterval;
        }
    }

    private void fireForgePattern(Enemy boss, float phase) {
        float cx = boss.x + boss.width / 2f;
        float sy = boss.y + 18f;
        if (phase > .7f) {
            rainWithGap(6, sy, 235);
            boss.shootTimer = 1.18f * difficulty.shotInterval;
        } else if (phase > .3f) {
            if ((boss.patternStep & 1) == 0) rainWithGap(7, sy, 255);
            else spread(cx, sy, 5, 72, 245);
            boss.shootTimer = .96f * difficulty.shotInterval;
        } else {
            if ((boss.patternStep & 1) == 0) spread(cx, sy, 7, 112, 275);
            else rainWithGap(8, sy, 280);
            boss.shootTimer = .76f * difficulty.shotInterval;
        }
    }

    private void fireReactorPattern(Enemy boss, float phase) {
        float cx = boss.x + boss.width / 2f;
        float sy = boss.y + 18f;
        if (phase > .7f) {
            fanWithCenterGap(cx, sy, 7, 92, 245);
            boss.shootTimer = 1.02f * difficulty.shotInterval;
        } else if (phase > .3f) {
            if ((boss.patternStep & 1) == 0) aimedBurst(boss, 4, 14f, 265);
            else rainWithGap(8, sy, 270);
            boss.shootTimer = .82f * difficulty.shotInterval;
        } else {
            fanWithCenterGap(cx, sy, 13, 156, 305);
            boss.shootTimer = .60f * difficulty.shotInterval;
        }
    }

    private void fireTungPattern(Enemy boss, float phase) {
        float cx = boss.x + boss.width / 2f;
        float sy = boss.y + 20f;
        if (phase > .7f) {
            aimedBurst(boss, 3, 11f, 225);
            boss.shootTimer = 1.08f * difficulty.shotInterval;
        } else if (phase > .3f) {
            if ((boss.patternStep & 1) == 0) fanWithCenterGap(cx, sy, 9, 118, 255);
            else aimedBurst(boss, 3, 17f, 265);
            boss.shootTimer = .86f * difficulty.shotInterval;
        } else {
            if ((boss.patternStep & 1) == 0) fanWithCenterGap(cx, sy, 11, 148, 285);
            else aimedBurst(boss, 5, 12f, 290);
            boss.shootTimer = .68f * difficulty.shotInterval;
        }
    }

    private void aimedBurst(Enemy enemy, int count, float spacing, float speed) {
        float sx = enemy.x + enemy.width / 2f;
        float sy = enemy.y;
        float targetAngle = MathUtils.atan2(player.y + player.height / 2f - sy,
            player.x + player.width / 2f - sx) * MathUtils.radiansToDegrees;
        float first = targetAngle - spacing * (count - 1) / 2f;
        for (int i = 0; i < count; i++) {
            float angle = first + i * spacing;
            spawnBullet(sx, sy, MathUtils.cosDeg(angle), MathUtils.sinDeg(angle),
                speed * difficulty.bulletSpeed, 1, false);
        }
    }

    private void rainWithGap(int columns, float y, float speed) {
        float spacing = 440f / (columns - 1);
        int gap = MathUtils.clamp(Math.round((player.x + player.width / 2f - 50f) / spacing), 0, columns - 1);
        for (int i = 0; i < columns; i++) {
            if (i == gap) continue;
            spawnBullet(50 + i * spacing, y, 0, -1, speed * difficulty.bulletSpeed, 1, false);
        }
    }

    private void fanWithCenterGap(float x, float y, int count, float opening, float speed) {
        for (int i = 0; i < count; i++) {
            if (Math.abs(i - (count - 1) / 2f) < 1f) continue;
            float angle = -90 - opening / 2f + i * (opening / (count - 1));
            spawnBullet(x, y, MathUtils.cosDeg(angle), MathUtils.sinDeg(angle),
                speed * difficulty.bulletSpeed, 1, false);
        }
    }

    private void aimedShot(Enemy e, float speed) {
        float sx = e.x + e.width / 2, sy = e.y;
        float dx = player.x + player.width / 2 - sx, dy = player.y + player.height / 2 - sy;
        float len = (float)Math.sqrt(dx * dx + dy * dy);
        if (len < .001f) { dx = 0f; dy = -1f; len = 1f; }
        spawnBullet(sx, sy, dx / len, dy / len, speed * difficulty.bulletSpeed, 1, false);
    }

    private void spread(float x, float y, int count, float opening, float speed) {
        for (int i = 0; i < count; i++) {
            float angle = -90 - opening / 2 + i * (opening / (count - 1));
            spawnBullet(x, y, MathUtils.cosDeg(angle), MathUtils.sinDeg(angle), speed * difficulty.bulletSpeed, 1, false);
        }
    }

    private void updatePickups(float delta) {
        for (int i = pickups.size - 1; i >= 0; i--) {
            Pickup pickup = pickups.get(i);
            pickup.y -= 90 * delta;
            float dx = pickup.x - (player.x + player.width / 2f);
            float dy = pickup.y - (player.y + player.height / 2f);
            if (dx * dx + dy * dy < 1600) {
                applyPickup(pickup.type);
                score += 50;
                game.audio.pickup();
                pickups.removeIndex(i);
            } else if (pickup.y < -30) pickups.removeIndex(i);
        }
    }

    private void applyPickup(Pickup.Type type) {
        switch (type) {
            case OVERLOAD -> player.overload = Math.min(100, player.overload + 28);
            case SHIELD -> player.abilities.chargeShield(38f);
            case REPAIR -> player.hp = Math.min(player.maxHp, player.hp + 1);
            case EMP -> player.abilities.addEmp();
        }
        abilityMessage = switch (type) {
            case OVERLOAD -> "SOBRECARGA +28";
            case SHIELD -> "ESCUDO +38";
            case REPAIR -> "INTEGRIDADE RESTAURADA";
            case EMP -> "CARGA EMP OBTIDA";
        };
        abilityMessageTime = 1.1f;
    }

    private void collisions() {
        for (int bi = bullets.size - 1; bi >= 0; bi--) {
            Bullet b = bullets.get(bi);
            if (b.fading()) continue;
            if (b.playerOwned) {
                for (int ei = enemies.size - 1; ei >= 0; ei--) {
                    Enemy e = enemies.get(ei);
                    if (b.bounds.overlaps(e.bounds)) {
                        e.hp -= b.damage; e.hitFlash = .11f;
                        impact(b.x, b.y, b.playerOwned ? Ui.CYAN : Ui.ORANGE);
                        freeBullet(bi);
                        if (e.hp <= 0) destroyEnemy(ei);
                        break;
                    }
                }
            } else if (player.abilities.shieldActive() && nearShield(b)) {
                freeBullet(bi);
                score += 10;
                burst(b.x, b.y, 2, Ui.CYAN);
                game.audio.shieldHit();
            } else if (b.bounds.overlaps(player.bounds)) {
                freeBullet(bi);
                damagePlayer();
                if (!game.states.isCurrent(this)) return;
            } else if (!b.grazed && nearPlayer(b)) {
                b.grazed = true;
                grazes++;
                score += rating.registerGraze();
                player.overload = Math.min(100, player.overload + 3f);
                player.abilities.chargeShield(2f);
                grazeFlash = .24f;
                burst(b.x, b.y, 2, Ui.GREEN);
            }
        }
        for (Enemy e : enemies) {
            if (e.bounds.overlaps(player.bounds)) damagePlayer();
            if (!game.states.isCurrent(this)) return;
        }
    }

    private void destroyEnemy(int index) {
        Enemy e = enemies.removeIndex(index);
        score += Math.round(rating.registerKill(e.score()) * difficulty.scoreMultiplier);
        float cx = e.x + e.width / 2, cy = e.y + e.height / 2;
        explosions.add(new Explosion(cx, cy, e.isBoss() ? 230 : e.width * 1.55f));
        burst(cx, cy, e.isBoss() ? 28 : 8, e.isBoss() ? Ui.ORANGE : Ui.CYAN);
        game.audio.explosion(e.isBoss());
        player.overload = Math.min(100, player.overload + (e.isBoss() ? 100 : 8));
        player.abilities.chargeShield(e.isBoss() ? 60f : 4f);
        if (!e.isBoss() && MathUtils.randomBoolean(difficulty.pickupChance)) spawnPickup(e.x + e.width / 2f, e.y);
        if (e.isBoss()) {
            score += player.hp * 750;
            player.abilities.addEmp();
        }
    }

    private void spawnPickup(float x, float y) {
        float roll = MathUtils.random();
        Pickup.Type type;
        if (player.hp < player.maxHp && roll < .16f) type = Pickup.Type.REPAIR;
        else if (player.abilities.empCharges() < 2 && roll < .30f) type = Pickup.Type.EMP;
        else if (player.abilities.shieldCharge() < 100f && roll < .68f) type = Pickup.Type.SHIELD;
        else type = Pickup.Type.OVERLOAD;
        pickups.add(new Pickup(type, x, y));
    }

    private void damagePlayer() {
        if (player.invulnerable > 0 || player.abilities.shieldActive()) return;
        player.hp--; player.invulnerable = 1.45f; player.overload = Math.max(0, player.overload - 20);
        hitsThisWave++;
        rating.breakChain();
        explosions.add(new Explosion(player.x + player.width / 2, player.y + player.height / 2, 58));
        burst(player.x + player.width / 2, player.y + player.height / 2, 12, Ui.CYAN);
        game.audio.explosion(false);
        if (player.hp <= 0)
            game.states.set(new GameOverState(game, score, wave, false, difficulty, rating.bestChain(), grazes));
    }

    private void impact(float x, float y, Color color) {
        explosions.add(new Explosion(x, y, 22));
        burst(x, y, 3, color);
        game.audio.impact();
    }

    private void burst(float x, float y, int amount, Color color) {
        int count = Math.min(amount, MAX_SPARKS - sparks.size);
        for (int i = 0; i < count; i++) {
            float angle = MathUtils.random(360f), speed = MathUtils.random(45f, 190f);
            sparks.add(new Spark(x, y, MathUtils.cosDeg(angle) * speed, MathUtils.sinDeg(angle) * speed,
                MathUtils.random(.18f, .52f), MathUtils.random(2f, 5f), i % 3 == 0 ? Color.WHITE : color));
        }
    }

    private void spawnBullet(float x, float y, float dx, float dy, float speed, float damage, boolean playerOwned) {
        Bullet b = bulletPool.obtain(); b.init(x, y, dx, dy, speed, damage, playerOwned); bullets.add(b);
    }

    private void freeBullet(int index) {
        Bullet b = bullets.removeIndex(index); bulletPool.free(b);
    }

    private void spawnWave() {
        // Transition projectiles fade while moving instead of being mass-reset on this frame.
        pendingShooter = null;
        shotTelegraph = 0;
        formationDirection = 1;
        waveGrace = Campaign.isBossWave(wave) ? 3.2f : 2.5f;
        enemyShotCooldown = waveGrace + .4f;
        hitsThisWave = 0;
        waveCounterText = "SETOR " + (wave < 10 ? "0" : "") + wave + " / " + difficulty.maxWave;
        bossCounterText = "CHEFE · " + waveCounterText;
        if (Campaign.isBossWave(wave)) {
            spawnBoss(Campaign.bossType(wave, difficulty.maxWave));
            return;
        }
        spawnRegularWave();
    }

    private void spawnRegularWave() {
        int slot = (wave - 1) % Campaign.WAVES_PER_BOSS;
        int cycle = (wave - 1) / Campaign.WAVES_PER_BOSS;
        int bonus = difficulty.formationBonus;
        switch (slot) {
            case 0 -> spawnGrid(3 + (bonus > 1 ? 1 : 0), 5 + bonus, cycle, 0);
            case 1 -> spawnVFormation(9 + bonus * 2, cycle);
            case 2 -> spawnGrid(4, 6 + bonus, cycle, 1);
            case 3 -> spawnGrid(3 + bonus, 6 + bonus, cycle, 2);
            default -> spawnGrid(4 + (bonus > 0 ? 1 : 0), 7 + bonus, cycle, 3);
        }
    }

    private void spawnGrid(int rows, int cols, int cycle, int pattern) {
        float spacingX = Math.min(70f, 420f / Math.max(1, cols - 1));
        float startX = 270f - ((cols - 1) * spacingX + 54f) / 2f;
        // Keep even the larger hard-mode formations fully below the fixed HUD.
        float startY = FORMATION_FLOOR + 10f;
        float spacingY = rows <= 1 ? 0f : Math.min(58f, (754f - startY) / (rows - 1));
        for (int row = 0; row < rows; row++) for (int col = 0; col < cols; col++) {
            int code = row * cols + col + cycle * 3 + pattern;
            Enemy.Type type;
            if (pattern >= 3 && code % 5 == 0) type = Enemy.Type.ARMORED;
            else if (pattern >= 2 && code % 4 == 0) type = Enemy.Type.SAW_DRONE;
            else if (cycle >= 2 && code % 6 == 0) type = Enemy.Type.JAMMER;
            else if (row == rows - 1 && col % 2 == 1) type = Enemy.Type.SENTINEL;
            else if (code % 5 == 0) type = Enemy.Type.UNSTABLE;
            else type = Enemy.Type.WORKER;
            addEnemy(type, startX + col * spacingX, startY + row * spacingY);
        }
    }

    private void spawnVFormation(int count, int cycle) {
        float spacing = 420f / Math.max(1, count - 1);
        int center = count / 2;
        for (int i = 0; i < count; i++) {
            int distance = Math.abs(center - i);
            Enemy.Type type = i % 5 == 0 ? Enemy.Type.JAMMER
                : i % 3 == 0 ? Enemy.Type.UNSTABLE : Enemy.Type.WORKER;
            if (cycle > 1 && i == center) type = Enemy.Type.ARMORED;
            addEnemy(type, 42 + i * spacing, 738 - distance * 24f);
        }
        addEnemy(Enemy.Type.SENTINEL, 241, 650);
    }

    private void spawnBoss(Enemy.Type type) {
        Texture texture;
        float x, y, width, height, hp;
        switch (type) {
            case BOSS_FORGE -> {
                texture = game.assets.bossForge; x = 158; y = 588; width = 224; height = 224;
                hp = difficulty.bossHp + 24;
            }
            case BOSS_REACTOR -> {
                texture = game.assets.bossReactor; x = 158; y = 582; width = 224; height = 224;
                hp = difficulty.bossHp + 38;
            }
            case BOSS_TUNG -> {
                texture = game.assets.bossTung; x = 182; y = 540; width = 176; height = 264;
                hp = difficulty.bossHp + 38;
            }
            default -> {
                texture = game.assets.boss; x = 180; y = 620; width = 180; height = 180;
                hp = difficulty.bossHp;
            }
        }
        hp *= 1f + Math.max(0, wave / Campaign.WAVES_PER_BOSS - 1) * .16f;
        Enemy boss = new Enemy(type, texture, x, y, width, height, hp);
        boss.shootTimer = 2.2f;
        boss.sync();
        enemies.add(boss);
        game.audio.bossAlert();
    }

    private void addEnemy(Enemy.Type type, float x, float y) {
        Texture texture; float width, height, hp;
        switch (type) {
            case SENTINEL -> { texture = game.assets.sentinel; width = 37; height = 54; hp = 3; }
            case UNSTABLE -> { texture = game.assets.unstable; width = 21; height = 54; hp = 1; }
            case SAW_DRONE -> { texture = game.assets.sawDrone; width = 56; height = 56; hp = 2; }
            case ARMORED -> { texture = game.assets.sentinel; width = 41; height = 60; hp = 5; }
            case JAMMER -> { texture = game.assets.unstable; width = 23; height = 58; hp = 3; }
            default -> { texture = game.assets.worker; width = 36; height = 54; hp = 1; }
        }
        int cycle = (wave - 1) / Campaign.WAVES_PER_BOSS;
        hp *= difficulty.enemyHpMultiplier * (1f + cycle * .10f);
        Enemy e = new Enemy(type, texture, x, y, width, height, hp); e.shootTimer = MathUtils.random(1f, 3f); e.sync(); enemies.add(e);
    }

    private Enemy boss() { for (Enemy e : enemies) if (e.isBoss()) return e; return null; }

    private boolean precisionMode() {
        return game.controls.pressed(GameControls.Action.PRECISION);
    }

    private boolean nearPlayer(Bullet bullet) {
        float dx = bullet.x - (player.bounds.x + player.bounds.width / 2f);
        float dy = bullet.y - (player.bounds.y + player.bounds.height / 2f);
        return dx * dx + dy * dy <= GRAZE_RADIUS_SQUARED;
    }

    private boolean nearShield(Bullet bullet) {
        float dx = bullet.x - (player.x + player.width / 2f);
        float dy = bullet.y - (player.y + player.height / 2f);
        return dx * dx + dy * dy <= SHIELD_RADIUS_SQUARED;
    }

    private void completeWave() {
        waitingForWave = true;
        upgradePending = wave < difficulty.maxWave && Campaign.offersUpgradeAfter(wave);
        upgradeRevealDelay = upgradePending ? 1.15f : 0f;
        waveDelay = upgradePending ? 3.15f : 2.2f;
        bannerTime = 0f;
        fadeBullets();
        pendingShooter = null;
        int baseBonus = wave * 300;
        int flawlessBonus = hitsThisWave == 0 ? wave * 700 : 0;
        int bonus = Math.round((baseBonus + flawlessBonus) * difficulty.scoreMultiplier);
        score += bonus;
        bonusText = (hitsThisWave == 0 ? "SETOR PERFEITO  +" : "SETOR LIMPO  +") + bonus;
        bonusTime = waveDelay;
        game.audio.waveClear();
    }

    private void fadeBullets() {
        for (int i = 0; i < bullets.size; i++) bullets.get(i).beginFade(.30f + (i % 5) * .035f);
    }

    private void clearBullets() {
        for (int i = bullets.size - 1; i >= 0; i--) freeBullet(i);
    }

    private void disruptEnemyBullets() {
        int sequence = 0;
        for (int i = 0; i < bullets.size; i++) {
            Bullet bullet = bullets.get(i);
            if (!bullet.playerOwned) bullet.beginFade(.12f + (sequence++ % 4) * .025f);
        }
    }

    public void drawScene() {
        clear(); background(scroll);
        game.batch.begin();
        for (int i = 0; i < enemies.size; i++) {
            Enemy e = enemies.get(i);
            float phase = elapsed + e.animationSeed;
            float ex = Math.round(e.x), ey = Math.round(e.y);
            float rotation = 0f;
            float scaleX = 1f, scaleY = 1f;
            switch (e.type) {
                case WORKER -> ey += Math.round(MathUtils.sin(phase * 4f));
                case SENTINEL -> ey += Math.round(MathUtils.sin(phase * 3f) * 2f);
                case UNSTABLE -> ex += Math.round(MathUtils.sin(phase * 19f) * 2f);
                case SAW_DRONE -> rotation = elapsed * 190f + e.animationSeed * 30f;
                case ARMORED -> game.batch.setColor(.78f, .9f, 1f, 1f);
                case JAMMER -> { ex += Math.round(MathUtils.sin(phase * 15f) * 3f); game.batch.setColor(.72f, .55f, 1f, 1f); }
                case BOSS_PRESS -> ey += Math.round(MathUtils.sin(phase * 2.2f) * 2f);
                case BOSS_REACTOR -> ey += Math.round(MathUtils.sin(phase * 2.6f) * 2f);
                case BOSS_FORGE -> ey += Math.round(MathUtils.sin(phase * 2f) * 2f);
                case BOSS_TUNG -> ex += Math.round(MathUtils.sin(phase * 2.6f) * 3f);
            }
            if (e.hitFlash > 0) game.batch.setColor(1f, .45f, .32f, 1f);
            else if (e.warning > 0 && ((int)(e.warning * 24) & 1) == 0) game.batch.setColor(Ui.WARNING);
            game.batch.draw(e.texture, ex, ey, e.width / 2f, e.height / 2f, e.width, e.height,
                scaleX, scaleY, rotation, 0, 0,
                e.texture.getWidth(), e.texture.getHeight(), false, false);
            game.batch.setColor(Color.WHITE);
        }
        for (int i = 0; i < pickups.size; i++) {
            Pickup pickup = pickups.get(i);
            float hover = Math.round(MathUtils.sin(elapsed * 7 + pickup.y * .02f) * 2f);
            game.batch.setColor(pickupColor(pickup.type));
            game.batch.draw(game.assets.energy, Math.round(pickup.x - 8), Math.round(pickup.y - 20 + hover),
                8, 20, 16, 40, 1, 1, 0f,
                0, 0, game.assets.energy.getWidth(), game.assets.energy.getHeight(), false, false);
            game.batch.setColor(Color.WHITE);
            Ui.textCenteredOpen(game, pickup.type.symbol, pickup.x, pickup.y + 5, .67f, Color.WHITE);
        }
        // Four-frame pixel-art engine exhaust, rendered behind the ship at integer coordinates.
        int thrusterFrame = ((int)(elapsed * (player.overloadActive ? 24f : 16f))) & 3;
        float flameHeight = Math.round(27f + player.thrust * 11f);
        float flameWidth = Math.round(flameHeight * .5f);
        float engineTop = Math.round(player.y + 19f - player.recoil * 2f);
        game.batch.setColor(player.overloadActive ? Color.WHITE : Color.WHITE);
        game.batch.draw(game.assets.playerThruster, Math.round(player.x + 13f - flameWidth / 2f),
            Math.round(engineTop - flameHeight), flameWidth, flameHeight,
            thrusterFrame * 24, 0, 24, 48, false, false);
        game.batch.draw(game.assets.playerThruster, Math.round(player.x + 51f - flameWidth / 2f),
            Math.round(engineTop - flameHeight), flameWidth, flameHeight,
            thrusterFrame * 24, 0, 24, 48, false, false);
        game.batch.setColor(Color.WHITE);
        if (player.abilities.shieldActive()) {
            float shieldSize = 108f + MathUtils.sin(elapsed * 9f) * 4f;
            float centerX = player.x + player.width / 2f, centerY = player.y + player.height / 2f;
            game.batch.setColor(1f, 1f, 1f, .88f);
            game.batch.draw(game.assets.shieldRing, centerX - shieldSize / 2f, centerY - shieldSize / 2f,
                shieldSize / 2f, shieldSize / 2f, shieldSize, shieldSize, 1f, 1f, elapsed * 22f,
                0, 0, game.assets.shieldRing.getWidth(), game.assets.shieldRing.getHeight(), false, false);
            game.batch.setColor(Color.WHITE);
        }
        if (player.invulnerable <= 0 || ((int)(player.invulnerable * 12) & 1) == 0) {
            float py = Math.round(player.y + MathUtils.sin(elapsed * 7) * 1.5f - player.recoil * 3f);
            if (player.overloadActive) game.batch.setColor(.55f, 1f, 1f, 1f);
            game.batch.draw(game.assets.player, Math.round(player.x), py, player.width / 2f, player.height / 2f,
                player.width, player.height, 1f, 1f, 0f, 0, 0,
                game.assets.player.getWidth(), game.assets.player.getHeight(), false, false);
            game.batch.setColor(Color.WHITE);
        }
        if (empPulse > 0f) {
            float progress = 1f - empPulse / .55f;
            float size = 80f + progress * 600f;
            float cx = player.x + player.width / 2f, cy = player.y + player.height / 2f;
            game.batch.setColor(1f, 1f, 1f, (1f - progress) * .92f);
            game.batch.draw(game.assets.empShockwave, cx - size / 2f, cy - size / 2f,
                size / 2f, size / 2f, size, size, 1f, 1f, -progress * 65f,
                0, 0, game.assets.empShockwave.getWidth(), game.assets.empShockwave.getHeight(), false, false);
            game.batch.setColor(Color.WHITE);
        }
        for (int i = 0; i < explosions.size; i++) {
            Explosion e = explosions.get(i);
            Texture frame = game.assets.explosion[e.frame(game.assets.explosion.length)];
            game.batch.draw(frame, Math.round(e.x - e.size / 2), Math.round(e.y - e.size / 2), e.size, e.size);
        }
        for (int i = 0; i < bullets.size; i++) {
            Bullet b = bullets.get(i);
            Texture bolt = b.playerOwned ? game.assets.playerBolt : game.assets.enemyBolt;
            float angle = MathUtils.atan2(b.dy, b.dx) * MathUtils.radiansToDegrees - 90f;
            float width = b.playerOwned ? 7f : 8f;
            float height = b.playerOwned ? 30f : 28f;
            float pulse = 1f + MathUtils.sin(b.age * 28f + b.visualPhase) * .07f;
            float alpha = b.alpha();
            game.batch.setColor(1f, 1f, 1f, alpha * .24f);
            game.batch.draw(bolt, Math.round(b.x - b.dx * 11f - width / 2f),
                Math.round(b.y - b.dy * 11f - height / 2f), width / 2f, height / 2f,
                width * .72f, height * .72f, 1, 1, angle, 0, 0,
                bolt.getWidth(), bolt.getHeight(), false, false);
            game.batch.setColor(1f, 1f, 1f, alpha);
            game.batch.draw(bolt, Math.round(b.x - width / 2f), Math.round(b.y - height / 2f),
                width / 2f, height / 2f, width * pulse, height, 1, 1, angle,
                0, 0, bolt.getWidth(), bolt.getHeight(), false, false);
            game.batch.setColor(Color.WHITE);
        }
        game.batch.end();

        Enemy activeBoss = boss();
        game.shapes.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < sparks.size; i++) {
            Spark s = sparks.get(i);
            float alpha = s.life / s.maxLife;
            game.shapes.setColor(s.color.r, s.color.g, s.color.b, alpha);
            float size = Math.max(1, Math.round(s.size * alpha));
            game.shapes.rect(Math.round(s.x), Math.round(s.y), size, size);
        }
        if (precisionMode()) {
            game.shapes.setColor(Color.WHITE);
            game.shapes.rect(Math.round(player.bounds.x + 7), Math.round(player.bounds.y + 11), 6, 6);
            game.shapes.setColor(Ui.CYAN);
            game.shapes.rect(Math.round(player.bounds.x + 9), Math.round(player.bounds.y + 13), 2, 2);
        }
        if (rating.chain() >= 2) {
            game.shapes.setColor(Ui.BAR_BACKGROUND); game.shapes.rect(185, 40, 170, 7);
            game.shapes.setColor(rating.remainingRatio() < .25f ? Ui.ORANGE : Ui.GREEN);
            game.shapes.rect(188, 42, 164 * rating.remainingRatio(), 3);
        }
        // Bespoke containment console: asymmetric rails, recessed modules and physical key sockets.
        game.shapes.setColor(Ui.HUD_BACKGROUND); game.shapes.rect(0, 810, 540, 150);
        game.shapes.setColor(Ui.PANEL_METAL); game.shapes.rect(0, 899, 540, 61);
        game.shapes.setColor(Ui.PANEL_RECESS); game.shapes.rect(8, 905, 158, 46);
        game.shapes.rect(182, 905, 190, 46); game.shapes.rect(388, 905, 144, 46);
        game.shapes.setColor(Ui.CYAN); game.shapes.rect(0, 810, 540, 3); game.shapes.rect(0, 957, 540, 3);
        game.shapes.setColor(Ui.ORANGE); game.shapes.rect(0, 810, 8, 150); game.shapes.rect(532, 810, 8, 150);
        game.shapes.setColor(Ui.HUD_DIVIDER); game.shapes.rect(0, 897, 540, 3);
        game.shapes.rect(174, 905, 2, 44); game.shapes.rect(380, 905, 2, 44);
        for (int i = 0; i < 9; i++) {
            game.shapes.setColor((i & 1) == 0 ? Ui.ORANGE : Ui.PANEL_RECESS);
            game.shapes.rect(12 + i * 18, 812, 12, 3);
            game.shapes.rect(378 + i * 18, 812, 12, 3);
        }
        Ui.techModuleOpen(game, 10, 818, 162, 73, player.overloadActive ? Color.WHITE : Ui.GREEN);
        Ui.techModuleOpen(game, 180, 818, 190, 73, Ui.CYAN);
        Ui.techModuleOpen(game, 378, 818, 152, 73, Ui.ORANGE);
        Ui.segmentedBarOpen(game, 45, 825, 116, 6, 8, player.overload / 100f,
            player.overloadActive ? Color.WHITE : Ui.GREEN);
        Ui.segmentedBarOpen(game, 215, 825, 144, 6, 8, player.abilities.shieldRatio(), Ui.CYAN);
        Ui.segmentedBarOpen(game, 413, 825, 106, 6, 2, player.abilities.empCharges() / 2f, Ui.ORANGE);
        if (activeBoss != null) {
            // Boss status lives inside the HUD so it never covers the boss, player or projectile lanes.
            game.shapes.setColor(Ui.BOSS_BAR); game.shapes.rect(187, 902, 168, 6);
            game.shapes.setColor(Ui.ORANGE);
            game.shapes.rect(187, 902, 168 * Math.max(0f, activeBoss.hp / activeBoss.maxHp), 6);
        } else {
            int markerCount = difficulty.maxWave / Campaign.WAVES_PER_BOSS;
            int completedBosses = (wave - 1) / Campaign.WAVES_PER_BOSS
                + (waitingForWave && Campaign.isBossWave(wave) ? 1 : 0);
            for (int i = 0; i < markerCount; i++) {
                game.shapes.setColor(i < completedBosses ? Ui.ORANGE : Ui.SECTOR_EMPTY);
                game.shapes.rect(187 + i * (168f / markerCount), 904, Math.max(8f, 152f / markerCount), 4);
            }
        }
        if (bannerTime > 0 || bonusTime > 0) {
            Ui.panelOpen(game, 75, 535, 390, 110, Campaign.isBossWave(wave) ? Ui.ORANGE : Ui.CYAN);
        }
        game.shapes.end();

        // All HUD glyphs share one batch, avoiding a GPU flush for every label.
        game.batch.begin();
        Ui.textOpen(game, "PONTOS", 15, 948, .67f, Ui.CYAN);
        Ui.textOpen(game, formattedScore(), 15, 921, 1.18f, Color.WHITE);
        Ui.textOpen(game, difficulty.label + " · REC " + String.format("%07d", game.records.bestScore(difficulty)), 15, 905, .48f,
            difficulty == Difficulty.IMPOSSIBLE ? Ui.RED
                : difficulty == Difficulty.HARD ? Ui.ORANGE : Color.LIGHT_GRAY);
        if (activeBoss == null) {
            Ui.textCenteredOpen(game, waveCounterText, 275, 948, .78f, Ui.ORANGE);
            Ui.textCenteredOpen(game, Campaign.sectorName(wave), 275, 923, .67f, Color.WHITE);
        } else {
            Ui.textCenteredOpen(game, bossCounterText, 275, 949, .67f, Ui.ORANGE);
            Ui.textCenteredOpen(game, activeBoss.type.label, 275, 930, .58f, Color.WHITE);
            Ui.textCenteredOpen(game, bossPhase(activeBoss), 275, 914, .5f, Ui.WARNING);
        }
        Ui.textOpen(game, "INTEGRIDADE  " + player.hp + "/" + player.maxHp, 394, 948, .60f,
            player.hp == 1 ? Ui.ORANGE : Ui.CYAN);
        for (int i = 0; i < player.maxHp; i++) {
            game.batch.setColor(i < player.hp ? Color.WHITE : Ui.LIFE_EMPTY);
            game.batch.draw(game.assets.lifeCore, 389 + i * 23, 909, 24, 24);
        }
        game.batch.setColor(Color.WHITE);
        Ui.textCenteredOpen(game, game.controls.hudKeyName(GameControls.Action.OVERDRIVE), 31, 862, .42f, Color.WHITE);
        Ui.textOpen(game, "OVERDRIVE", 45, 876, .58f,
            player.overload >= 100 || player.overloadActive ? Ui.GREEN : Color.LIGHT_GRAY);
        Ui.textOpen(game, player.overloadActive ? "ATIVO" : player.overload >= 100 ? "PRONTO" : "CARREGANDO",
            45, 848, .5f, player.overloadActive ? Color.WHITE : Color.LIGHT_GRAY);
        Ui.textCenteredOpen(game, game.controls.hudKeyName(GameControls.Action.SHIELD), 201, 862, .42f, Color.WHITE);
        Ui.textOpen(game, "CONTENÇÃO", 215, 876, .58f,
            player.abilities.shieldActive() || player.abilities.shieldCharge() >= 100f ? Ui.CYAN : Color.LIGHT_GRAY);
        Ui.textOpen(game, player.abilities.shieldActive() ? "CAMPO ATIVO" :
            player.abilities.shieldCharge() >= 100f ? "PRONTO" : "RECARREGANDO", 215, 848, .5f, Color.LIGHT_GRAY);
        Ui.textCenteredOpen(game, game.controls.hudKeyName(GameControls.Action.EMP), 399, 862, .42f, Color.WHITE);
        Ui.textOpen(game, "PULSO EMP", 413, 876, .58f,
            player.abilities.empCharges() > 0 ? Ui.ORANGE : Color.LIGHT_GRAY);
        Ui.textOpen(game, player.abilities.empCharges() + " / 2 CARGAS", 413, 848, .5f, Color.LIGHT_GRAY);
        if (bannerTime > 0) {
            Ui.textCenteredOpen(game, Campaign.isBossWave(wave) ? "ALERTA: CHEFE HOSTIL" : "SETOR " + wave,
                270, 600, 1.55f, Color.WHITE);
            Ui.textCenteredOpen(game, Campaign.sectorName(wave), 270, 557, .82f,
                Campaign.isBossWave(wave) ? Ui.ORANGE : Ui.CYAN);
        } else if (bonusTime > 0) {
            Ui.textCenteredOpen(game, bonusText, 270, 590, 1.35f, Ui.GREEN);
            Ui.textCenteredOpen(game, upgradePending ? "MÓDULO SENDO FABRICADO..." : "CADEIA MÁXIMA  " + rating.bestChain(),
                270, 555, .78f, upgradePending ? Ui.CYAN : Color.WHITE);
        }
        if (rating.chain() >= 2)
            Ui.textCenteredOpen(game, "CADEIA " + rating.chain() + "   x" + rating.multiplier(), 270, 64, .78f, Ui.GREEN);
        if (grazeFlash > 0)
            Ui.textCenteredOpen(game, "GRAZE +" + (25 * rating.multiplier()), player.x + player.width / 2f,
                player.y + player.height + 26, .67f, Ui.GREEN);
        if (abilityMessageTime > 0f)
            Ui.textCenteredOpen(game, abilityMessage, 270, 112, .82f, Ui.WARNING);
        game.batch.end();
    }

    private String formattedScore() {
        if (displayedScore == score) return scoreText;
        displayedScore = score;
        String raw = Integer.toString(Math.max(0, score));
        scoreText = raw.length() >= 7 ? raw : "0000000".substring(raw.length()) + raw;
        return scoreText;
    }

    private String bossPhase(Enemy activeBoss) {
        float ratio = activeBoss.hp / activeBoss.maxHp;
        if (activeBoss.type == Enemy.Type.BOSS_FORGE)
            return ratio > .7f ? "FASE 1 · CALDEIRA" : ratio > .3f ? "FASE 2 · PRESSÃO" : "FASE 3 · FUSÃO";
        if (activeBoss.type == Enemy.Type.BOSS_REACTOR)
            return ratio > .7f ? "FASE 1 · CARGA" : ratio > .3f ? "FASE 2 · RUPTURA" : "FASE 3 · CRÍTICO";
        if (activeBoss.type == Enemy.Type.BOSS_TUNG)
            return ratio > .7f ? "FASE 1 · BATIDA" : ratio > .3f ? "FASE 2 · TUNG TUNG" : "FASE 3 · SAHUR";
        return ratio > .7f ? "FASE 1 · VARREDURA" : ratio > .3f ? "FASE 2 · CERCO" : "FASE 3 · COLAPSO";
    }

    private Color pickupColor(Pickup.Type type) {
        return switch (type) {
            case OVERLOAD -> Ui.GREEN;
            case SHIELD -> Ui.CYAN;
            case REPAIR -> Color.WHITE;
            case EMP -> Ui.ORANGE;
        };
    }

    @Override public void dispose() {
        clearBullets();
    }
}
