package com.mazerunner.entities;

/**
 * Static spike trap tile that removes 1 life when touched.
 * <p>
 * Ali Hasanov created the initial Trap tile for core collision handling, and
 * Murad Macidzade finalized its obstacle contract and unit tests.
 *
 * @author Ali Hasanov
 * @author Murad Macidzade
 */
public final class Trap extends GameObject implements Damaging {

    /**
     * Creates a trap at (x, y).
     *
     * @param x grid x coordinate
     * @param y grid y coordinate
     */
    public Trap(int x, int y) {
        super(x, y);
    }

    /**
     * Returns how many lives the player loses on hit.
     *
     * @return 1 life
     */
    @Override
    public int getDamageAmount() {
        return 1;
    }
}
