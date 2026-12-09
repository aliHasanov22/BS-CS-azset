package com.mazerunner.entities;

import com.mazerunner.core.GameWorld;

/**
 * Floor spike trap that turns on and off every 2 seconds.
 * When active it hurts the player; when off the player can walk over it safely.
 *
 * @author Murad Macidzade
 */
public final class TimedSpikeTrap extends GameObject implements Damaging {

    /** Seconds before the spikes switch between on and off. */
    public static final float TOGGLE_INTERVAL_SECONDS = 2.0f;

    private float timer;
    private boolean active = true;

    /**
     * Creates a timed spike trap at (x, y).
     *
     * @param x grid x coordinate
     * @param y grid y coordinate
     */
    public TimedSpikeTrap(int x, int y) {
        super(x, y);
    }

    /**
     * Updates the timer and flips the spikes on or off every 2 seconds.
     *
     * @param deltaSeconds frame time in seconds
     * @param world        current game world
     */
    @Override
    public void update(float deltaSeconds, GameWorld world) {
        if (deltaSeconds <= 0) {
            return;
        }
        timer += deltaSeconds;
        if (timer >= TOGGLE_INTERVAL_SECONDS) {
            timer -= TOGGLE_INTERVAL_SECONDS;
            active = !active;
        }
    }

    /**
     * Returns 1 damage when spikes are up, or 0 when spikes are down.
     *
     * @return damage amount (1 or 0)
     */
    @Override
    public int getDamageAmount() {
        if (active) {
            return 1;
        }
        return 0;
    }

    /**
     * Checks if the spikes are currently up.
     *
     * @return true if spikes are active
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Resets the trap timer and sets spikes back to active for a new game.
     */
    public void resetForNewGame() {
        timer = 0;
        active = true;
    }
}
