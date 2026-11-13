package com.teamname.mazegame.model.entity;

import com.teamname.mazegame.model.collision.BoundingBox2D;

/**
 * Base abstract game object with position, size, bounding box, and lifecycle state.
 */
public abstract class Entity {
    protected float x;
    protected float y;
    protected float width;
    protected float height;
    protected boolean active;
    protected final BoundingBox2D boundingBox;

    public Entity(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.active = true;
        this.boundingBox = new BoundingBox2D(x, y, x + width, y + height);
        updateBounds();
    }

    public abstract void update(float delta);

    protected void updateBounds() {
        boundingBox.setCenterAndSize(x, y, width, height);
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
        updateBounds();
    }

    public float getWidth() { return width; }
    public float getHeight() { return height; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public BoundingBox2D getBoundingBox() { return boundingBox; }
}
