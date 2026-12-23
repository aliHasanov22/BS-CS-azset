package com.mazerunner.map;

import com.mazerunner.input.Direction;

/**
 * Stores one (x, y) grid cell coordinate on the map.
 *
 * @param x grid column
 * @param y grid row
 * @author Ali Hasanov
 */
public record GridPosition(int x, int y) {

    /**
     * Gets the neighbor cell one step in the given direction.
     *
     * @param direction step direction
     * @return next grid position
     */
    public GridPosition move(Direction direction) {
        return new GridPosition(x + direction.getDx(), y + direction.getDy());
    }
}
