package com.mazerunner.data;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;
import java.util.Properties;

import com.mazerunner.core.GameState;
import com.mazerunner.core.GameWorld;
import com.mazerunner.entities.Enemy;
import com.mazerunner.entities.EnemyState;
import com.mazerunner.entities.Entry;
import com.mazerunner.entities.Exit;
import com.mazerunner.entities.ExtraLife;
import com.mazerunner.entities.GameObject;
import com.mazerunner.entities.Key;
import com.mazerunner.entities.Player;
import com.mazerunner.entities.PowerUp;
import com.mazerunner.entities.TimedSpikeTrap;
import com.mazerunner.entities.Trap;
import com.mazerunner.entities.Wall;
import com.mazerunner.items.PowerUpType;
import com.mazerunner.map.GridMap;
import com.mazerunner.map.GridPosition;
import com.mazerunner.map.ObjectFactory;

/**
 * Saves and loads the game state using a simple .properties file.
 * <p>
 * Maryamkhanim Babayeva wrote the .properties save and load logic for map tiles,
 * enemies, collectable items, player state, elapsed time, and score. Murad Macidzade
 * integrated {@code EnemyState} / home-position persistence and the {@code TimedSpikeTrap}
 * tile code mapping in {@code getTileCode}.
 *
 * @author Maryamkhanim Babayeva
 * @author Murad Macidzade
 */
public class SaveManager {

    private static final String SAVE_FILE = "savegame.properties";

    private final ObjectFactory factory = new ObjectFactory();
    private String lastLoadedMapName = "";

    /**
     * Creates a save manager.
     */
    public SaveManager() {
    }

    /**
     * Returns the map name from the last loaded save.
     *
     * @return map file name
     */
    public String getLastLoadedMapName() {
        return lastLoadedMapName;
    }

    /**
     * Saves the game into savegame.properties.
     *
     * @param world game world to save
     * @param mapName current map name
     * @throws IOException if writing fails
     */
    public void saveGame(GameWorld world, String mapName) throws IOException {
        try (OutputStream out = new FileOutputStream(new File(SAVE_FILE))) {
            save(world, mapName, out);
        }
    }

    /**
     * Loads the game from savegame.properties.
     *
     * @return restored GameWorld
     */
    public GameWorld loadGame() {
        try (InputStream in = new FileInputStream(new File(SAVE_FILE))) {
            return load(in);
        } catch (IOException e) {
            throw new BadFormatException("Could not open save file.", e);
        }
    }

