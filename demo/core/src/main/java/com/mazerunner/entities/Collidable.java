package com.mazerunner.entities;

/**
 * Interface for objects that can collide on the grid.
 *
 * @author Ali Hasanov
 */
public interface Collidable {

    /**
     * Checks if this object is on the same cell as another object.
     *
     * @param other other object to check
     * @return true if both are on the same grid cell
     */
    boolean collidesWith(GameObject other);
}
