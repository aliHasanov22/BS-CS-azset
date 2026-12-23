package com.mazerunner.entities;

import com.mazerunner.core.GameWorld;
import com.mazerunner.events.GameEvent;

/**
 * Pickup item that gives +1 life (or bonus points if lives are full).
 *
 * @author Ali Hasanov
 */
public final class ExtraLife extends GameObject implements Collectable {

    /**
     * Creates an extra life item at (x, y).
     *
     * @param x grid x coordinate
     * @param y grid y coordinate
     */
    public ExtraLife(int x, int y) {
        super(x, y);
    }

    /**
     * Gives +1 life and 150 points, or 300 points if already at max lives.
     *
     * @param world current game world
     * @param player player picking up the item
     */
    @Override
    public void collect(GameWorld world, Player player) {
        boolean added = player.addLife();
        if (added) {
            world.addScore(150, "Extra life collected");
        } else {
            world.addScore(300, "Extra life converted to score");
        }
        world.getEventBus().publish(new GameEvent(GameEvent.EXTRA_LIFE_COLLECTED, world.getScore()));
    }
}
