package com.mazerunner.data;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import com.mazerunner.core.GameWorld;
import com.mazerunner.entities.Entry;
import com.mazerunner.entities.Exit;
import com.mazerunner.entities.GameObject;
import com.mazerunner.entities.Key;
import com.mazerunner.input.Direction;
import com.mazerunner.map.GridMap;
import com.mazerunner.map.GridPosition;

/**
 * Checks that a loaded GameWorld has one entry, at least one outer-border exit,
 * at least one key reachable from the entry, and a reachable exit using BFS.
 *
 * @author Maryamkhanim Babayeva
 */
public final class MapValidator {

    private MapValidator() {
    }

    /**
     * Validates map rules (entry, border exits, at least one key) and BFS reachability.
     *
     * @param world game world containing the map and collectables to validate
     * @throws BadFormatException if an entry, key, border exit, or reachable path is missing
     */
    public static void validate(GameWorld world) {
        if (world == null) {
            throw new BadFormatException("GameWorld cannot be null.");
        }
        GridMap map = world.getMap();
        Entry entry;
        try {
            entry = map.findEntry();
        } catch (IllegalStateException e) {
            throw new BadFormatException("Map is missing an entry tile.", e);
        }

        List<Exit> exits = findExits(map);
        if (exits.isEmpty()) {
            throw new BadFormatException("Map must have at least one exit tile.");
        }
        for (Exit exit : exits) {
            if (!isOnOuterBorder(map, exit.getX(), exit.getY())) {
                throw new BadFormatException(
                        "Exit at (" + exit.getX() + "," + exit.getY() + ") must be on the outer border.");
            }
        }

        // First BFS without a key: walls and locked exits block movement.
        boolean[][] reachableBeforeKey = runBfs(map, entry.getPosition(), false);
        int keyCount = 0;
        boolean anyKeyReachable = false;
        for (GameObject item : world.getCollectables()) {
            if (item instanceof Key) {
                keyCount++;
                if (reachableBeforeKey[item.getX()][item.getY()]) {
                    anyKeyReachable = true;
                }
            }
        }
        if (keyCount == 0) {
            throw new BadFormatException("Map must have at least one key.");
        }
        if (!anyKeyReachable) {
            throw new BadFormatException("At least one key must be reachable from the entry.");
        }

        // Second BFS with a key: exits are unlocked so we check if an exit is reachable.
        boolean[][] reachableWithKey = runBfs(map, entry.getPosition(), true);
        boolean anyExitReachable = false;
        for (Exit exit : exits) {
            if (reachableWithKey[exit.getX()][exit.getY()]) {
                anyExitReachable = true;
                break;
            }
        }
        if (!anyExitReachable) {
            throw new BadFormatException("No exit can be reached from the entry.");
        }
    }

    private static List<Exit> findExits(GridMap map) {
        List<Exit> exits = new ArrayList<>();
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                GameObject tile = map.getTileAt(x, y);
                if (tile instanceof Exit) {
                    exits.add((Exit) tile);
                }
            }
        }
        return exits;
    }

    private static boolean isOnOuterBorder(GridMap map, int x, int y) {
        return x == 0 || y == 0 || x == map.getWidth() - 1 || y == map.getHeight() - 1;
    }

    private static boolean[][] runBfs(GridMap map, GridPosition start, boolean hasKey) {
        boolean[][] visited = new boolean[map.getWidth()][map.getHeight()];
        LinkedList<GridPosition> queue = new LinkedList<>();

        visited[start.x()][start.y()] = true;
        queue.add(start);

        Direction[] directions = Direction.values();
        while (!queue.isEmpty()) {
            GridPosition current = queue.removeFirst();
            for (Direction dir : directions) {
                GridPosition next = current.move(dir);
                if (!map.isInside(next.x(), next.y())) {
                    continue;
                }
                if (visited[next.x()][next.y()]) {
                    continue;
                }
                GameObject tile = map.getTileAt(next.x(), next.y());
                if (tile == null || tile.blocksMovement(hasKey)) {
                    continue;
                }
                visited[next.x()][next.y()] = true;
                queue.add(next);
            }
        }
        return visited;
    }
}
