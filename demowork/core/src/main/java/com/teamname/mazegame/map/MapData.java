package com.teamname.mazegame.map;

/**
 * Parsed in-memory representation of a maze map specification.
 */
public class MapData {
    private final String name;
    private final String author;
    private final int width;
    private final int height;
    private final int[][] grid; // [row][col]
    private int spawnCol = -1;
    private int spawnRow = -1;
    private int exitCol = -1;
    private int exitRow = -1;

    public MapData(String name, String author, int width, int height, int[][] grid) {
        this.name = name != null ? name : "Unnamed Map";
        this.author = author != null ? author : "Unknown";
        this.width = width;
        this.height = height;
        this.grid = grid;
        locateKeyPoints();
    }

    private void locateKeyPoints() {
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                if (grid[r][c] == 2) {
                    spawnCol = c;
                    spawnRow = r;
                } else if (grid[r][c] == 4) {
                    exitCol = c;
                    exitRow = r;
                }
            }
        }
    }

    public String getName() { return name; }
    public String getAuthor() { return author; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public int[][] getGrid() { return grid; }
    public int getTile(int col, int row) {
        if (col < 0 || col >= width || row < 0 || row >= height) return 1;
        return grid[row][col];
    }
    public int getSpawnCol() { return spawnCol; }
    public int getSpawnRow() { return spawnRow; }
    public int getExitCol() { return exitCol; }
    public int getExitRow() { return exitRow; }
}
