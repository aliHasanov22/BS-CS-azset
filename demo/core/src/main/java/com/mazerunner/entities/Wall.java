package com.mazerunner.entities;

/**
 * Solid wall tile that nobody can walk through.
 *
 * @author Ali Hasanov
 */
public final class Wall extends GameObject {

    /**
     * Creates a wall tile at (x, y).
     *
     * @param x grid x coordinate
     * @param y grid y coordinate
     */
    public Wall(int x, int y) {
        super(x, y);
    }

    /**
     * Always blocks movement, even if the player has a key.
     *
     * @param hasKey ignored for walls
     * @return always true
     */
    @Override
    public boolean blocksMovement(boolean hasKey) {
        return true;
    }
}
