package com.mazerunner.entities;

import com.mazerunner.core.GameWorld;
import com.mazerunner.map.GridPosition;

/**
 * Base class for every object on the maze grid.
 * Stores the (x, y) cell coordinates and basic grid collision check.
 *
 * @author Ali Hasanov
 */
public abstract class GameObject implements Collidable {

    private int x;
    private int y;

    /**
     * Creates an object at (x, y).
     *
     * @param x grid x coordinate
     * @param y grid y coordinate
     */
    protected GameObject(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Gets the x cell coordinate.
     *
     * @return grid x
     */
    public int getX() {
        return x;
    }

    /**
     * Gets the y cell coordinate.
     *
     * @return grid y
     */
    public int getY() {
        return y;
    }

    /**
     * Gets the current (x, y) cell as a GridPosition.
     *
     * @return current position
     */
    public GridPosition getPosition() {
        return new GridPosition(x, y);
    }

    /**
     * Moves this object to another cell.
     *
     * @param newX new x coordinate
     * @param newY new y coordinate
     */
    protected void setPosition(int newX, int newY) {
        x = newX;
        y = newY;
    }

    /**
     * Checks if this tile blocks walking onto it. False by default.
     *
     * @param hasKey true if the player has a key
     * @return true if blocked
     */
    public boolean blocksMovement(boolean hasKey) {
        return false;
    }

    /**
     * Updates this object for one frame. Static tiles do nothing by default.
     *
     * @param deltaSeconds frame time in seconds
     * @param world current game world
     */
    public void update(float deltaSeconds, GameWorld world) {
    }

    /**
     * Checks if another object is on the same (x, y) cell.
     *
     * @param other other object to check
     * @return true if both are on the same cell
     */
    @Override
    public boolean collidesWith(GameObject other) {
        return other != null && x == other.x && y == other.y;
    }
}
