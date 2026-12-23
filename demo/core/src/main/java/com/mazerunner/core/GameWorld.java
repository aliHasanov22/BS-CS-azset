package com.mazerunner.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.mazerunner.collision.CollisionResolver;
import com.mazerunner.entities.Collectable;
import com.mazerunner.entities.Damaging;
import com.mazerunner.entities.Enemy;
import com.mazerunner.entities.Entry;
import com.mazerunner.entities.GameObject;
import com.mazerunner.entities.Player;
import com.mazerunner.entities.TimedSpikeTrap;
import com.mazerunner.events.EventBus;
import com.mazerunner.events.GameEvent;
import com.mazerunner.input.Direction;
import com.mazerunner.map.GridMap;
import com.mazerunner.map.GridPosition;

/**
 * Runs one game session on a maze map.
 * Handles the main tick loop, movement, score, damage, pause, and game reset.
 * Ali Hasanov wrote the core game loop and rules; Murad Macidzade added
 * map tile updates and TimedSpikeTrap reset.
 *
 * @author Ali Hasanov
 * @author Murad Macidzade
 */
public final class GameWorld {

    private static final int VICTORY_SCORE = 500;
    private static final int POINTS_PER_LIFE = 100;
    private static final int MAX_TIME_BONUS = 600;
    private static final int POINTS_PER_SECOND = 5;

    private final GridMap map;
    private final Player player;
    private final EventBus eventBus = new EventBus();
    private final CollisionResolver collisionResolver = new CollisionResolver();
    private final List<GameObject> collectables = new ArrayList<>();
    private final List<GameObject> startingCollectables = new ArrayList<>();

    private GameState state = GameState.RUNNING;
    private int score;
    private float elapsedSeconds;

    /**
     * Starts a new game on the given map and places the player at the entry tile.
     *
     * @param map maze grid to play on
     * @throws IllegalStateException if the map has no entry tile
     */
    public GameWorld(GridMap map) {
        this.map = map;
        Entry entry = map.findEntry();
        this.player = new Player(entry.getX(), entry.getY(), Player.DEFAULT_LIVES);
    }

    /**
     * Gets the current maze map.
     *
     * @return current map
     */
    public GridMap getMap() {
        return map;
    }

    /**
     * Gets the player object.
     *
     * @return current player
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Gets the event bus used to notify HUD, screens, and audio.
     *
     * @return event bus for this world
     */
    public EventBus getEventBus() {
        return eventBus;
    }

    /**
     * Gets the current game state.
     *
     * @return current GameState
     */
    public GameState getState() {
        return state;
    }

    /**
     * Gets the player's current score.
     *
     * @return current score
     */
    public int getScore() {
        return score;
    }

    /**
     * Gets how many seconds the game has been running (not counting pause time).
     *
     * @return elapsed time in seconds
     */
    public float getElapsedSeconds() {
        return elapsedSeconds;
    }

    /**
     * Sets the elapsed play time when loading a saved game.
     *
     * @param seconds saved time in seconds
     */
    public void setElapsedSeconds(float seconds) {
        elapsedSeconds = Math.max(0f, seconds);
    }

    /**
     * Gets the list of items that have not been picked up yet.
     *
     * @return list of active collectables on the map
     */
    public List<GameObject> getCollectables() {
        return Collections.unmodifiableList(collectables);
    }

    /**
     * Adds an item (key, extra life, or power-up) to the map.
     * Also remembers it so it comes back when the map is restarted.
     *
     * @param item item to place on the map
     * @throws IllegalArgumentException if item is not a Collectable
     */
    public void addCollectable(GameObject item) {
        if (!(item instanceof Collectable)) {
            throw new IllegalArgumentException("Item must be Collectable");
        }
        collectables.add(item);
        startingCollectables.add(item);
    }

    /**
     * Removes an item from the map after the player picks it up.
     *
     * @param item collected item to remove
     */
    public void removeCollectable(GameObject item) {
        collectables.remove(item);
    }

    /**
     * Sets the player's movement direction and sprint state while running.
     *
     * @param direction movement direction, or null to stop
     * @param sprint true if Shift is held
     */
    public void setMovement(Direction direction, boolean sprint) {
        if (state == GameState.RUNNING) {
            player.setMovement(direction, sprint);
        }
    }

    /**
     * Pauses the game and stops player movement.
     */
    public void pause() {
        if (state == GameState.RUNNING) {
            state = GameState.PAUSED;
            player.setMovement(null, false);
        }
    }

    /**
     * Unpauses the game back to RUNNING.
     */
    public void resume() {
        if (state == GameState.PAUSED) {
            state = GameState.RUNNING;
        }
    }

