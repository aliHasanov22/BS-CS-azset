package com.teamname.mazegame.model.world;

/**
 * Encapsulates the 2D grid of maze tiles.
 */
public class MazeGrid {
    private final int width;
    private final int height;
    private final TileType[][] tiles;

    public MazeGrid(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Grid dimensions must be positive.");
        }
        this.width = width;
        this.height = height;
        this.tiles = new TileType[height][width];
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                this.tiles[r][c] = TileType.EMPTY;
            }
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isWithinBounds(int col, int row) {
        return col >= 0 && col < width && row >= 0 && row < height;
    }

    public TileType getTile(int col, int row) {
        if (!isWithinBounds(col, row)) {
            return TileType.WALL; // Out of bounds is treated as solid wall
        }
        return tiles[row][col];
    }

    public void setTile(int col, int row, TileType type) {
        if (isWithinBounds(col, row)) {
            tiles[row][col] = type;
        }
    }

    public boolean isSolid(int col, int row) {
        TileType type = getTile(col, row);
        return type == TileType.WALL || type == TileType.EXIT;
    }
}
