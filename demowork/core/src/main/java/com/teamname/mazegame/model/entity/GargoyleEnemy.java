package com.teamname.mazegame.model.entity;

import com.teamname.mazegame.core.AppConfig;

/**
 * Dynamically patrolling enemy that reverses upon wall contact.
 */
public class GargoyleEnemy extends DynamicEntity {
    private boolean movingHorizontal;
    private int direction; // +1 or -1
    private float pauseTimer;

    public GargoyleEnemy(float x, float y, boolean movingHorizontal) {
        super(x, y, AppConfig.ENEMY_HITBOX_SIZE, AppConfig.ENEMY_HITBOX_SIZE, AppConfig.ENEMY_SPEED);
        this.movingHorizontal = movingHorizontal;
        this.direction = 1;
        this.pauseTimer = 0.0f;
        applyVelocity();
    }

    private void applyVelocity() {
        if (movingHorizontal) {
            this.velocityX = direction * moveSpeed;
            this.velocityY = 0.0f;
        } else {
            this.velocityX = 0.0f;
            this.velocityY = direction * moveSpeed;
        }
    }

    @Override
    public void update(float delta) {
        if (pauseTimer > 0.0f) {
            pauseTimer -= delta;
            this.velocityX = 0.0f;
            this.velocityY = 0.0f;
            if (pauseTimer <= 0.0f) {
                applyVelocity();
            }
        }
    }

    public void reverseDirection() {
        this.direction = -this.direction;
        this.pauseTimer = 0.25f; // Brief pause before turning around
        this.velocityX = 0.0f;
        this.velocityY = 0.0f;
    }

    public boolean isMovingHorizontal() { return movingHorizontal; }
    public int getDirection() { return direction; }
}
