package com.teamname.mazegame.model.entity;

import com.teamname.mazegame.core.AppConfig;

/**
 * Locked Portal of Dawn (Exit Door). Unlocks when the player retrieves the key.
 */
public class ExitPortal extends Entity {
    private boolean unlocked;
    private float pulseTimer;

    public ExitPortal(float x, float y) {
        super(x, y, AppConfig.TILE_SIZE * 0.95f, AppConfig.TILE_SIZE * 0.95f);
        this.unlocked = false;
        this.pulseTimer = 0.0f;
    }

    @Override
    public void update(float delta) {
        pulseTimer += delta;
    }

    public void unlock() {
        this.unlocked = true;
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public float getPulseFactor() {
        return 0.7f + 0.3f * (float) Math.sin(pulseTimer * 3.0);
    }
}
