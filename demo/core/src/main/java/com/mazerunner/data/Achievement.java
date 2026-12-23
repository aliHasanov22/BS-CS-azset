package com.mazerunner.data;

/**
 * Represents a single gameplay achievement loaded from achievements.properties.
 *
 * @author Maryamkhanim Babayeva
 */
public final class Achievement {

    private final String id;
    private final String title;
    private final String unlockEvent;
    private boolean unlocked;

    /**
     * Creates an achievement definition.
     *
     * @param id          unique identifier (for example "first_key")
     * @param title       display title shown when unlocked
     * @param unlockEvent event code that triggers this achievement
     */
    public Achievement(String id, String title, String unlockEvent) {
        this.id = id;
        this.title = title;
        this.unlockEvent = unlockEvent;
    }

    /**
     * Returns the short achievement ID.
     *
     * @return achievement identifier
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the human-readable achievement title.
     *
     * @return achievement title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns the event name that unlocks this achievement.
     *
     * @return event name such as "KEY_COLLECTED"
     */
    public String getUnlockEvent() {
        return unlockEvent;
    }

    /**
     * Checks whether the player has unlocked this achievement.
     *
     * @return true if unlocked
     */
    public boolean isUnlocked() {
        return unlocked;
    }

    /**
     * Marks this achievement as unlocked.
     */
    public void unlock() {
        this.unlocked = true;
    }
}
