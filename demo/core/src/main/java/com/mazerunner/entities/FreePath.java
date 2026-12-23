package com.mazerunner.entities;

/**
 * Empty walkable floor cell in the maze.
 *
 * @author Ali Hasanov
 */
public final class FreePath extends GameObject {

    /**
     * Creates a free floor cell at (x, y).
     *
     * @param x grid x coordinate
     * @param y grid y coordinate
     */
    public FreePath(int x, int y) {
        super(x, y);
    }
}
