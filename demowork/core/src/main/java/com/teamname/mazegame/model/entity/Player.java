package com.teamname.mazegame.model.entity;

import com.teamname.mazegame.core.AppConfig;

/**
 * Player character entity with responsive movement, damage handling, and invulnerability debounce.
 */
public class Player extends DynamicEntity {
    private float invulnerabilityTimer;
    private boolean invulnerable;
    private float flashTimer;
    private boolean flashVisible;

    public Player(float x, float y) {
        super(x, y, AppConfig.PLAYER_HITBOX_SIZE, AppConfig.PLAYER_HITBOX_SIZE, AppConfig.PLAYER_SPEED);
        this.invulnerabilityTimer = 0.0f;
        this.invulnerable = false;
        this.flashTimer = 0.0f;
        this.flashVisible = true;
    }

    @Override
    public void update(float delta) {
        if (invulnerable) {
            invulnerabilityTimer -= delta;
            flashTimer += delta;
            // Rapid 10Hz flash during invulnerability
            flashVisible = ((int) (flashTimer * 14.0f) % 2) == 0;

            if (invulnerabilityTimer <= 0.0f) {
                invulnerable = false;
                invulnerabilityTimer = 0.0f;
                flashVisible = true;
            }
        } else {
            flashVisible = true;
        }
    }

    public void triggerInvulnerability(float duration) {
        this.invulnerable = true;
        this.invulnerabilityTimer = duration;
        this.flashTimer = 0.0f;
    }

    public boolean isInvulnerable() {
        return invulnerable;
    }

    public boolean isFlashVisible() {
        return flashVisible;
    }

    public float getInvulnerabilityRatio() {
        return invulnerable ? (invulnerabilityTimer / AppConfig.DAMAGE_DEBOUNCE_TIME) : 0.0f;
    }
}
