package com.mazerunner.graphics;

/**
 * Holds one drawable object type and its tile coordinates for rendering.
 *
 * @author Asmar Yariyeva
 */
public class RenderItem {

    /**
     * Sprite categories drawn on top of the floor grid.
     */
    public enum Type {
        /** Wall tile. */
        WALL,
        /** Player entry tile. */
        ENTRY,
        /** Locked exit tile. */
        LOCKED_EXIT,
        /** Unlocked exit tile. */
        OPEN_EXIT,
        /** Static spike trap tile. */
        TRAP,
        /** Moving enemy entity. */
        ENEMY,
        /** Invented special obstacle tile. */
        SPECIAL_OBSTACLE,
        /** Key pickup item. */
        KEY,
        /** Extra life pickup item. */
        EXTRA_LIFE,
        /** Power-up pickup item. */
        SPEED_POWER_UP
    }

    private final Type type;
    private final float x;
    private final float y;

    /**
     * Creates a drawable item at the given tile position.
     *
     * @param type sprite category to draw
     * @param x horizontal world coordinate
     * @param y vertical world coordinate
     */
    public RenderItem(Type type, float x, float y) {
        if (type == null) {
            throw new IllegalArgumentException("Type cannot be null.");
        }
        this.type = type;
        this.x = x;
        this.y = y;
    }

    /**
     * Returns the sprite category of this item.
     *
     * @return render item type
     */
    public Type getType() {
        return type;
    }

    /**
     * Returns the x coordinate in tile units.
     *
     * @return x coordinate
     */
    public float getX() {
        return x;
    }

    /**
     * Returns the y coordinate in tile units.
     *
     * @return y coordinate
     */
    public float getY() {
        return y;
    }
}
