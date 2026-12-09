package com.mazerunner.hud;

import com.mazerunner.map.GridPosition;

/**
 * Helper methods for HUD formatting and exit arrow angle math.
 *
 * @author Elmar Memmedzade
 */
public final class HudMath {

    private HudMath() {
    }

    /**
     * Formats elapsed seconds into mm:ss text.
     *
     * @param seconds elapsed time in seconds
     * @return formatted time string
     */
    public static String formatTime(float seconds) {
        int total = seconds < 0 ? 0 : (int) seconds;
        int minutes = total / 60;
        int secs = total % 60;
        String minText = minutes < 10 ? "0" + minutes : String.valueOf(minutes);
        String secText = secs < 10 ? "0" + secs : String.valueOf(secs);
        return minText + ":" + secText;
    }

    /**
     * Calculates the angle in degrees pointing from one cell to another.
     *
     * @param from starting cell (player position)
     * @param to target cell (exit position)
     * @return angle in degrees
     */
    public static float angleBetween(GridPosition from, GridPosition to) {
        double rad = Math.atan2(to.y() - from.y(), to.x() - from.x());
        return (float) Math.toDegrees(rad);
    }

    /**
     * Turns a map file name like "level-1.properties" into "Level 1".
     *
     * @param fileName map file name
     * @return readable map title
     */
    public static String formatMapName(String fileName) {
        String name = fileName;
        if (name.endsWith(".properties")) {
            name = name.substring(0, name.length() - 11);
        }
        String[] parts = name.replace('_', '-').split("-");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(part.charAt(0)));
            sb.append(part.substring(1));
        }
        return sb.toString();
    }
}
