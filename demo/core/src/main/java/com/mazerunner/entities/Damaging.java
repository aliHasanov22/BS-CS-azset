package com.mazerunner.entities;

/**
 * Interface for traps and enemies that hurt the player.
 *
 * @author Ali Hasanov
 */
public interface Damaging {

    /**
     * Gets how many lives one hit removes (0 if currently inactive).
     *
     * @return damage in lives
     */
    int getDamageAmount();
}
