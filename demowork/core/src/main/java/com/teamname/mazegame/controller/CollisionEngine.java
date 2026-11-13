package com.teamname.mazegame.controller;

import com.teamname.mazegame.core.AppConfig;
import com.teamname.mazegame.model.collision.BoundingBox2D;
import com.teamname.mazegame.model.entity.*;
import com.teamname.mazegame.model.world.GameWorld;
import com.teamname.mazegame.model.world.MazeGrid;

/**
 * Executes broad-phase and narrow-phase AABB collision detection,
 * resolves wall collisions with corner-sliding, and manages hazard damage debounce.
 */
public class CollisionEngine {
    private final GameWorld world;

    public CollisionEngine(GameWorld world) {
        this.world = world;
    }

    public void update(float delta) {
        if (world == null || world.getState().isPaused() || 
            world.getState().isGameOver() || world.getState().isVictory()) {
            return;
        }

        Player player = world.getPlayer();
        if (player != null && player.isActive()) {
            resolveDynamicEntityMovement(player, delta, true);
        }

        for (GargoyleEnemy enemy : world.getEnemies()) {
            if (enemy.isActive()) {
                boolean hitWall = resolveDynamicEntityMovement(enemy, delta, false);
                if (hitWall) {
                    enemy.reverseDirection();
                }
            }
        }

        checkEntityInteractions();
    }

    /**
     * Resolves kinematic displacement along decoupled X and Y axes,
     * enabling fluid sliding along wall faces and preventing corner sticking.
     */
    private boolean resolveDynamicEntityMovement(DynamicEntity entity, float delta, boolean isPlayer) {
        float tileSize = AppConfig.TILE_SIZE;
        MazeGrid grid = world.getGrid();
        boolean collided = false;

        float vx = entity.getVelocityX();
        float vy = entity.getVelocityY();

        float oldX = entity.getX();
        float oldY = entity.getY();

        // 1. Resolve Horizontal (X) Movement
        float targetX = oldX + vx * delta;
        float currentY = oldY;
        entity.setPosition(targetX, currentY);
        BoundingBox2D boxX = entity.getBoundingBox();

        int minCol = (int) Math.floor(boxX.getMinX() / tileSize);
        int maxCol = (int) Math.floor(boxX.getMaxX() / tileSize);
        int minRow = (int) Math.floor(boxX.getMinY() / tileSize);
        int maxRow = (int) Math.floor(boxX.getMaxY() / tileSize);

        for (int r = minRow; r <= maxRow; r++) {
            for (int c = minCol; c <= maxCol; c++) {
                if (isTileSolidForEntity(c, r, isPlayer)) {
                    collided = true;
                    if (vx > 0.0f) { // Moving East
                        float tileLeftEdge = c * tileSize;
                        targetX = tileLeftEdge - entity.getWidth() * 0.5f - 0.01f;
                    } else if (vx < 0.0f) { // Moving West
                        float tileRightEdge = (c + 1) * tileSize;
                        targetX = tileRightEdge + entity.getWidth() * 0.5f + 0.01f;
                    }
                    entity.setPosition(targetX, currentY);
                    break;
                }
            }
        }

        // 2. Resolve Vertical (Y) Movement
        float currentX = entity.getX();
        float targetY = oldY + vy * delta;
        entity.setPosition(currentX, targetY);
        BoundingBox2D boxY = entity.getBoundingBox();

        minCol = (int) Math.floor(boxY.getMinX() / tileSize);
        maxCol = (int) Math.floor(boxY.getMaxX() / tileSize);
        minRow = (int) Math.floor(boxY.getMinY() / tileSize);
        int maxRowY = (int) Math.floor(boxY.getMaxY() / tileSize);

        for (int r = minRow; r <= maxRowY; r++) {
            for (int c = minCol; c <= maxCol; c++) {
                if (isTileSolidForEntity(c, r, isPlayer)) {
                    collided = true;
                    if (vy > 0.0f) { // Moving North
                        float tileBottomEdge = r * tileSize;
                        targetY = tileBottomEdge - entity.getHeight() * 0.5f - 0.01f;
                    } else if (vy < 0.0f) { // Moving South
                        float tileTopEdge = (r + 1) * tileSize;
                        targetY = tileTopEdge + entity.getHeight() * 0.5f + 0.01f;
                    }
                    entity.setPosition(currentX, targetY);
                    break;
                }
            }
        }

        // Also check collision against ChronoBarriers when in lethal/solid phase
        for (ChronoBarrier barrier : world.getBarriers()) {
            if (barrier.isActive() && barrier.isSolid()) {
                if (entity.getBoundingBox().intersects(barrier.getBoundingBox())) {
                    collided = true;
                    // Reset to previous safe coordinates
                    entity.setPosition(oldX, oldY);
                }
            }
        }

        return collided;
    }

