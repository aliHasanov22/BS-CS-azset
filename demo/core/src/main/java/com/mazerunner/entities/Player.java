package com.mazerunner.entities;

import com.mazerunner.input.Direction;
import com.mazerunner.map.GridPosition;

/**
 * Player character on the grid. Tracks lives, keys, movement speed, and power-up timers.
 *
 * @author Ali Hasanov
 */
public final class Player extends GameObject {

    /** Starting lives for a new game. */
    public static final int DEFAULT_LIVES = 3;

    /** Maximum lives the player can have. */
    public static final int MAX_LIVES = 5;

    /** Walking speed in cells per second. */
    public static final float NORMAL_SPEED = 4.0f;

    /** Running speed (Shift held) in cells per second. */
    public static final float SPRINT_SPEED = 7.0f;

    /** Multiplier used while speed boost is active. */
    public static final float SPEED_BOOST_MULTIPLIER = 1.5f;

    private int lives;
    private int keyCount;
    private Direction direction;
    private boolean sprinting;
    private float movementProgress = 1.0f; // starts at 1 so the first key press moves right away
    private float speedBoostTime;
    private float shieldTime;

    /**
     * Creates the player at (x, y) with the given starting lives.
     *
     * @param x starting x cell
     * @param y starting y cell
     * @param lives starting life count
     */
    public Player(int x, int y, int lives) {
        super(x, y);
        this.lives = lives;
    }

    /**
     * Gets how many lives are left.
     *
     * @return remaining lives
     */
    public int getLives() {
        return lives;
    }

    /**
     * Gets how many keys the player has picked up.
     *
     * @return key count
     */
    public int getKeyCount() {
        return keyCount;
    }

    /**
     * Checks if the player has at least one key.
     *
     * @return true if keyCount is greater than 0
     */
    public boolean hasKey() {
        return keyCount > 0;
    }

    /**
     * Checks if the shield power-up is active right now.
     *
     * @return true while shield timer is above 0
     */
    public boolean hasShield() {
        return shieldTime > 0;
    }

    /**
     * Gets remaining shield time in seconds.
     *
     * @return seconds of shield left
     */
    public float getShieldTime() {
        return shieldTime;
    }

    /**
     * Gets remaining speed boost time in seconds.
     *
     * @return seconds of speed boost left
     */
    public float getSpeedBoostTime() {
        return speedBoostTime;
    }

    /**
     * Gets the movement direction currently held, or null if standing still.
     *
     * @return current direction or null
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Sets the current movement direction and whether Shift sprint is held.
     *
     * @param direction held direction, or null when no key is pressed
     * @param sprint true if sprint key is held
     */
    public void setMovement(Direction direction, boolean sprint) {
        this.direction = direction;
        this.sprinting = sprint && direction != null;
    }

    /**
     * Adds frame time to movement progress using walk, sprint, and speed boost speed.
     * When standing still, refills progress up to 1.0 so the next press responds fast.
     *
     * @param deltaSeconds frame time in seconds
     */
    public void addMovementTime(float deltaSeconds) {
        if (direction == null) {
            movementProgress = Math.min(1.0f, movementProgress + deltaSeconds * NORMAL_SPEED);
            return;
        }
        float speed = sprinting ? SPRINT_SPEED : NORMAL_SPEED;
        if (speedBoostTime > 0) {
            speed *= SPEED_BOOST_MULTIPLIER;
        }
        movementProgress += deltaSeconds * speed;
    }

    /**
     * Checks if enough movement time built up to step one cell.
     *
     * @return true if a direction is held and movementProgress is above 1.0
     */
    public boolean canMoveOneCell() {
        return direction != null && movementProgress > 1.0f;
    }

    /**
     * Moves the player to the next cell and uses up 1 unit of movement progress.
     *
     * @param position next grid cell
     */
    public void stepTo(GridPosition position) {
        setPosition(position.x(), position.y());
        movementProgress -= 1;
    }

    /**
     * Caps movement progress at 1.0 when blocked by a wall so the player can
     * immediately turn and move in another direction without delay.
     */
    public void clearMovementTime() {
        movementProgress = 1.0f;
    }

    /**
     * Removes lives from the player without going below 0.
     *
     * @param amount lives to subtract
     * @return how many lives were actually lost
     */
    public int loseLives(int amount) {
        int removed = Math.min(amount, lives);
        lives -= removed;
        return removed;
    }

    /**
     * Adds 1 life if the player is below MAX_LIVES.
     *
     * @return true if a life was added, false if already full
     */
    public boolean addLife() {
        if (lives >= MAX_LIVES) {
            return false;
        }
        lives++;
        return true;
    }

    /**
     * Adds 1 key to the player.
     */
    public void addKey() {
        keyCount++;
    }

    /**
     * Turns on speed boost for the given number of seconds.
     *
     * @param seconds boost duration in seconds
     */
    public void activateSpeedBoost(float seconds) {
        speedBoostTime = Math.max(speedBoostTime, seconds);
    }

    /**
     * Turns on shield for the given number of seconds.
     *
     * @param seconds shield duration in seconds
     */
    public void activateShield(float seconds) {
        shieldTime = Math.max(shieldTime, seconds);
    }

    /**
     * Counts down active power-up timers each frame.
     *
     * @param deltaSeconds frame time in seconds
     */
    public void updateEffects(float deltaSeconds) {
        speedBoostTime = Math.max(0, speedBoostTime - deltaSeconds);
        shieldTime = Math.max(0, shieldTime - deltaSeconds);
    }

    /**
     * Resets player position, lives, keys, movement, and power-ups for a new run.
     *
     * @param startX entry x coordinate
     * @param startY entry y coordinate
     * @param startingLives lives to start with
     */
    public void resetForNewGame(int startX, int startY, int startingLives) {
        setPosition(startX, startY);
        lives = startingLives;
        keyCount = 0;
        setMovement(null, false);
        speedBoostTime = 0;
        shieldTime = 0;
    }
}
