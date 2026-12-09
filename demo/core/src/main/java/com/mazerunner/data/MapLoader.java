package com.mazerunner.data;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mazerunner.core.GameWorld;
import com.mazerunner.entities.ExtraLife;
import com.mazerunner.entities.FreePath;
import com.mazerunner.entities.GameObject;
import com.mazerunner.entities.Key;
import com.mazerunner.entities.PowerUp;
import com.mazerunner.items.PowerUpType;
import com.mazerunner.map.GridMap;
import com.mazerunner.map.GridPosition;
import com.mazerunner.map.ObjectFactory;

/**
 * Reads .properties map files (x,y = type) into a GridMap and GameWorld.
 * <p>
 * Maryamkhanim Babayeva wrote the .properties map parser, line validation, and item
 * loading (IDs 6..9). Ali Hasanov added {@code ObjectFactory.TIMED_TRAP_ID} (10) support
 * to connect Murad's {@code TimedSpikeTrap}.
 *
 * @author Maryamkhanim Babayeva
 * @author Ali Hasanov
 */
public class MapLoader {

    /** Type code for a key item. */
    public static final int KEY_ID = 6;

    /** Type code for an extra life item. */
    public static final int EXTRA_LIFE_ID = 7;

    /** Type code for a speed boost item. */
    public static final int SPEED_BOOST_ID = 8;

    /** Type code for a shield item. */
    public static final int SHIELD_ID = 9;

    private final ObjectFactory factory = new ObjectFactory();

    /**
     * Creates a map loader.
     */
    public MapLoader() {
    }

    /**
     * Loads a map file by name from the maps folder.
     *
     * @param fileName name of the map file
     * @return loaded GameWorld
     */
    public GameWorld loadFromAssets(String fileName) {
        String name = fileName.startsWith("maps/") ? fileName.substring(5) : fileName;
        File file = new File("maps", name);
        if (!file.exists()) {
            file = new File("assets/maps", name);
        }
        if (!file.exists()) {
            file = new File("../assets/maps", name);
        }
        if (!file.isFile()) {
            throw new BadFormatException("Map file not found: " + name);
        }
        try (InputStream in = new FileInputStream(file)) {
            return read(in);
        } catch (IOException e) {
            throw new BadFormatException("Could not read map file: " + name, e);
        }
    }

    /**
     * Reads lines in "x,y = type" format from a stream and builds a GameWorld.
     *
     * @param input map input stream
     * @return built GameWorld
     */
    public GameWorld read(InputStream input) {
        if (input == null) {
            throw new BadFormatException("Input stream is null.");
        }
        Map<GridPosition, Integer> cells = new HashMap<>();
        int entryCount = 0;
        int exitCount = 0;
        int maxX = -1;
        int maxY = -1;

        BufferedReader reader = new BufferedReader(new InputStreamReader(input));
        int lineNo = 0;
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                // ignore comments after #
                int hash = line.indexOf('#');
                if (hash >= 0) {
                    line = line.substring(0, hash);
                }
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                int eq = line.indexOf('=');
                int comma = line.indexOf(',');
                if (eq < 0 || comma < 0 || comma > eq) {
                    throw new BadFormatException("Line " + lineNo + ": bad format.");
                }

                int x;
                int y;
                int type;
                try {
                    x = Integer.parseInt(line.substring(0, comma).trim());
                    y = Integer.parseInt(line.substring(comma + 1, eq).trim());
                    type = Integer.parseInt(line.substring(eq + 1).trim());
                } catch (NumberFormatException e) {
                    throw new BadFormatException("Line " + lineNo + ": invalid number.", e);
                }

                // TIMED_TRAP_ID (10) check added by Ali Hasanov for TimedSpikeTrap integration
                if (x < 0 || y < 0 || type < 0 || type > ObjectFactory.TIMED_TRAP_ID) {
                    throw new BadFormatException("Line " + lineNo + ": value out of range.");
                }

                GridPosition pos = new GridPosition(x, y);
                if (cells.containsKey(pos)) {
                    throw new BadFormatException("Line " + lineNo + ": duplicate cell.");
                }
                cells.put(pos, type);

                if (type == ObjectFactory.ENTRY_ID) {
                    entryCount++;
                    if (entryCount > 1) {
                        throw new BadFormatException("Map can only have one entry.");
                    }
                } else if (type == ObjectFactory.EXIT_ID) {
                    exitCount++;
                }

                if (x > maxX) maxX = x;
                if (y > maxY) maxY = y;
            }
        } catch (IOException e) {
            throw new BadFormatException("Error reading map.", e);
        }

        if (cells.isEmpty() || entryCount == 0 || exitCount == 0) {
            throw new BadFormatException("Map must have cells, one entry, and at least one exit.");
        }

        int width = maxX + 1;
        int height = maxY + 1;
        GridMap map = new GridMap(width, height);
        List<GameObject> items = new ArrayList<>();

        // fill the grid and collect pickup items
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Integer type = cells.get(new GridPosition(x, y));
                if (type == null) {
                    throw new BadFormatException("Missing cell at " + x + "," + y);
                }
                if (type <= ObjectFactory.ENEMY_ID || type == ObjectFactory.TIMED_TRAP_ID) {
                    map.setTile(factory.create(type, x, y));
                } else {
                    map.setTile(new FreePath(x, y));
                    items.add(makeItem(type, x, y));
                }
            }
        }

        GameWorld world = new GameWorld(map);
        for (GameObject item : items) {
            world.addCollectable(item);
        }
        return world;
    }

    private GameObject makeItem(int type, int x, int y) {
        if (type == KEY_ID) return new Key(x, y);
        if (type == EXTRA_LIFE_ID) return new ExtraLife(x, y);
        if (type == SPEED_BOOST_ID) return new PowerUp(x, y, PowerUpType.SPEED_BOOST, 5.0f);
        return new PowerUp(x, y, PowerUpType.SHIELD, 5.0f);
    }
}
