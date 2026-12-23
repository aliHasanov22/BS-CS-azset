package com.mazerunner.graphics;

import java.util.ArrayList;
import java.util.List;

/**
 * Snapshot of map dimensions, player coordinates, and visible items for one frame.
 *
 * @author Asmar Yariyeva
 */
public class RenderFrame {

    private final int mapWidth;
    private final int mapHeight;
    private final float playerX;
    private final float playerY;
    private final List<RenderItem> objects = new ArrayList<>();

    /**
     * Creates a render frame for the given map size and player coordinates.
     *
     * @param mapWidth map width in tiles
     * @param mapHeight map height in tiles
     * @param playerX player x coordinate
     * @param playerY player y coordinate
     */
    public RenderFrame(int mapWidth, int mapHeight, float playerX, float playerY) {
        if (mapWidth <= 0 || mapHeight <= 0) {
            throw new IllegalArgumentException("Map size must be positive.");
        }
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
        this.playerX = playerX;
        this.playerY = playerY;
    }

    /**
     * Adds one visible object to be drawn in this frame.
     *
     * @param item drawable item to add
     */
    public void addObject(RenderItem item) {
        if (item != null) {
            objects.add(item);
        }
    }

    /**
     * Returns the map width in tiles.
     *
     * @return map width
     */
    public int getMapWidth() {
        return mapWidth;
    }

    /**
     * Returns the map height in tiles.
     *
     * @return map height
     */
    public int getMapHeight() {
        return mapHeight;
    }

    /**
     * Returns the player's x position in tile units.
     *
     * @return player x coordinate
     */
    public float getPlayerX() {
        return playerX;
    }

    /**
     * Returns the player's y position in tile units.
     *
     * @return player y coordinate
     */
    public float getPlayerY() {
        return playerY;
    }

    /**
     * Returns the list of visible objects added to this frame.
     *
     * @return list of render items
     */
    public List<RenderItem> getObjects() {
        return objects;
    }
}
