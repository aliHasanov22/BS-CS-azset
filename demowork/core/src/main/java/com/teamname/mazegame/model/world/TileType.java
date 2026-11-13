package com.teamname.mazegame.model.world;

/**
 * Standard assignment tile tokens:
 * 0: Walkable Floor
 * 1: Solid Wall
 * 2: Player Spawn
 * 3: Collectible Sunstone Key
 * 4: Locked Portal of Dawn
 * 5: Hazard (Trap / Enemy)
 */
public enum TileType {
    EMPTY(0, true),
    WALL(1, false),
    SPAWN(2, true),
    KEY(3, true),
    EXIT(4, false), // Solid until unlocked
    HAZARD(5, true);

    private final int id;
    private final boolean walkable;

    TileType(int id, boolean walkable) {
        this.id = id;
        this.walkable = walkable;
    }

    public int getId() {
        return id;
    }

    public boolean isWalkable() {
        return walkable;
    }

    public static TileType fromId(int id) {
        for (TileType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown tile token ID: " + id);
    }
}
