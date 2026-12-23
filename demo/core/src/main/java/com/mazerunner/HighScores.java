package com.mazerunner;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

/**
 * Stores and loads the top 5 high scores in highscores.properties.
 *
 * @author Elmar Memmedzade
 */
public class HighScores {

    private static final int MAX_ENTRIES = 5;
    private final List<Integer> scores = new ArrayList<>();

    /**
     * Creates an empty high score list.
     */
    public HighScores() {
    }

    /**
     * Adds a score if positive, sorts descending, and keeps only the top 5.
     *
     * @param score new score earned by the player
     */
    public void addScore(int score) {
        if (score <= 0) {
            return;
        }
        scores.add(score);
        Collections.sort(scores, Collections.reverseOrder());
        while (scores.size() > MAX_ENTRIES) {
            scores.remove(scores.size() - 1);
        }
    }

    /**
     * Returns the current top scores from highest to lowest.
     *
     * @return list of top scores
     */
    public List<Integer> getScores() {
        return Collections.unmodifiableList(scores);
    }

    /**
     * Loads saved scores from a file if it exists.
     *
     * @param file properties file to read
     */
    public void load(File file) {
        scores.clear();
        if (file == null || !file.isFile()) {
            return;
        }
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(file)) {
            props.load(in);
        } catch (IOException e) {
            return;
        }
        int count = 0;
        try {
            count = Integer.parseInt(props.getProperty("count", "0"));
        } catch (NumberFormatException e) {
            return;
        }
        for (int i = 0; i < count; i++) {
            try {
                addScore(Integer.parseInt(props.getProperty("score." + i, "0")));
            } catch (NumberFormatException e) {
                // skip bad number
            }
        }
    }

    /**
     * Saves the top scores into a properties file.
     *
     * @param file destination file
     */
    public void save(File file) {
        Properties props = new Properties();
        props.setProperty("count", String.valueOf(scores.size()));
        for (int i = 0; i < scores.size(); i++) {
            props.setProperty("score." + i, String.valueOf(scores.get(i)));
        }
        try (OutputStream out = new FileOutputStream(file)) {
            props.store(out, "High Scores");
        } catch (IOException e) {
            // ignore write error
        }
    }
}
