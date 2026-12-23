package com.mazerunner.input;

/**
 * Four movement directions on the grid and their (dx, dy) step offsets.
 *
 * @author Ali Hasanov
 */
public enum Direction {
    /** Step up (y + 1). */
    UP(0, 1),

    /** Step down (y - 1). */
    DOWN(0, -1),

    /** Step left (x - 1). */
    LEFT(-1, 0),

    /** Step right (x + 1). */
    RIGHT(1, 0);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /**
     * Gets the x change for one step (-1, 0, or 1).
     *
     * @return step offset on x
     */
    public int getDx() {
        return dx;
    }

    /**
     * Gets the y change for one step (-1, 0, or 1).
     *
     * @return step offset on y
     */
    public int getDy() {
        return dy;
    }
}