    private boolean isTileSolidForEntity(int col, int row, boolean isPlayer) {
        MazeGrid grid = world.getGrid();
        if (!grid.isWithinBounds(col, row)) {
            return true; // Boundaries are solid
        }
        if (grid.isSolid(col, row)) {
            // Exit portal is solid only if player hasn't unlocked it yet
            if (world.getExitPortal() != null && !world.getExitPortal().isUnlocked()) {
                return true;
            }
            // If unlocked, exit is passable for player
            if (grid.getTile(col, row).getId() == 4) {
                return !world.getState().hasKey();
            }
            return true;
        }
        return false;
    }

    /**
     * Checks overlaps between player and dynamic entities, items, and hazards.
     */
    private void checkEntityInteractions() {
        Player player = world.getPlayer();
        if (player == null || !player.isActive()) return;

        BoundingBox2D playerBox = player.getBoundingBox();

        // 1. Check Key Item Collection
        KeyItem key = world.getKeyItem();
        if (key != null && key.isActive() && !key.isCollected()) {
            if (playerBox.intersects(key.getBoundingBox())) {
                key.collect();
                world.getState().collectKey();
            }
        }

        // 2. Check Exit Portal
        ExitPortal portal = world.getExitPortal();
        if (portal != null && portal.isActive()) {
            if (playerBox.intersects(portal.getBoundingBox())) {
                if (portal.isUnlocked()) {
                    world.getState().achieveVictory();
                }
            }
        }

        // 3. Check Hazards (Enemies, Spike Traps, Chrono Barriers)
        if (!player.isInvulnerable()) {
            // Check moving enemies
            for (GargoyleEnemy enemy : world.getEnemies()) {
                if (enemy.isActive() && playerBox.intersects(enemy.getBoundingBox())) {
                    applyPlayerDamage(player, 1, enemy.getX(), enemy.getY());
                    return;
                }
            }

            // Check static spike traps
            for (SpikeTrap trap : world.getTraps()) {
                if (trap.isActive() && trap.isLethal()) {
                    if (playerBox.intersects(trap.getBoundingBox())) {
                        applyPlayerDamage(player, 1, trap.getX(), trap.getY());
                        return;
                    }
                }
            }

            // Check Chrono-Resonance Barriers
            for (ChronoBarrier barrier : world.getBarriers()) {
                if (barrier.isActive() && barrier.isDamaging()) {
                    if (playerBox.intersects(barrier.getBoundingBox())) {
                        applyPlayerDamage(player, 1, barrier.getX(), barrier.getY());
                        return;
                    }
                }
            }
        }
    }

    private void applyPlayerDamage(Player player, int amount, float hazardX, float hazardY) {
        world.getState().takeDamage(amount);
        player.triggerInvulnerability(AppConfig.DAMAGE_DEBOUNCE_TIME);

        // Calculate subtle directional knockback away from hazard center
        float diffX = player.getX() - hazardX;
        float diffY = player.getY() - hazardY;
        float length = (float) Math.sqrt(diffX * diffX + diffY * diffY);
        if (length > 0.001f) {
            float knockDistance = 14.0f;
            float knockX = (diffX / length) * knockDistance;
            float knockY = (diffY / length) * knockDistance;
            // Test if knockback position is clear of solid walls
            float newX = player.getX() + knockX;
            float newY = player.getY() + knockY;
            int col = (int) (newX / AppConfig.TILE_SIZE);
            int row = (int) (newY / AppConfig.TILE_SIZE);
            if (!world.getGrid().isSolid(col, row)) {
                player.setPosition(newX, newY);
            }
        }
    }
}