    /**
     * Switches state to MENU when leaving from pause, victory, or game over.
     */
    public void returnToMenu() {
        if (state != GameState.RUNNING) {
            state = GameState.MENU;
            player.setMovement(null, false);
        }
    }

    /**
     * Resets the current map back to the start: player, enemies, traps,
     * items, score, and timer.
     */
    public void resetForNewGame() {
        Entry entry = map.findEntry();
        player.resetForNewGame(entry.getX(), entry.getY(), Player.DEFAULT_LIVES);
        map.resetEnemies();
        // TimedSpikeTrap reset integrated by Murad Macidzade
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                GameObject tile = map.getTileAt(x, y);
                if (tile instanceof TimedSpikeTrap) {
                    ((TimedSpikeTrap) tile).resetForNewGame();
                }
            }
        }
        collectables.clear();
        collectables.addAll(startingCollectables);
        score = 0;
        elapsedSeconds = 0;
        collisionResolver.reset();
        state = GameState.RUNNING;
        eventBus.publish(new GameEvent(GameEvent.NEW_GAME_STARTED));
    }

    /**
     * Updates one frame of gameplay: timers, traps, enemies, player movement,
     * and collisions. Does nothing when paused or finished.
     *
     * @param deltaSeconds frame time in seconds
     */
    public void tick(float deltaSeconds) {
        if (state != GameState.RUNNING || deltaSeconds <= 0) {
            return;
        }
        elapsedSeconds += deltaSeconds;
        player.updateEffects(deltaSeconds);
        collisionResolver.update(deltaSeconds);

        // Map tile update loop (for TimedSpikeTrap toggling) integrated by Murad Macidzade
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                map.getTileAt(x, y).update(deltaSeconds, this);
            }
        }

        for (Enemy enemy : map.getEnemies()) {
            enemy.update(deltaSeconds, this);
        }
        collisionResolver.resolve(this);

        player.addMovementTime(deltaSeconds);
        while (state == GameState.RUNNING && player.canMoveOneCell()) {
            GridPosition next = player.getPosition().move(player.getDirection());
            if (!canPlayerEnter(next)) {
                player.clearMovementTime();
                break;
            }
            player.stepTo(next);
            collisionResolver.resolve(this);
        }
    }

    /**
     * Checks if the player can walk onto the given grid cell.
     *
     * @param position cell to check
     * @return true if inside the map and not blocked
     */
    public boolean canPlayerEnter(GridPosition position) {
        GameObject tile = map.getTileAt(position.x(), position.y());
        return tile != null && !tile.blocksMovement(player.hasKey());
    }

    /**
     * Checks if an enemy can step onto the given grid cell without hitting
     * walls, exits, or another enemy.
     *
     * @param position target cell
     * @param movingEnemy enemy trying to move
     * @return true if the cell is free for this enemy
     */
    public boolean canEnemyEnter(GridPosition position, Enemy movingEnemy) {
        GameObject tile = map.getTileAt(position.x(), position.y());
        if (tile == null || tile.blocksMovement(false)) {
            return false;
        }
        for (Enemy other : map.getEnemies()) {
            if (other != movingEnemy && other.getPosition().equals(position)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Adds points to the score and sends a score event.
     *
     * @param points points to add
     * @param reason short text explaining why points were added
     */
    public void addScore(int points, String reason) {
        score += points;
        eventBus.publish(new GameEvent(GameEvent.SCORE_CHANGED, score));
    }

    /**
     * Hurts the player when touching a trap or enemy (unless shield is active).
     * Triggers GAME_OVER if lives drop to 0.
     *
     * @param hazard trap or enemy that hit the player
     * @param position cell where the hit happened
     * @param sourceName name of the hazard
     */
    public void damagePlayer(Damaging hazard, GridPosition position, String sourceName) {
        if (state != GameState.RUNNING || player.hasShield()) {
            return;
        }
        int lost = player.loseLives(hazard.getDamageAmount());
        if (lost > 0) {
            eventBus.publish(new GameEvent(GameEvent.LIFE_LOST, position, score));
        }
        if (player.getLives() <= 0) {
            state = GameState.GAME_OVER;
            player.setMovement(null, false);
            eventBus.publish(new GameEvent(GameEvent.GAME_OVER, score));
        }
    }

    /**
     * Finishes the level as a win, adds time and life bonus points, and sends VictoryEvent.
     */
    public void finishVictory() {
        if (state != GameState.RUNNING) {
            return;
        }
        state = GameState.VICTORY;
        player.setMovement(null, false);
        int secondsLeft = Math.max(0, MAX_TIME_BONUS - (int) elapsedSeconds);
        addScore(VICTORY_SCORE + secondsLeft * POINTS_PER_SECOND + player.getLives() * POINTS_PER_LIFE,
                "Victory bonus");
        eventBus.publish(new GameEvent(GameEvent.VICTORY, score));
    }
}
