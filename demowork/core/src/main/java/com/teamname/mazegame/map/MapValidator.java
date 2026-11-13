package com.teamname.mazegame.map;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Validates map topology, token counts, and verifies that the map is winnable using BFS.
 */
public class MapValidator {

    public ValidationReport validate(MapData mapData) {
        ValidationReport report = new ValidationReport();

        if (mapData == null) {
            report.addError("MapData is null.");
            report.setPathSolvable(false);
            return report;
        }

        int width = mapData.getWidth();
        int height = mapData.getHeight();

        if (width < 5 || height < 5) {
            report.addError("Map dimensions must be at least 5x5. Current: " + width + "x" + height);
        }

        int spawnCount = 0;
        int exitCount = 0;
        int keyCount = 0;
        int spawnCol = -1, spawnRow = -1;
        int exitCol = -1, exitRow = -1;
        int keyCol = -1, keyRow = -1;

        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                int token = mapData.getTile(c, r);
                if (token == 2) {
                    spawnCount++;
                    spawnCol = c;
                    spawnRow = r;
                } else if (token == 4) {
                    exitCount++;
                    exitCol = c;
                    exitRow = r;
                } else if (token == 3) {
                    keyCount++;
                    keyCol = c;
                    keyRow = r;
                }
            }
        }

        // Spawn checks
        if (spawnCount == 0) {
            report.addError("Missing player spawn point (Token 2). Exactly one required.");
        } else if (spawnCount > 1) {
            report.addError("Multiple player spawn points detected (" + spawnCount + "). Exactly one allowed.");
        }

        // Exit checks
        if (exitCount == 0) {
            report.addError("Missing locked exit portal (Token 4). Exactly one required.");
        } else if (exitCount > 1) {
            report.addError("Multiple exit portals detected (" + exitCount + "). Exactly one allowed.");
        }

        // Key checks
        if (keyCount == 0) {
            report.addError("Missing collectible Sunstone Key (Token 3). At least one required.");
        }

        // Boundary enclosure check
        for (int c = 0; c < width; c++) {
            if (mapData.getTile(c, 0) != 1 || mapData.getTile(c, height - 1) != 1) {
                report.addWarning("Perimeter boundary tile at column " + c + " is not a solid wall.");
            }
        }
        for (int r = 0; r < height; r++) {
            if (mapData.getTile(0, r) != 1 || mapData.getTile(width - 1, r) != 1) {
                report.addWarning("Perimeter boundary tile at row " + r + " is not a solid wall.");
            }
        }

        // If basic counts failed, we cannot run BFS
        if (spawnCount != 1 || exitCount != 1 || keyCount < 1) {
            report.setPathSolvable(false);
            return report;
        }

        // BFS 1: Verify path from Player Spawn to Key (Exit is locked, so it cannot be traversed)
        boolean canReachKey = isReachable(mapData, spawnCol, spawnRow, keyCol, keyRow, exitCol, exitRow);
        if (!canReachKey) {
            report.addError("Topological Solvability Failure: Key at (" + keyCol + ", " + keyRow + 
                            ") is sealed and unreachable from Player Spawn at (" + spawnCol + ", " + spawnRow + ").");
        }

        // BFS 2: Verify path from Key to Exit (Exit can now be entered)
        boolean canReachExit = isReachable(mapData, keyCol, keyRow, exitCol, exitRow, -1, -1);
        if (!canReachExit) {
            report.addError("Topological Solvability Failure: Exit at (" + exitCol + ", " + exitRow + 
                            ") is sealed and unreachable from Key position at (" + keyCol + ", " + keyRow + ").");
        }

        report.setPathSolvable(canReachKey && canReachExit);
        return report;
    }

    private boolean isReachable(MapData map, int startX, int startY, int targetX, int targetY, int blockedX, int blockedY) {
        int width = map.getWidth();
        int height = map.getHeight();
        boolean[][] visited = new boolean[height][width];

        Queue<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{startX, startY});
        visited[startY][startX] = true;

        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

        while (!queue.isEmpty()) {
            int[] curr = queue.poll();
            int cx = curr[0];
            int cy = curr[1];

            if (cx == targetX && cy == targetY) {
                return true;
            }

            for (int[] d : dirs) {
                int nx = cx + d[0];
                int ny = cy + d[1];

                if (nx >= 0 && nx < width && ny >= 0 && ny < height && !visited[ny][nx]) {
                    int token = map.getTile(nx, ny);
                    // Cannot walk through walls (1) or an impassable blocked tile (e.g. locked exit in BFS 1)
                    if (token != 1 && !(nx == blockedX && ny == blockedY)) {
                        visited[ny][nx] = true;
                        queue.add(new int[]{nx, ny});
                    }
                }
            }
        }
        return false;
    }
}
