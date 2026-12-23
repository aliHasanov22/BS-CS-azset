package com.mazerunner.entities;

/**
 * Starting cell where the player spawns.
 *
 * @author Ali Hasanov
 */
public final class Entry extends GameObject {

    /**
     * Creates an entry tile at (x, y).
     *
     * @param x grid x coordinate
     * @param y grid y coordinate
     */
    public Entry(int x, int y) {
        super(x, y);
    }
}
