package com.mazerunner.map;

import com.mazerunner.entities.Enemy;
import com.mazerunner.entities.Entry;
import com.mazerunner.entities.Exit;
import com.mazerunner.entities.FreePath;
import com.mazerunner.entities.GameObject;
import com.mazerunner.entities.TimedSpikeTrap;
import com.mazerunner.entities.Trap;
import com.mazerunner.entities.Wall;

/**
 * Creates maze tiles and enemies from the integer IDs used in .properties map files.
 * Ali Hasanov wrote the factory for IDs 0 to 5; Murad Macidzade added ID 10 for TimedSpikeTrap.
 *
 * @author Ali Hasanov
 * @author Murad Macidzade
 */
public final class ObjectFactory {

    /** Free floor tile ID (0). */
    public static final int FREE_PATH_ID = 0;

    /** Solid wall tile ID (1). */
    public static final int WALL_ID = 1;

    /** Player start tile ID (2). */
    public static final int ENTRY_ID = 2;

    /** Border exit tile ID (3). */
    public static final int EXIT_ID = 3;

    /** Static spike trap ID (4). */
    public static final int TRAP_ID = 4;

    /** Moving enemy ID (5). */
    public static final int ENEMY_ID = 5;

    /** Toggling timed spike trap ID (10). */
    public static final int TIMED_TRAP_ID = 10;

    /**
     * Creates an object factory.
     */
    public ObjectFactory() {
    }

    /**
     * Creates the maze object for the given map ID at (x, y).
     *
     * @param typeId map object ID (0 to 5, or 10)
     * @param x grid x coordinate
     * @param y grid y coordinate
     * @return new GameObject for that ID
     * @throws IllegalArgumentException if typeId is unknown
     */
    public GameObject create(int typeId, int x, int y) {
        switch (typeId) {
            case FREE_PATH_ID:
                return new FreePath(x, y);
            case WALL_ID:
                return new Wall(x, y);
            case ENTRY_ID:
                return new Entry(x, y);
            case EXIT_ID:
                return new Exit(x, y);
            case TRAP_ID:
                return new Trap(x, y);
            case ENEMY_ID:
                return new Enemy(x, y);
            // Integrated by Murad Macidzade for 3rd obstacle (TimedSpikeTrap)
            case TIMED_TRAP_ID:
                return new TimedSpikeTrap(x, y);
            default:
                throw new IllegalArgumentException("Unknown map object type ID: " + typeId);
        }
    }
}
