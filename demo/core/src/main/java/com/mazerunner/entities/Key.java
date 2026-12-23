package com.mazerunner.entities;

import com.mazerunner.core.GameWorld;
import com.mazerunner.events.GameEvent;

/**
 * Key item that the player must pick up to open the exit.
 *
 * @author Ali Hasanov
 */
public final class Key extends GameObject implements Collectable {

    /**
     * Creates a key at (x, y).
     *
     * @param x grid x coordinate
     * @param y grid y coordinate
     */
    public Key(int x, int y) {
        super(x, y);
    }

    /**
     * Gives the player a key, adds 100 points, and sends KeyCollectedEvent.
     *
     * @param world current game world
     * @param player player picking up the key
     */
    @Override
    public void collect(GameWorld world, Player player) {
        player.addKey();
        world.addScore(100, "Key collected");
        world.getEventBus().publish(new GameEvent(GameEvent.KEY_COLLECTED, getPosition(), world.getScore()));
    }
}