    /**
     * Writes the current game state to an output stream.
     *
     * @param world game world to save
     * @param mapName name of the current map
     * @param out output stream
     * @throws IOException if writing fails
     */
    public void save(GameWorld world, String mapName, OutputStream out) throws IOException {
        Properties props = new Properties();
        GridMap map = world.getMap();
        Player player = world.getPlayer();

        props.setProperty("map.name", mapName == null ? "" : mapName);
        props.setProperty("map.width", String.valueOf(map.getWidth()));
        props.setProperty("map.height", String.valueOf(map.getHeight()));

        // save grid tiles
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                props.setProperty("tile." + x + "," + y, String.valueOf(getTileCode(map.getTileAt(x, y))));
            }
        }

        // save enemies (x,y,startX,startY,STATE)
        List<Enemy> enemies = map.getEnemies();
        props.setProperty("enemy.count", String.valueOf(enemies.size()));
        for (int i = 0; i < enemies.size(); i++) {
            Enemy e = enemies.get(i);
            GridPosition home = e.getHomePosition();
            props.setProperty("enemy." + i,
                    e.getX() + "," + e.getY() + "," + home.x() + "," + home.y() + "," + e.getState().name());
        }

        // save uncollected items
        List<GameObject> items = world.getCollectables();
        props.setProperty("item.count", String.valueOf(items.size()));
        for (int i = 0; i < items.size(); i++) {
            GameObject item = items.get(i);
            String type = "KEY";
            float duration = 0;
            if (item instanceof ExtraLife) {
                type = "LIFE";
            } else if (item instanceof PowerUp) {
                PowerUp p = (PowerUp) item;
                type = p.getType().name();
                duration = p.getDurationSeconds();
            }
            props.setProperty("item." + i, type + "," + item.getX() + "," + item.getY() + "," + duration);
        }

        // save player and score
        props.setProperty("player.x", String.valueOf(player.getX()));
        props.setProperty("player.y", String.valueOf(player.getY()));
        props.setProperty("player.lives", String.valueOf(player.getLives()));
        props.setProperty("player.keys", String.valueOf(player.getKeyCount()));
        props.setProperty("player.shield", String.valueOf(player.getShieldTime()));
        props.setProperty("player.speed", String.valueOf(player.getSpeedBoostTime()));
        props.setProperty("world.score", String.valueOf(world.getScore()));
        props.setProperty("world.elapsed", String.valueOf(world.getElapsedSeconds()));
        props.setProperty("world.state", world.getState().name());

        props.store(out, "Saved Game");
    }

    /**
     * Reads a saved game from an input stream and rebuilds the GameWorld.
     *
     * @param in input stream with saved properties
     * @return restored GameWorld
     */
    public GameWorld load(InputStream in) {
        Properties props = new Properties();
        try {
            props.load(in);
            lastLoadedMapName = props.getProperty("map.name", "");
            int width = Integer.parseInt(props.getProperty("map.width"));
            int height = Integer.parseInt(props.getProperty("map.height"));

            GridMap map = new GridMap(width, height);
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    int code = Integer.parseInt(props.getProperty("tile." + x + "," + y));
                    map.setTile(factory.create(code, x, y));
                }
            }

            int enemyCount = Integer.parseInt(props.getProperty("enemy.count"));
            for (int i = 0; i < enemyCount; i++) {
                String[] parts = props.getProperty("enemy." + i).split(",");
                int ex = Integer.parseInt(parts[0]);
                int ey = Integer.parseInt(parts[1]);
                int sx = parts.length >= 4 ? Integer.parseInt(parts[2]) : ex;
                int sy = parts.length >= 4 ? Integer.parseInt(parts[3]) : ey;
                EnemyState st = parts.length >= 5 ? EnemyState.valueOf(parts[4]) : EnemyState.PATROL;
                Enemy enemy = new Enemy(sx, sy);
                map.setTile(enemy);
                enemy.restoreState(ex, ey, st);
            }

            GameWorld world = new GameWorld(map);

            int itemCount = Integer.parseInt(props.getProperty("item.count"));
            for (int i = 0; i < itemCount; i++) {
                String[] parts = props.getProperty("item." + i).split(",");
                int x = Integer.parseInt(parts[1]);
                int y = Integer.parseInt(parts[2]);
                float dur = Float.parseFloat(parts[3]);
                if ("KEY".equals(parts[0])) {
                    world.addCollectable(new Key(x, y));
                } else if ("LIFE".equals(parts[0])) {
                    world.addCollectable(new ExtraLife(x, y));
                } else if ("SPEED_BOOST".equals(parts[0])) {
                    world.addCollectable(new PowerUp(x, y, PowerUpType.SPEED_BOOST, dur));
                } else if ("SHIELD".equals(parts[0])) {
                    world.addCollectable(new PowerUp(x, y, PowerUpType.SHIELD, dur));
                }
            }

            // restore player position, lives, keys and power-ups
            Player player = world.getPlayer();
            int px = Integer.parseInt(props.getProperty("player.x"));
            int py = Integer.parseInt(props.getProperty("player.y"));
            player.resetForNewGame(px, py, Integer.parseInt(props.getProperty("player.lives")));

            int keys = Integer.parseInt(props.getProperty("player.keys"));
            for (int i = 0; i < keys; i++) {
                player.addKey();
            }
            float shield = Float.parseFloat(props.getProperty("player.shield"));
            if (shield > 0) player.activateShield(shield);
            float speed = Float.parseFloat(props.getProperty("player.speed"));
            if (speed > 0) player.activateSpeedBoost(speed);

            int score = Integer.parseInt(props.getProperty("world.score"));
            if (score != 0) {
                world.addScore(score, "Saved score");
            }
            world.setElapsedSeconds(Float.parseFloat(props.getProperty("world.elapsed", "0")));
            if (GameState.PAUSED.name().equals(props.getProperty("world.state"))) {
                world.pause();
            }
            return world;
        } catch (Exception e) {
            throw new BadFormatException("Failed to load save data.", e);
        }
    }

    private int getTileCode(GameObject tile) {
        if (tile instanceof Wall) return ObjectFactory.WALL_ID;
        if (tile instanceof Entry) return ObjectFactory.ENTRY_ID;
        if (tile instanceof Exit) return ObjectFactory.EXIT_ID;
        if (tile instanceof Trap) return ObjectFactory.TRAP_ID;
        // Integrated by Murad Macidzade for TimedSpikeTrap persistence
        if (tile instanceof TimedSpikeTrap) return ObjectFactory.TIMED_TRAP_ID;
        return ObjectFactory.FREE_PATH_ID;
    }
}
