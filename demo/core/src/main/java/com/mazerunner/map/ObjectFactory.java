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
 * Factory that creates maze objects from the integer type IDs
 * used in .properties map files.
 * <p>
 * Ali Hasanov wrote the factory and core object IDs 0..5. Murad Macidzade and
 * Ali Hasanov added {@link #TIMED_TRAP_ID} (10) for {@link TimedSpikeTrap}.
 *
 * @author Ali Hasanov
 * @author Murad Macidzade
 */
public final class ObjectFactory {

    /** Map type ID ({@code 0}) for a walkable {@link FreePath} cell. */
    public static final int FREE_PATH_ID = 0;

    /** Map type ID ({@code 1}) for a solid {@link Wall} cell. */
    public static final int WALL_ID = 1;

    /** Map type ID ({@code 2}) for the player {@link Entry} cell. */
    public static final int ENTRY_ID = 2;

    /** Map type ID ({@code 3}) for a border {@link Exit} cell. */
    public static final int EXIT_ID = 3;

    /** Map type ID ({@code 4}) for a static {@link Trap} cell. */
    public static final int TRAP_ID = 4;

    /** Map type ID ({@code 5}) for a moving {@link Enemy} entity. */
    public static final int ENEMY_ID = 5;

    /** Map type ID ({@code 10}) for a toggling {@link TimedSpikeTrap} cell. */
    public static final int TIMED_TRAP_ID = 10;

    /**
     * Instantiates the {@link GameObject} corresponding to {@code typeId} at {@code (x, y)}.
     *
     * @param typeId numeric map object ID ({@code 0..5} or {@code 10})
     * @param x      horizontal grid coordinate
     * @param y      vertical grid coordinate
     * @return newly created {@link GameObject} for the given ID
     * @throws IllegalArgumentException if {@code typeId} is not a supported map tile/entity ID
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
            // Added by Murad Macidzade & Ali Hasanov for 3rd obstacle integration
            case TIMED_TRAP_ID:
                return new TimedSpikeTrap(x, y);
            default:
                throw new IllegalArgumentException("Unknown map object type ID: " + typeId);
        }
    }
}
