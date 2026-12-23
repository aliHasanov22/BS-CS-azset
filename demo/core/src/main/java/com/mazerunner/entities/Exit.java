package com.mazerunner.entities;

/**
 * Exit tile on the outer border of the maze.
 * Works like a wall until the player picks up a key.
 *
 * @author Ali Hasanov
 */
public final class Exit extends GameObject {

    /**
     * Creates an exit tile at (x, y).
     *
     * @param x grid x coordinate
     * @param y grid y coordinate
     */
    public Exit(int x, int y) {
        super(x, y);
    }

    /**
     * Blocks the player until they have a key.
     *
     * @param hasKey true if the player has a key
     * @return true when locked, false when open
     */
    @Override
    public boolean blocksMovement(boolean hasKey) {
        return !hasKey;
    }
}
