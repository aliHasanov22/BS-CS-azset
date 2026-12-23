package com.mazerunner.entities;

/**
 * Static spike trap tile that takes 1 life when stepped on.
 * Ali Hasanov added the base trap class and Murad Macidzade tested its damage behavior.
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
