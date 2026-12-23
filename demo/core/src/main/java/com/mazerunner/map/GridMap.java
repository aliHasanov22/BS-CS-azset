package com.mazerunner.map;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.mazerunner.entities.Enemy;
import com.mazerunner.entities.Entry;
import com.mazerunner.entities.Exit;
import com.mazerunner.entities.FreePath;
import com.mazerunner.entities.GameObject;

/**
 * Holds the 2D array of maze tiles and the list of moving enemies.
 *
 * @author Ali Hasanov
 */
public final class GridMap {

    private final int width;
    private final int height;
    private final GameObject[][] cells;
    private final List<Enemy> enemies = new ArrayList<>();

    /**
     * Creates a width by height map initially filled with FreePath tiles.
     *
     * @param width map width in cells
     * @param height map height in cells
     * @throws IllegalArgumentException if width or height is less than 1
     */
    public GridMap(int width, int height) {
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("Map width and height must be positive");
        }
        this.width = width;
        this.height = height;
        this.cells = new GameObject[width][height];
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                cells[x][y] = new FreePath(x, y);
            }
        }
    }

    /**
     * Gets the map width in cells.
     *
     * @return number of columns
     */
    public int getWidth() {
        return width;
    }

    /**
     * Gets the map height in cells.
     *
     * @return number of rows
     */
    public int getHeight() {
        return height;
    }

    /**
     * Checks if (x, y) is inside the map bounds.
     *
     * @param x grid x coordinate
     * @param y grid y coordinate
     * @return true if inside the grid
     */
    public boolean isInside(int x, int y) {
        return x >= 0 && y >= 0 && x < width && y < height;
    }

    /**
     * Gets the tile at (x, y), or null if outside the map.
     *
     * @param x grid x coordinate
     * @param y grid y coordinate
     * @return tile at (x, y), or null
     */
    public GameObject getTileAt(int x, int y) {
        if (!isInside(x, y)) {
            return null;
        }
        return cells[x][y];
    }

    /**
     * Puts a tile or enemy on the map at its (x, y) position.
     * Enemies go into the enemy list with a FreePath tile underneath them.
     *
     * @param object tile or enemy to place
     * @throws IllegalArgumentException if the object is outside the map
     */
    public void setTile(GameObject object) {
        int x = object.getX();
        int y = object.getY();
        if (!isInside(x, y)) {
            throw new IllegalArgumentException("Object is outside the map: " + object.getPosition());
        }
        if (object instanceof Enemy) {
            enemies.add((Enemy) object);
            cells[x][y] = new FreePath(x, y);
        } else {
            cells[x][y] = object;
        }
    }

    /**
     * Gets the list of enemies on this map.
     *
     * @return list of enemies
     */
    public List<Enemy> getEnemies() {
        return Collections.unmodifiableList(enemies);
    }

    /**
     * Finds the Entry tile where the player starts.
     *
     * @return entry tile on the map
     * @throws IllegalStateException if no entry tile is on the map
     */
    public Entry findEntry() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (cells[x][y] instanceof Entry) {
                    return (Entry) cells[x][y];
                }
            }
        }
        throw new IllegalStateException("Map does not contain an entry");
    }

    /**
     * Finds the closest Exit tile using Manhattan distance from the given position.
     *
     * @param from cell to measure distance from
     * @return closest Exit tile, or null if none exists
     */
    public Exit findNearestExit(GridPosition from) {
        Exit nearest = null;
        int bestDistance = Integer.MAX_VALUE;
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (cells[x][y] instanceof Exit) {
                    int distance = Math.abs(x - from.x()) + Math.abs(y - from.y());
                    if (distance < bestDistance) {
                        bestDistance = distance;
                        nearest = (Exit) cells[x][y];
                    }
                }
            }
        }
        return nearest;
    }

    /**
     * Moves every enemy back to its starting cell.
     */
    public void resetEnemies() {
        for (Enemy enemy : enemies) {
            enemy.resetForNewGame();
        }
    }
}
