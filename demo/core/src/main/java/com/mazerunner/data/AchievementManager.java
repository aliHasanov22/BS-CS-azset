package com.mazerunner.data;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

import com.mazerunner.events.EventBus;
import com.mazerunner.events.GameEvent;

/**
 * Loads achievements from achievements.properties and unlocks them via EventBus.
 *
 * @author Maryamkhanim Babayeva
 */
public class AchievementManager {

    private final List<Achievement> achievements;
    private String recentUnlockTitle;

    /**
     * Creates an achievement manager with a list of achievements.
     *
     * @param achievements list of achievement items
     */
    public AchievementManager(List<Achievement> achievements) {
        this.achievements = new ArrayList<>(achievements);
    }

    /**
     * Loads achievements from achievements.properties on disk or bundled JAR resources.
     *
     * @return loaded AchievementManager
     * @throws BadFormatException if achievements.properties cannot be read or is invalid
     */
    public static AchievementManager loadFromAssets() {
        File file = new File("achievements.properties");
        if (!file.exists()) {
            file = new File("assets/achievements.properties");
        }
        if (!file.exists()) {
            file = new File("../assets/achievements.properties");
        }
        if (file.isFile()) {
            try (InputStream in = new FileInputStream(file)) {
                return read(in);
            } catch (IOException e) {
                throw new BadFormatException("Could not load achievements.properties", e);
            }
        }
        try (InputStream jarIn = AchievementManager.class.getResourceAsStream("/achievements.properties")) {
            if (jarIn != null) {
                return read(jarIn);
            }
        } catch (IOException e) {
            throw new BadFormatException("Could not load bundled achievements.properties", e);
        }
        throw new BadFormatException("Could not find achievements.properties");
    }

    /**
     * Reads achievements from a .properties stream.
     *
     * @param in input stream
     * @return loaded AchievementManager
     */
    public static AchievementManager read(InputStream in) {
        Properties props = new Properties();
        try {
            props.load(in);
        } catch (IOException e) {
            throw new BadFormatException("Could not read achievements.", e);
        }

        List<Achievement> list = new ArrayList<>();
        for (String key : props.stringPropertyNames()) {
            if (key.endsWith(".title")) {
                String id = key.substring(0, key.length() - 6);
                String title = props.getProperty(id + ".title");
                String event = props.getProperty(id + ".event");
                if (title == null || event == null) {
                    throw new BadFormatException("Missing title or event for " + id);
                }
                list.add(new Achievement(id, title.trim(), event.trim()));
            }
        }
        return new AchievementManager(list);
    }

    /**
     * Subscribes to the game's EventBus to unlock achievements automatically.
     *
     * @param eventBus game world event bus
     */
    public void attachTo(EventBus eventBus) {
        eventBus.subscribe(GameEvent.KEY_COLLECTED, e -> unlockByEvent("KEY_COLLECTED"));
        eventBus.subscribe(GameEvent.EXTRA_LIFE_COLLECTED, e -> unlockByEvent("EXTRA_LIFE_COLLECTED"));
        eventBus.subscribe(GameEvent.POWER_UP_COLLECTED, e -> unlockByEvent("POWER_UP_COLLECTED"));
        eventBus.subscribe(GameEvent.VICTORY, e -> unlockByEvent("VICTORY"));
        eventBus.subscribe(GameEvent.SCORE_CHANGED, e -> {
            if (e.getScore() >= 500) {
                unlockByEvent("SCORE_500");
            }
        });
    }

    private void unlockByEvent(String eventName) {
        for (Achievement item : achievements) {
            if (item.getUnlockEvent().equals(eventName) && !item.isUnlocked()) {
                item.unlock();
                recentUnlockTitle = item.getTitle();
            }
        }
    }

    /**
     * Returns and clears the latest newly unlocked achievement title, or null if none.
     *
     * @return newly unlocked achievement title, or null
     */
    public String pollRecentUnlock() {
        String title = recentUnlockTitle;
        recentUnlockTitle = null;
        return title;
    }

    /**
     * Returns all loaded achievements.
     *
     * @return list of achievements
     */
    public List<Achievement> getAchievements() {
        return Collections.unmodifiableList(achievements);
    }

    /**
     * Saves unlocked achievement IDs to an output stream.
     *
     * @param out output stream
     * @throws IOException if writing fails
     */
    public void saveProgress(OutputStream out) throws IOException {
        Properties props = new Properties();
        for (Achievement item : achievements) {
            props.setProperty(item.getId(), String.valueOf(item.isUnlocked()));
        }
        props.store(out, "Achievements");
    }

    /**
     * Restores unlocked flags from an input stream.
     *
     * @param in input stream
     */
    public void loadProgress(InputStream in) {
        Properties props = new Properties();
        try {
            props.load(in);
        } catch (IOException e) {
            return;
        }
        for (Achievement item : achievements) {
            if ("true".equals(props.getProperty(item.getId()))) {
                item.unlock();
            }
        }
    }
}
