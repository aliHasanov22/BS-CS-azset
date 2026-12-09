package com.mazerunner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.mazerunner.core.GameWorld;
import com.mazerunner.entities.Enemy;
import com.mazerunner.entities.EnemyState;
import com.mazerunner.entities.Entry;
import com.mazerunner.entities.Exit;
import com.mazerunner.entities.TimedSpikeTrap;
import com.mazerunner.entities.Trap;
import com.mazerunner.entities.Wall;
import com.mazerunner.input.Direction;
import com.mazerunner.map.GridMap;
import com.mazerunner.map.GridPosition;
import com.mazerunner.map.ObjectFactory;

/**
 * Unit tests for Enemy AI states and traps.
 * <p>
 * Murad Macidzade wrote the Enemy 4-state AI tests and obstacle checks.
 * Ali Hasanov added the full GameWorld integration assertions in {@link #testTraps()}
 * covering {@code ObjectFactory.TIMED_TRAP_ID}, {@code GameWorld.tick}, and reset.
 *
 * @author Murad Macidzade
 * @author Ali Hasanov
 */
public class ObstaclesAiTest {

    @Test
    public void testPatrolToAttack() {
        GridMap map = makeMap(10, 3);
        Enemy enemy = new Enemy(7, 1);
        map.setTile(enemy);
        GameWorld world = new GameWorld(map);

        world.tick(0.01f);
        assertEquals(EnemyState.PATROL, enemy.getState());
        assertEquals(new GridPosition(7, 1), enemy.getHomePosition());

        // Move player close to enemy -> switches to ATTACK and steps closer
        world.getPlayer().stepTo(new GridPosition(3, 1));
        world.tick(Enemy.SECONDS_PER_STEP);
        assertEquals(EnemyState.ATTACK, enemy.getState());
        assertEquals(new GridPosition(6, 1), enemy.getPosition());
    }

    @Test
    public void testAttackToEvadeWithShield() {
        GridMap map = makeMap(10, 3);
        Enemy enemy = new Enemy(5, 1);
        map.setTile(enemy);
        GameWorld world = new GameWorld(map);

        world.getPlayer().stepTo(new GridPosition(3, 1));
        world.tick(0.01f);
        assertEquals(EnemyState.ATTACK, enemy.getState());

        // Turn on shield -> enemy runs away
        world.getPlayer().activateShield(4.0f);
        world.tick(Enemy.SECONDS_PER_STEP);
        assertEquals(EnemyState.EVADE, enemy.getState());
        int newDistance = Math.abs(enemy.getX() - 3) + Math.abs(enemy.getY() - 1);
        assertTrue(newDistance > 2);
    }

    @Test
    public void testRetreatAndBackToPatrol() {
        GridMap map = makeMap(10, 3);
        Enemy enemy = new Enemy(7, 1);
        map.setTile(enemy);
        GameWorld world = new GameWorld(map);

        // Enemy steps from (7,1) to (6,1) while chasing
        world.getPlayer().stepTo(new GridPosition(3, 1));
        world.tick(Enemy.SECONDS_PER_STEP);
        assertEquals(new GridPosition(6, 1), enemy.getPosition());

        // Player moves out of range -> enemy retreats to (7,1) and goes back to PATROL
        world.getPlayer().stepTo(new GridPosition(0, 1));
        world.tick(0.01f);
        assertEquals(EnemyState.RETREAT, enemy.getState());

        world.tick(Enemy.SECONDS_PER_STEP);
        assertEquals(new GridPosition(7, 1), enemy.getPosition());
        assertEquals(EnemyState.PATROL, enemy.getState());

        // Hitting the player also makes the enemy retreat
        world.getPlayer().stepTo(new GridPosition(6, 1));
        world.tick(Enemy.SECONDS_PER_STEP);
        assertEquals(2, world.getPlayer().getLives());
        assertEquals(EnemyState.RETREAT, enemy.getState());
    }

    @Test
    public void testEnemyGoesAroundWall() {
        GridMap map = makeMap(6, 4);
        GridPosition wallPos = new GridPosition(2, 1);
        map.setTile(new Wall(2, 1));
        Enemy enemy = new Enemy(1, 1);
        map.setTile(enemy);
        GameWorld world = new GameWorld(map);

        world.getPlayer().stepTo(new GridPosition(3, 1));
        for (int i = 0; i < 4; i++) {
            world.tick(Enemy.SECONDS_PER_STEP);
            assertNotEquals(wallPos, enemy.getPosition());
        }
        assertEquals(new GridPosition(3, 1), enemy.getPosition());
    }

    @Test
    public void testTraps() {
        // ObjectFactory + GameWorld.tick integration checks added with Ali Hasanov
        ObjectFactory factory = new ObjectFactory();
        assertTrue(factory.create(ObjectFactory.TIMED_TRAP_ID, 1, 1) instanceof TimedSpikeTrap);

        Trap trap = new Trap(1, 1);
        assertEquals(1, trap.getDamageAmount());

        GridMap map = makeMap(5, 3);
        TimedSpikeTrap spikes = (TimedSpikeTrap) factory.create(ObjectFactory.TIMED_TRAP_ID, 1, 1);
        map.setTile(spikes);
        GameWorld world = new GameWorld(map);

        assertTrue(spikes.isActive());
        assertEquals(1, spikes.getDamageAmount());

        // Step onto active spikes -> lose 1 life, cooldown prevents instant drain
        world.setMovement(Direction.RIGHT, false);
        world.tick(0.10f);
        world.setMovement(null, false);
        assertEquals(2, world.getPlayer().getLives());
        world.tick(1.5f);
        assertEquals(2, world.getPlayer().getLives());

        // Step off, wait until world.tick toggles spikes off (total >= 2.0s), walk over safely
        world.setMovement(Direction.LEFT, false);
        world.tick(0.10f);
        world.setMovement(null, false);
        world.tick(0.40f);
        assertFalse(spikes.isActive());
        assertEquals(0, spikes.getDamageAmount());

        world.setMovement(Direction.RIGHT, false);
        world.tick(0.10f);
        world.setMovement(null, false);
        assertEquals(2, world.getPlayer().getLives());

        // After another 2s in world.tick, spikes pop back up under player -> lose 1 life
        world.tick(2.0f);
        assertTrue(spikes.isActive());
        assertEquals(1, world.getPlayer().getLives());

        // Reset restores active spikes and 3 lives
        world.tick(2.0f);
        assertFalse(spikes.isActive());
        world.resetForNewGame();
        assertTrue(spikes.isActive());
        assertEquals(3, world.getPlayer().getLives());
    }

    private GridMap makeMap(int width, int height) {
        GridMap map = new GridMap(width, height);
        map.setTile(new Entry(0, 1));
        map.setTile(new Exit(width - 1, 1));
        return map;
    }
}
