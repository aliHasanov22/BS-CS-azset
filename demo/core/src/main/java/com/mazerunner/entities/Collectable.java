package com.mazerunner.entities;

import com.mazerunner.core.GameWorld;

/**
 * Interface for items that the player can pick up.
 *
 * @author Ali Hasanov
 */
public interface Collectable {

    /**
     * Runs the item effect when the player picks it up.
     *
     * @param world current game world
     * @param player player who picked up the item
     */
    void collect(GameWorld world, Player player);
}
