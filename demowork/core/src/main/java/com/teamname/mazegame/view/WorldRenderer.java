package com.teamname.mazegame.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;
import com.teamname.mazegame.core.AppConfig;
import com.teamname.mazegame.model.entity.*;
import com.teamname.mazegame.model.world.GameWorld;
import com.teamname.mazegame.model.world.MazeGrid;
import com.teamname.mazegame.model.world.TileType;

/**
 * High-performance 2D world renderer rendering the maze labyrinth,
 * characters, items, traps, and hazards using layered geometric rasterization.
 */
public class WorldRenderer implements Disposable {
    private final ShapeRenderer shapeRenderer;
    private float animationTime = 0.0f;

    public WorldRenderer() {
        this.shapeRenderer = new ShapeRenderer();
    }

    public void render(GameWorld world, OrthographicCamera camera, float delta) {
        if (world == null || camera == null) return;
        animationTime += delta;

        // Clear screen with deep obsidian void
        Gdx.gl.glClearColor(AppConfig.COLOR_VOID.r, AppConfig.COLOR_VOID.g, AppConfig.COLOR_VOID.b, 1.0f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Enable alpha blending for glowing effects
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(camera.combined);

        renderMazeGrid(world.getGrid());
        renderTraps(world);
        renderBarriers(world);
        renderKeyAndPortal(world);
        renderEnemies(world);
        renderPlayer(world.getPlayer());
    }

    private void renderMazeGrid(MazeGrid grid) {
        if (grid == null) return;
        float tileSize = AppConfig.TILE_SIZE;

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (int r = 0; r < grid.getHeight(); r++) {
            for (int c = 0; c < grid.getWidth(); c++) {
                float x = c * tileSize;
                float y = r * tileSize;
                TileType type = grid.getTile(c, r);

                if (type == TileType.WALL) {
                    // Deep slate stone block
                    shapeRenderer.setColor(AppConfig.COLOR_WALL);
                    shapeRenderer.rect(x, y, tileSize, tileSize);

                    // Top/left stone highlight
                    shapeRenderer.setColor(0.20f, 0.25f, 0.33f, 1.0f);
                    shapeRenderer.rect(x + 2, y + tileSize - 4, tileSize - 4, 3);
                    shapeRenderer.rect(x + 2, y + 2, 3, tileSize - 4);

                    // Bottom/right drop shadow
                    shapeRenderer.setColor(0.07f, 0.09f, 0.12f, 1.0f);
                    shapeRenderer.rect(x + 2, y + 2, tileSize - 4, 3);
                    shapeRenderer.rect(x + tileSize - 4, y + 2, 3, tileSize - 4);
                } else {
                    // Floor tile (alternating flagstone pattern)
                    Color floorCol = ((r + c) % 2 == 0) ? AppConfig.COLOR_FLOOR : AppConfig.COLOR_FLOOR_ALT;
                    shapeRenderer.setColor(floorCol);
                    shapeRenderer.rect(x, y, tileSize, tileSize);

                    // Subtle mortar seam lines
                    shapeRenderer.setColor(0.13f, 0.16f, 0.22f, 0.5f);
                    shapeRenderer.rect(x, y, tileSize, 1);
                    shapeRenderer.rect(x, y, 1, tileSize);
                }
            }
        }
        shapeRenderer.end();
    }

    private void renderTraps(GameWorld world) {
        float tileSize = AppConfig.TILE_SIZE;
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (SpikeTrap trap : world.getTraps()) {
            if (!trap.isActive()) continue;
            float cx = trap.getX();
            float cy = trap.getY();
            float halfS = trap.getWidth() * 0.5f;

            if (trap.getState() == SpikeTrap.State.DORMANT) {
                // Dormant: Recessed floor grill
                shapeRenderer.setColor(AppConfig.COLOR_TRAP_DORMANT);
                shapeRenderer.rect(cx - halfS, cy - halfS, trap.getWidth(), trap.getHeight());
                shapeRenderer.setColor(0.12f, 0.14f, 0.18f, 1.0f);
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        shapeRenderer.circle(cx + i * 10, cy + j * 10, 2.5f);
                    }
                }
            } else if (trap.getState() == SpikeTrap.State.ARMING) {
                // Arming: Warning pulsating crimson runes
                float alpha = 0.5f + 0.5f * (float) Math.sin(animationTime * 15.0);
                shapeRenderer.setColor(0.9f, 0.5f, 0.1f, alpha);
                shapeRenderer.rect(cx - halfS, cy - halfS, trap.getWidth(), trap.getHeight());
                shapeRenderer.setColor(1.0f, 0.8f, 0.0f, 1.0f);
                shapeRenderer.circle(cx, cy, 6.0f);
            } else if (trap.getState() == SpikeTrap.State.ACTIVE) {
                // Active: Extended sharp steel spikes
                shapeRenderer.setColor(AppConfig.COLOR_TRAP_ACTIVE);
                shapeRenderer.rect(cx - halfS, cy - halfS, trap.getWidth(), trap.getHeight());

                shapeRenderer.setColor(0.95f, 0.95f, 0.95f, 1.0f);
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        float sx = cx + i * 11;
                        float sy = cy + j * 11;
                        shapeRenderer.triangle(sx - 4, sy - 4, sx + 4, sy - 4, sx, sy + 7);
                    }
                }
            }
        }
        shapeRenderer.end();
    }

    private void renderBarriers(GameWorld world) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (ChronoBarrier barrier : world.getBarriers()) {
            if (!barrier.isActive()) continue;
            float cx = barrier.getX();
            float cy = barrier.getY();
            float hw = barrier.getWidth() * 0.5f;
            float hh = barrier.getHeight() * 0.5f;

            if (barrier.getPhase() == ChronoBarrier.Phase.PERMEABLE) {
                // Phase 1: Translucent blue ethereal rift
                shapeRenderer.setColor(AppConfig.COLOR_BARRIER_COLD);
                shapeRenderer.rect(cx - hw, cy - hh, barrier.getWidth(), barrier.getHeight());
            } else if (barrier.getPhase() == ChronoBarrier.Phase.WARNING) {
                // Phase 2: Electric purple warning field
                float pulse = 0.5f + 0.4f * (float) Math.sin(animationTime * 18.0);
                shapeRenderer.setColor(0.8f, 0.3f, 1.0f, pulse);
                shapeRenderer.rect(cx - hw, cy - hh, barrier.getWidth(), barrier.getHeight());
            } else if (barrier.getPhase() == ChronoBarrier.Phase.LETHAL) {
                // Phase 3: Solid impassable lethal violet energy
                shapeRenderer.setColor(AppConfig.COLOR_BARRIER_HOT);
                shapeRenderer.rect(cx - hw, cy - hh, barrier.getWidth(), barrier.getHeight());

                // Glowing border
                shapeRenderer.setColor(1.0f, 0.4f, 1.0f, 1.0f);
                shapeRenderer.rect(cx - hw + 2, cy - hh + 2, barrier.getWidth() - 4, 3);
                shapeRenderer.rect(cx - hw + 2, cy + hh - 5, barrier.getWidth() - 4, 3);
            }
        }
        shapeRenderer.end();
    }

    private void renderKeyAndPortal(GameWorld world) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Render Sunstone Key
        KeyItem key = world.getKeyItem();
        if (key != null && key.isActive() && !key.isCollected()) {
            float kx = key.getX();
            float ky = key.getY() + key.getFloatOffset();

            // Shimmering golden glow halo
            float glowAlpha = 0.3f + 0.2f * (float) Math.sin(animationTime * 6.0);
            shapeRenderer.setColor(1.0f, 0.85f, 0.2f, glowAlpha);
            shapeRenderer.circle(kx, ky, 18.0f);

            // Key bow (circle)
            shapeRenderer.setColor(AppConfig.COLOR_KEY);
            shapeRenderer.circle(kx, ky + 4, 8.0f);
            shapeRenderer.setColor(AppConfig.COLOR_FLOOR);
            shapeRenderer.circle(kx, ky + 4, 4.0f);

            // Key stem and teeth
            shapeRenderer.setColor(AppConfig.COLOR_KEY);
            shapeRenderer.rect(kx - 2, ky - 10, 4, 12);
            shapeRenderer.rect(kx + 2, ky - 8, 5, 3);
            shapeRenderer.rect(kx + 2, ky - 4, 4, 3);
        }

        // Render Portal of Dawn
        ExitPortal portal = world.getExitPortal();
        if (portal != null && portal.isActive()) {
            float px = portal.getX();
            float py = portal.getY();
            float pw = portal.getWidth();
            float ph = portal.getHeight();

            // Stone arch frame
            shapeRenderer.setColor(0.18f, 0.22f, 0.28f, 1.0f);
            shapeRenderer.rect(px - pw * 0.5f, py - ph * 0.5f, pw, ph);

            if (!portal.isUnlocked()) {
                // Locked Portal: Dark red core with dormant runes
                shapeRenderer.setColor(AppConfig.COLOR_PORTAL_LOCKED);
                shapeRenderer.circle(px, py, pw * 0.3f);
                shapeRenderer.setColor(0.1f, 0.1f, 0.1f, 1.0f);
                shapeRenderer.circle(px, py, pw * 0.15f);
            } else {
                // Unlocked Portal: Radiant celestial cyan swirling vortex
                float pulse = portal.getPulseFactor();
                shapeRenderer.setColor(0.0f, 0.9f, 1.0f, 0.4f * pulse);
                shapeRenderer.circle(px, py, pw * 0.45f * pulse);

                shapeRenderer.setColor(AppConfig.COLOR_PORTAL_OPEN);
                shapeRenderer.circle(px, py, pw * 0.3f);

                shapeRenderer.setColor(1.0f, 1.0f, 1.0f, 0.9f);
                shapeRenderer.circle(px, py, pw * 0.12f);
            }
        }

        shapeRenderer.end();
    }

    private void renderEnemies(GameWorld world) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (GargoyleEnemy enemy : world.getEnemies()) {
            if (!enemy.isActive()) continue;
            float ex = enemy.getX();
            float ey = enemy.getY();
            float ew = enemy.getWidth();
            float eh = enemy.getHeight();

            // Shadow beneath enemy
            shapeRenderer.setColor(0.05f, 0.05f, 0.08f, 0.6f);
            shapeRenderer.ellipse(ex - ew * 0.45f, ey - eh * 0.55f, ew * 0.9f, eh * 0.35f);

            // Dark stone gargoyle body
            shapeRenderer.setColor(AppConfig.COLOR_ENEMY);
            shapeRenderer.circle(ex, ey, ew * 0.42f);

            // Armored chestplate
            shapeRenderer.setColor(0.35f, 0.1f, 0.15f, 1.0f);
            shapeRenderer.circle(ex, ey - 2, ew * 0.28f);

            // Menacing glowing crimson eyes
            float eyeDir = enemy.isMovingHorizontal() ? (enemy.getDirection() * 4.0f) : 0.0f;
            shapeRenderer.setColor(1.0f, 0.1f, 0.2f, 1.0f);
            shapeRenderer.circle(ex - 4 + eyeDir, ey + 4, 3.0f);
            shapeRenderer.circle(ex + 4 + eyeDir, ey + 4, 3.0f);

            // Eye glint
            shapeRenderer.setColor(1.0f, 0.9f, 0.9f, 1.0f);
            shapeRenderer.circle(ex - 4 + eyeDir, ey + 4, 1.0f);
            shapeRenderer.circle(ex + 4 + eyeDir, ey + 4, 1.0f);
        }

        shapeRenderer.end();
    }

    private void renderPlayer(Player player) {
        if (player == null || !player.isActive()) return;
        if (!player.isFlashVisible()) return; // Flash off during invulnerability debounce

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        float px = player.getX();
        float py = player.getY();
        float pw = player.getWidth();
        float ph = player.getHeight();

        // Soft torchlight halo
        shapeRenderer.setColor(1.0f, 0.75f, 0.2f, 0.18f);
        shapeRenderer.circle(px, py, pw * 1.6f);

        // Ground shadow
        shapeRenderer.setColor(0.05f, 0.05f, 0.08f, 0.55f);
        shapeRenderer.ellipse(px - pw * 0.45f, py - ph * 0.5f, pw * 0.9f, ph * 0.35f);

        // Warm amber adventurer cloak/tunic
        shapeRenderer.setColor(AppConfig.COLOR_PLAYER);
        shapeRenderer.circle(px, py, pw * 0.42f);

        // Scout leather vest
        shapeRenderer.setColor(0.6f, 0.38f, 0.1f, 1.0f);
        shapeRenderer.circle(px, py - 2, pw * 0.28f);

        // Scout adventurer head/cowl
        shapeRenderer.setColor(0.95f, 0.85f, 0.7f, 1.0f);
        shapeRenderer.circle(px, py + 3, pw * 0.2f);

        // Amber lantern in hand
        shapeRenderer.setColor(1.0f, 0.85f, 0.1f, 1.0f);
        shapeRenderer.circle(px + 10, py - 4, 4.0f);

        // Invulnerability protective shield shimmer
        if (player.isInvulnerable()) {
            float shieldAlpha = 0.35f + 0.25f * (float) Math.sin(animationTime * 20.0);
            shapeRenderer.setColor(0.3f, 0.8f, 1.0f, shieldAlpha);
            shapeRenderer.circle(px, py, pw * 0.65f);
        }

        shapeRenderer.end();
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
    }
}
