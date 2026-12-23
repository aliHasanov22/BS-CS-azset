package com.mazerunner.events;

import com.mazerunner.map.GridPosition;

/**
 * Simple event object sent through EventBus when something happens in the game.
 *
 * @author Ali Hasanov
 */
public class GameEvent {

    /** Sent when the player loses a life. */
    public static final String LIFE_LOST = "LIFE_LOST";

    /** Sent when the player picks up a key. */
    public static final String KEY_COLLECTED = "KEY_COLLECTED";

    /** Sent when the score changes. */
    public static final String SCORE_CHANGED = "SCORE_CHANGED";

    /** Sent when the player picks up an extra life. */
    public static final String EXTRA_LIFE_COLLECTED = "EXTRA_LIFE_COLLECTED";

    /** Sent when the player picks up a power-up. */
    public static final String POWER_UP_COLLECTED = "POWER_UP_COLLECTED";

    /** Sent when the player reaches an open exit and wins. */
    public static final String VICTORY = "VICTORY";

    /** Sent when the player runs out of lives. */
    public static final String GAME_OVER = "GAME_OVER";

    /** Sent when the map is reset for a new game. */
    public static final String NEW_GAME_STARTED = "NEW_GAME_STARTED";

    private final String type;
    private final GridPosition position;
    private final int score;

    /**
     * Creates a basic event with only an event type name.
     *
     * @param type event name constant
     */
    public GameEvent(String type) {
        this(type, null, 0);
    }

    /**
     * Creates an event with a type name and score value.
     *
     * @param type event name constant
     * @param score current or final score
     */
    public GameEvent(String type, int score) {
        this(type, null, score);
    }

    /**
     * Creates an event with a type name, grid cell position, and score value.
     *
     * @param type event name constant
     * @param position grid cell where the event happened
     * @param score current score or value
     */
    public GameEvent(String type, GridPosition position, int score) {
        this.type = type;
        this.position = position;
        this.score = score;
    }

    /**
     * Gets the event type name.
     *
     * @return event type string
     */
    public String getType() {
        return type;
    }

    /**
     * Gets the grid position where the event happened, or null if not needed.
     *
     * @return event grid position or null
     */
    public GridPosition getPosition() {
        return position;
    }

    /**
     * Gets the score stored on this event.
     *
     * @return score value
     */
    public int getScore() {
        return score;
    }
}
