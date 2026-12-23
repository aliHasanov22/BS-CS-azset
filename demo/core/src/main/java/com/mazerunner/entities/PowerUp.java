package com.mazerunner.entities;

import com.mazerunner.core.GameWorld;
import com.mazerunner.events.GameEvent;
import com.mazerunner.items.PowerUpType;

/**
 * Power-up item that gives a short speed boost or shield.
 *
 * @author Ali Hasanov
 */
public final class PowerUp extends GameObject implements Collectable {

    private final PowerUpType type;
    private final float durationSeconds;

    /**
     * Creates a power-up at (x, y) with the given type and duration.
     *
     * @param x grid x coordinate
     * @param y grid y coordinate
     * @param type SPEED_BOOST or SHIELD
     * @param durationSeconds how many seconds the effect lasts
     */
    public PowerUp(int x, int y, PowerUpType type, float durationSeconds) {
        super(x, y);
        this.type = type;
        this.durationSeconds = durationSeconds;
    }

    /**
     * Gets what kind of power-up this is.
     *
     * @return power-up type
     */
    public PowerUpType getType() {
        return type;
    }

    /**
     * Gets how long the effect lasts in seconds.
     *
     * @return duration in seconds
     */
    public float getDurationSeconds() {
        return durationSeconds;
    }

    /**
     * Activates speed boost or shield on the player and adds 200 points.
     *
     * @param world current game world
     * @param player player picking up the power-up
     */
    @Override
    public void collect(GameWorld world, Player player) {
        if (type == PowerUpType.SPEED_BOOST) {
            player.activateSpeedBoost(durationSeconds);
        } else {
            player.activateShield(durationSeconds);
        }
        world.addScore(200, "Power-up collected");
        world.getEventBus().publish(new GameEvent(GameEvent.POWER_UP_COLLECTED, world.getScore()));
    }
}
