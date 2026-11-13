package com.teamname.mazegame.model.entity;

import com.teamname.mazegame.core.AppConfig;

/**
 * Collectible Sunstone Key entity.
 */
public class KeyItem extends Entity {
    private boolean collected;
    private float floatTimer;

    public KeyItem(float x, float y) {
        super(x, y, AppConfig.TILE_SIZE * 0.7f, AppConfig.TILE_SIZE * 0.7f);
        this.collected = false;
        this.floatTimer = 0.0f;
    }

    @Override
    public void update(float delta) {
        if (!collected) {
            floatTimer += delta;
        }
    }

    public void collect() {
        this.collected = true;
        this.active = false;
    }

    public boolean isCollected() {
        return collected;
    }

    public float getFloatOffset() {
        return (float) Math.sin(floatTimer * 4.0) * 3.5f;
    }
}
