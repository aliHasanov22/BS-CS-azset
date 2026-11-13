package com.teamname.mazegame.model.collision;

/**
 * Axis-Aligned Bounding Box (AABB) for 2D spatial collision tests.
 */
public class BoundingBox2D {
    private float minX;
    private float minY;
    private float maxX;
    private float maxY;

    public BoundingBox2D(float minX, float minY, float maxX, float maxY) {
        set(minX, minY, maxX, maxY);
    }

    public void set(float minX, float minY, float maxX, float maxY) {
        this.minX = Math.min(minX, maxX);
        this.maxX = Math.max(minX, maxX);
        this.minY = Math.min(minY, maxY);
        this.maxY = Math.max(minY, maxY);
    }

    public void setCenterAndSize(float centerX, float centerY, float width, float height) {
        float halfW = width * 0.5f;
        float halfH = height * 0.5f;
        this.minX = centerX - halfW;
        this.maxX = centerX + halfW;
        this.minY = centerY - halfH;
        this.maxY = centerY + halfH;
    }

    public boolean intersects(BoundingBox2D other) {
        if (other == null) return false;
        return this.minX < other.maxX && this.maxX > other.minX &&
               this.minY < other.maxY && this.maxY > other.minY;
    }

    public boolean contains(float x, float y) {
        return x >= minX && x <= maxX && y >= minY && y <= maxY;
    }

    public float getMinX() { return minX; }
    public float getMinY() { return minY; }
    public float getMaxX() { return maxX; }
    public float getMaxY() { return maxY; }
    public float getWidth() { return maxX - minX; }
    public float getHeight() { return maxY - minY; }
    public float getCenterX() { return (minX + maxX) * 0.5f; }
    public float getCenterY() { return (minY + maxY) * 0.5f; }
}
