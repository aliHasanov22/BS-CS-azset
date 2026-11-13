package com.teamname.mazegame.model.entity;

/**
 * Entity that possesses velocity and kinematic displacement.
 */
public abstract class DynamicEntity extends Entity {
    protected float velocityX;
    protected float velocityY;
    protected float moveSpeed;

    public DynamicEntity(float x, float y, float width, float height, float moveSpeed) {
        super(x, y, width, height);
        this.moveSpeed = moveSpeed;
        this.velocityX = 0.0f;
        this.velocityY = 0.0f;
    }

    public void setVelocity(float vx, float vy) {
        this.velocityX = vx;
        this.velocityY = vy;
    }

    public float getVelocityX() { return velocityX; }
    public float getVelocityY() { return velocityY; }
    public float getMoveSpeed() { return moveSpeed; }
    public void setMoveSpeed(float speed) { this.moveSpeed = speed; }
}
