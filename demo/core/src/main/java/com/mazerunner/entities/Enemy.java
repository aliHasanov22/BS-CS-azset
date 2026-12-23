package com.mazerunner.entities;

import com.mazerunner.core.GameWorld;
import com.mazerunner.input.Direction;
import com.mazerunner.map.GridPosition;

/**
 * Moving enemy that switches between PATROL, ATTACK, EVADE, and RETREAT states.
 *
 * @author Murad Macidzade
 */
public final class Enemy extends GameObject implements Damaging {

    /** Distance (in grid steps) where the enemy notices the player. */
    public static final int DETECTION_RANGE = 5;

    /** Time in seconds between enemy steps. */
    public static final float SECONDS_PER_STEP = 0.8f;

    private static final Direction[] PATROL = {
        Direction.RIGHT, Direction.DOWN, Direction.LEFT, Direction.UP
    };

    private final int startX;
    private final int startY;
    private float timer;
    private int directionIndex;
    private EnemyState state = EnemyState.PATROL;
    private boolean goingHome;
    private GridPosition lastPosition;

    /**
     * Creates an enemy at (x, y) and saves its starting cell.
     *
     * @param x starting x coordinate
     * @param y starting y coordinate
     */
    public Enemy(int x, int y) {
        super(x, y);
        startX = x;
        startY = y;
    }

    /**
     * Returns how many lives are lost when touching the enemy.
     *
     * @return 1 life
     */
    @Override
    public int getDamageAmount() {
        return 1;
    }

    /**
     * Returns the current AI state of this enemy.
     *
     * @return current EnemyState
     */
    public EnemyState getState() {
        return state;
    }

    /**
     * Returns the starting position where the enemy spawned.
     *
     * @return starting grid position
     */
    public GridPosition getHomePosition() {
        return new GridPosition(startX, startY);
    }

    /**
     * Updates the AI state and moves one cell every 0.8 seconds.
     *
     * @param deltaSeconds time since last frame in seconds
     * @param world        current game world
     */
    @Override
    public void update(float deltaSeconds, GameWorld world) {
        if (world == null || deltaSeconds <= 0) {
            return;
        }
        updateState(world.getPlayer());

        timer += deltaSeconds;
        if (timer < SECONDS_PER_STEP) {
            return;
        }
        timer = 0;

        moveOneStep(world);
        updateState(world.getPlayer());
    }

    /**
     * Puts the enemy back at its spawn cell and resets state to PATROL.
     */
    public void resetForNewGame() {
        setPosition(startX, startY);
        timer = 0;
        directionIndex = 0;
        state = EnemyState.PATROL;
        goingHome = false;
        lastPosition = null;
    }

    /**
     * Restores this enemy's position and AI state when loading a saved game.
     *
     * @param x          saved x coordinate
     * @param y          saved y coordinate
     * @param savedState saved AI state
     */
    public void restoreState(int x, int y, EnemyState savedState) {
        setPosition(x, y);
        state = savedState == null ? EnemyState.PATROL : savedState;
        goingHome = (state == EnemyState.RETREAT);
        timer = 0;
    }

    private void updateState(Player player) {
        GridPosition pos = getPosition();
        GridPosition home = getHomePosition();

        // After hitting the player, walk back to spawn
        if (pos.equals(player.getPosition()) && !player.hasShield()) {
            goingHome = true;
            state = EnemyState.RETREAT;
            return;
        }
        if (goingHome) {
            if (pos.equals(home)) {
                goingHome = false;
            } else {
                state = EnemyState.RETREAT;
                return;
            }
        }

        int distance = manhattan(pos, player.getPosition());
        if (distance <= DETECTION_RANGE) {
            if (player.hasShield()) {
                state = EnemyState.EVADE;
            } else {
                state = EnemyState.ATTACK;
            }
        } else if (state != EnemyState.PATROL && !pos.equals(home)) {
            state = EnemyState.RETREAT;
        } else {
            state = EnemyState.PATROL;
        }
    }

    private void moveOneStep(GameWorld world) {
        if (state == EnemyState.ATTACK) {
            stepToward(world.getPlayer().getPosition(), world);
        } else if (state == EnemyState.EVADE) {
            stepAway(world.getPlayer().getPosition(), world);
        } else if (state == EnemyState.RETREAT) {
            stepToward(getHomePosition(), world);
        } else {
            stepPatrol(world);
        }
    }

    private void stepPatrol(GameWorld world) {
        for (int i = 0; i < PATROL.length; i++) {
            GridPosition next = getPosition().move(PATROL[directionIndex]);
            if (world.canEnemyEnter(next, this)) {
                lastPosition = getPosition();
                setPosition(next.x(), next.y());
                return;
            }
            directionIndex = (directionIndex + 1) % PATROL.length;
        }
    }

    private void stepToward(GridPosition target, GameWorld world) {
        GridPosition current = getPosition();
        if (current.equals(target)) {
            return;
        }

        GridPosition best = null;
        int bestDist = Integer.MAX_VALUE;
        for (Direction dir : Direction.values()) {
            GridPosition next = current.move(dir);
            if (!world.canEnemyEnter(next, this)) {
                continue;
            }
            int dist = manhattan(next, target);
            // Don't immediately step back to the previous tile when going around a wall
            if (next.equals(lastPosition) && !next.equals(target)) {
                dist = dist + 2;
            }
            if (dist < bestDist) {
                bestDist = dist;
                best = next;
            }
        }

        if (best != null) {
            lastPosition = current;
            setPosition(best.x(), best.y());
        }
    }

    private void stepAway(GridPosition playerPos, GameWorld world) {
        GridPosition current = getPosition();
        GridPosition best = null;
        int bestDist = manhattan(current, playerPos);

        for (Direction dir : Direction.values()) {
            GridPosition next = current.move(dir);
            if (world.canEnemyEnter(next, this)) {
                int dist = manhattan(next, playerPos);
                if (dist > bestDist) {
                    bestDist = dist;
                    best = next;
                }
            }
        }

        if (best != null) {
            lastPosition = current;
            setPosition(best.x(), best.y());
        }
    }

    private int manhattan(GridPosition a, GridPosition b) {
        return Math.abs(a.x() - b.x()) + Math.abs(a.y() - b.y());
    }
}
