package com.mazerunner.data;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.mazerunner.core.GameState;
import com.mazerunner.core.GameWorld;
import com.mazerunner.entities.Enemy;
import com.mazerunner.entities.Entry;
import com.mazerunner.entities.Exit;
import com.mazerunner.entities.ExtraLife;
import com.mazerunner.entities.Key;
import com.mazerunner.entities.PowerUp;
import com.mazerunner.input.Direction;
import com.mazerunner.items.PowerUpType;
import com.mazerunner.map.GridMap;
import com.mazerunner.map.GridPosition;

/**
 * Unit tests for SaveManager game state persistence and AchievementManager unlocking.
 *
 * @author Maryamkhanim Babayeva
 */
class SaveAndAchievementTest {

    @Test
    void saveAndLoadRestoresFullGameWorldState() throws IOException {
        GridMap map = new GridMap(5, 3);
        map.setTile(new Entry(0, 1));
        map.setTile(new Exit(4, 1));
        map.setTile(new Enemy(3, 1));

        GameWorld world = new GameWorld(map);
        world.addCollectable(new Key(1, 1));
        world.addCollectable(new ExtraLife(2, 1));
        world.addCollectable(new PowerUp(2, 2, PowerUpType.SHIELD, 4.0f));

        // Move right onto (1,1) to pick up the key, then activate shield and pause
        world.setMovement(Direction.RIGHT, false);
        world.tick(0.25f);
        world.getPlayer().activateShield(3.5f);
        world.addScore(250, "bonus");
        world.pause();

        SaveManager manager = new SaveManager();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        manager.save(world, "level-1.properties", out);

        GameWorld restored = manager.load(new ByteArrayInputStream(out.toByteArray()));
        assertEquals("level-1.properties", manager.getLastLoadedMapName());
        assertEquals(new GridPosition(1, 1), restored.getPlayer().getPosition());
        assertTrue(restored.getPlayer().hasKey());
        assertTrue(restored.getPlayer().hasShield());
        assertEquals(world.getScore(), restored.getScore());
        assertEquals(GameState.PAUSED, restored.getState());
        assertEquals(2, restored.getCollectables().size());
        assertEquals(1, restored.getMap().getEnemies().size());
    }

    @Test
    void achievementsLoadFromAssetsAndUnlockViaEventBus() throws IOException {
        AchievementManager achievements = AchievementManager.loadFromAssets();
        assertEquals(5, achievements.getAchievements().size());

        GridMap map = new GridMap(4, 3);
        map.setTile(new Entry(0, 1));
        map.setTile(new Exit(3, 1));
        GameWorld world = new GameWorld(map);
        world.addCollectable(new Key(1, 1));

        achievements.attachTo(world.getEventBus());
        assertFalse(findAchievement(achievements, "first_key").isUnlocked());

        world.setMovement(Direction.RIGHT, false);
        world.tick(1.0f);

        assertTrue(findAchievement(achievements, "first_key").isUnlocked());
        assertTrue(findAchievement(achievements, "first_win").isUnlocked());
        assertTrue(findAchievement(achievements, "high_score").isUnlocked());

        ByteArrayOutputStream progressOut = new ByteArrayOutputStream();
        achievements.saveProgress(progressOut);

        AchievementManager reloaded = AchievementManager.loadFromAssets();
        reloaded.loadProgress(new ByteArrayInputStream(progressOut.toByteArray()));
        assertTrue(findAchievement(reloaded, "first_key").isUnlocked());
    }

    private static Achievement findAchievement(AchievementManager manager, String id) {
        for (Achievement item : manager.getAchievements()) {
            if (item.getId().equals(id)) {
                return item;
            }
        }
        throw new AssertionError("Achievement not found: " + id);
    }
}
