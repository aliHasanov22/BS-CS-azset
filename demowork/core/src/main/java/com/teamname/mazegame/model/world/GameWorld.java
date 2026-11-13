package com.teamname.mazegame.model.world;

import com.teamname.mazegame.model.entity.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Top-level container for all active entities and the maze grid.
 */
public class GameWorld {
    private final MazeGrid grid;
    private final GameState state;
    private Player player;
    private KeyItem keyItem;
    private ExitPortal exitPortal;

    private final List<GargoyleEnemy> enemies = new ArrayList<>();
    private final List<SpikeTrap> traps = new ArrayList<>();
    private final List<ChronoBarrier> barriers = new ArrayList<>();

    public GameWorld(MazeGrid grid, GameState state) {
        this.grid = grid;
        this.state = state;
    }

    public void update(float delta) {
        if (state.isPaused() || state.isGameOver() || state.isVictory()) {
            return;
        }

        state.update(delta);

        if (player != null && player.isActive()) {
            player.update(delta);
        }

        if (keyItem != null && keyItem.isActive()) {
            keyItem.update(delta);
        }

        if (exitPortal != null && exitPortal.isActive()) {
            exitPortal.update(delta);
            if (state.hasKey() && !exitPortal.isUnlocked()) {
                exitPortal.unlock();
            }
        }

        for (SpikeTrap trap : traps) {
            if (trap.isActive()) {
                trap.update(delta);
            }
        }

        for (ChronoBarrier barrier : barriers) {
            if (barrier.isActive()) {
                barrier.update(delta);
            }
        }

        for (GargoyleEnemy enemy : enemies) {
            if (enemy.isActive()) {
                enemy.update(delta);
            }
        }
    }

    public MazeGrid getGrid() { return grid; }
    public GameState getState() { return state; }
    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }
    public KeyItem getKeyItem() { return keyItem; }
    public void setKeyItem(KeyItem keyItem) { this.keyItem = keyItem; }
    public ExitPortal getExitPortal() { return exitPortal; }
    public void setExitPortal(ExitPortal exitPortal) { this.exitPortal = exitPortal; }

    public void addEnemy(GargoyleEnemy enemy) { enemies.add(enemy); }
    public List<GargoyleEnemy> getEnemies() { return Collections.unmodifiableList(enemies); }

    public void addTrap(SpikeTrap trap) { traps.add(trap); }
    public List<SpikeTrap> getTraps() { return Collections.unmodifiableList(traps); }

    public void addBarrier(ChronoBarrier barrier) { barriers.add(barrier); }
    public List<ChronoBarrier> getBarriers() { return Collections.unmodifiableList(barriers); }
}
