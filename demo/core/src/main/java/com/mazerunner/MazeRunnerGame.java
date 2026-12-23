package com.mazerunner;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.mazerunner.audio.AudioManager;
import com.mazerunner.core.GameWorld;
import com.mazerunner.data.Achievement;
import com.mazerunner.data.AchievementManager;
import com.mazerunner.data.BadFormatException;
import com.mazerunner.data.KeyBindings;
import com.mazerunner.data.MapCatalog;
import com.mazerunner.data.SaveManager;
import com.mazerunner.entities.Entry;
import com.mazerunner.entities.Exit;
import com.mazerunner.entities.Key;
import com.mazerunner.entities.Trap;
import com.mazerunner.entities.Wall;
import com.mazerunner.graphics.GameAssets;
import com.mazerunner.map.GridMap;
import com.mazerunner.screens.EndScreen;
import com.mazerunner.screens.GameScreen;
import com.mazerunner.screens.HighScoreScreen;
import com.mazerunner.screens.MapSelectScreen;
import com.mazerunner.screens.MenuScreen;

/**
 * Main libGDX Game class that connects screens, sprite assets, audio,
 * map loading, save files, key bindings, achievements, and high scores.
 *
 * Game controller and screen switching: Elmar Memmedzade.
 * Fullscreen toggle and GameAssets/AudioManager setup: Elmar Memmedzade, Asmar Yariyeva.
 * MapCatalog, SaveManager, KeyBindings, and AchievementManager setup: Maryamkhanim Babayeva.
 *
 * @author Elmar Memmedzade
 * @author Asmar Yariyeva
 * @author Maryamkhanim Babayeva
 */
public class MazeRunnerGame extends Game {

    /** Default windowed width in pixels. */
    public static final int WINDOW_WIDTH = 960;

    /** Default windowed height in pixels. */
    public static final int WINDOW_HEIGHT = 640;

    private static final File SCORE_FILE = new File("highscores.properties");
    private static final File SAVE_FILE = new File("savegame.properties");
    private static final File ACHIEVEMENTS_SAVE_FILE = new File("achievements_progress.properties");

    private SpriteBatch batch;
    private Skin skin;
    private GameAssets assets;
    private AudioManager audio;
    private GameScreen activeGame;
    private String currentMapPath;
    private final HighScores highScores = new HighScores();
    private final SaveManager saveManager = new SaveManager();
    private KeyBindings keyBindings = KeyBindings.defaults();
    private AchievementManager achievements = new AchievementManager(new ArrayList<Achievement>());

    /**
     * Creates the game instance.
     */
    public MazeRunnerGame() {
    }

    @Override
    public void create() {
        batch = new SpriteBatch();
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        assets = new GameAssets();
        audio = new AudioManager();
        highScores.load(SCORE_FILE);
        keyBindings = loadKeyBindings();
        achievements = loadAchievements();
        showMenu();
    }

    @Override
    public void render() {
        if (Gdx.input != null && Gdx.input.isKeyJustPressed(Input.Keys.F11)) {
            toggleFullscreen();
        }
        super.render();
    }

    /**
     * Opens the main menu (also used as the pause menu) and plays menu music
     * when no paused game is active.
     */
    public void showMenu() {
        if (!hasActiveGame() && audio != null) {
            audio.playMenuMusic();
        }
        switchScreen(new MenuScreen(this));
    }

    /**
     * Opens the map selection screen.
     */
    public void showMapSelect() {
        switchScreen(new MapSelectScreen(this));
    }

    /**
     * Opens the high scores screen.
     */
    public void showHighScores() {
        switchScreen(new HighScoreScreen(this));
    }

    /**
     * Starts a new game on the chosen map file name and starts gameplay music.
     *
     * @param mapPath map file name in assets/maps, or "demo"
     */
    public void startGame(String mapPath) {
        if (activeGame != null) {
            activeGame.dispose();
        }
        currentMapPath = mapPath;
        GameWorld world = loadWorld(mapPath);
        achievements.attachTo(world.getEventBus());
        if (audio != null) {
            audio.playGameplayMusic();
        }
        activeGame = new GameScreen(this, world);
        setScreen(activeGame);
    }

    /**
     * Resumes the paused game and restores gameplay music if one exists,
     * loads a saved game if present, or starts the first valid map.
     */
    public void continueGame() {
        if (activeGame != null) {
            if (audio != null) {
                audio.resumePreviousMusic();
            }
            setScreen(activeGame);
            return;
        }
        if (hasSavedGame() && loadSavedGame()) {
            return;
        }
        List<String> validMaps = MapCatalog.listValidMapNames();
        if (!validMaps.isEmpty()) {
            startGame(validMaps.get(0));
            return;
        }
        startGame("demo");
    }

    /**
     * Saves the active game session and achievement progress to disk.
     *
     * @return true if the game was saved
     */
    public boolean saveCurrentGame() {
        if (activeGame == null) {
            return false;
        }
        try {
            saveManager.saveGame(activeGame.getWorld(), currentMapPath);
            saveAchievementsProgress();
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * Loads a saved game from savegame.properties and switches to gameplay.
     *
     * @return true if the saved game loaded cleanly
     */
    public boolean loadSavedGame() {
        if (!hasSavedGame()) {
            return false;
        }
        try {
            GameWorld world = saveManager.loadGame();
            if (activeGame != null) {
                activeGame.dispose();
            }
            currentMapPath = saveManager.getLastLoadedMapName();
            achievements.attachTo(world.getEventBus());
            if (audio != null) {
                audio.playGameplayMusic();
            }
            activeGame = new GameScreen(this, world);
            setScreen(activeGame);
            return true;
        } catch (BadFormatException e) {
            return false;
        }
    }

    /**
     * Checks whether savegame.properties currently exists on disk.
     *
     * @return true if a saved game file is available
     */
    public boolean hasSavedGame() {
        return SAVE_FILE.isFile();
    }

    /**
     * Restarts the last played map.
     */
    public void restartGame() {
        if (currentMapPath != null && !currentMapPath.isEmpty()) {
            startGame(currentMapPath);
        } else {
            List<String> validMaps = MapCatalog.listValidMapNames();
            if (!validMaps.isEmpty()) {
                startGame(validMaps.get(0));
            } else {
                startGame("demo");
            }
        }
    }

    /**
     * Ends the current game, records the score and achievements, and shows Victory or Game Over.
     *
     * @param won true on victory, false on game over
     * @param score final score
     * @param seconds completion or survival time in seconds
     */
    public void finishGame(boolean won, int score, float seconds) {
        highScores.addScore(score);
        highScores.save(SCORE_FILE);
        saveAchievementsProgress();
        GameScreen finished = activeGame;
        activeGame = null;
        setScreen(new EndScreen(this, won, score, seconds));
        if (finished != null) {
            finished.dispose();
        }
    }

    /**
     * Checks whether a paused game session is currently in memory.
     *
     * @return true if a game is in progress
     */
    public boolean hasActiveGame() {
        return activeGame != null;
    }

    /**
     * Toggles between fullscreen display mode and 960x640 resizable windowed mode,
     * and updates both the active screen and any paused GameScreen viewports.
     */
    public void toggleFullscreen() {
        if (Gdx.graphics == null) {
            return;
        }
        if (Gdx.graphics.isFullscreen()) {
            Gdx.graphics.setWindowedMode(WINDOW_WIDTH, WINDOW_HEIGHT);
        } else {
            Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
        }
        int width = Gdx.graphics.getWidth();
        int height = Gdx.graphics.getHeight();
        Screen current = getScreen();
        if (current != null) {
            current.resize(width, height);
        }
        if (activeGame != null && activeGame != current) {
            activeGame.resize(width, height);
        }
    }

    /**
     * Returns the shared sprite batch.
     *
     * @return sprite batch
     */
    public SpriteBatch getBatch() {
        return batch;
    }

    /**
     * Returns the UI skin loaded from assets/ui/uiskin.json.
     *
     * @return Scene2D skin
     */
    public Skin getSkin() {
        return skin;
    }

    /**
     * Returns the loaded maze sprite assets.
     *
     * @return shared GameAssets instance
     */
    public GameAssets getAssets() {
        return assets;
    }

    /**
     * Returns the audio manager for music tracks and sound effects.
     *
     * @return shared AudioManager instance
     */
    public AudioManager getAudio() {
        return audio;
    }

    /**
     * Returns the high scores manager.
     *
     * @return high scores object
     */
    public HighScores getHighScores() {
        return highScores;
    }

    /**
     * Returns the active keyboard bindings loaded from config or defaults.
     *
     * @return keyboard bindings
     */
    public KeyBindings getKeyBindings() {
        return keyBindings;
    }

    /**
     * Returns the achievement manager tracking unlocked events.
     *
     * @return achievement manager
     */
    public AchievementManager getAchievements() {
        return achievements;
    }

    private void switchScreen(Screen next) {
        Screen old = getScreen();
        setScreen(next);
        if (old != null && old != activeGame) {
            old.dispose();
        }
    }

    private GameWorld loadWorld(String mapPath) {
        if (mapPath != null && !"demo".equals(mapPath)) {
            try {
                return MapCatalog.load(mapPath);
            } catch (BadFormatException e) {
                // fall back to demo world if file is missing or invalid
            }
        }
        return createDemoWorld();
    }

    private KeyBindings loadKeyBindings() {
        File[] candidates = {
            new File("keybindings.properties"),
            new File("config/keybindings.properties"),
            new File("assets/keybindings.properties"),
            new File("../keybindings.properties"),
            new File("../config/keybindings.properties")
        };
        for (File file : candidates) {
            if (file.isFile()) {
                try (InputStream in = new FileInputStream(file)) {
                    return KeyBindings.read(in);
                } catch (IOException e) {
                    return KeyBindings.defaults();
                }
            }
        }
        try (InputStream jarIn = MazeRunnerGame.class.getResourceAsStream("/keybindings.properties")) {
            if (jarIn != null) {
                return KeyBindings.read(jarIn);
            }
        } catch (IOException e) {
            // fall back to defaults
        }
        return KeyBindings.defaults();
    }

    private AchievementManager loadAchievements() {
        AchievementManager manager;
        try {
            manager = AchievementManager.loadFromAssets();
        } catch (BadFormatException e) {
            manager = new AchievementManager(new ArrayList<Achievement>());
        }
        if (ACHIEVEMENTS_SAVE_FILE.isFile()) {
            try (InputStream in = new FileInputStream(ACHIEVEMENTS_SAVE_FILE)) {
                manager.loadProgress(in);
            } catch (IOException e) {
                // ignore unreadable progress file
            }
        }
        return manager;
    }

    private void saveAchievementsProgress() {
        try (OutputStream out = new FileOutputStream(ACHIEVEMENTS_SAVE_FILE)) {
            achievements.saveProgress(out);
        } catch (IOException e) {
            // ignore write error
        }
    }

    /**
     * Builds a small default level used when no external map files exist yet.
     *
     * @return playable fallback GameWorld
     */
    public static GameWorld createDemoWorld() {
        GridMap map = new GridMap(9, 7);
        for (int x = 0; x < 9; x++) {
            map.setTile(new Wall(x, 0));
            map.setTile(new Wall(x, 6));
        }
        for (int y = 0; y < 7; y++) {
            map.setTile(new Wall(0, y));
            map.setTile(new Wall(8, y));
        }
        map.setTile(new Entry(0, 3));
        map.setTile(new Exit(8, 3));
        map.setTile(new Wall(4, 2));
        map.setTile(new Wall(4, 3));
        map.setTile(new Wall(4, 4));
        map.setTile(new Trap(6, 3));

        GameWorld world = new GameWorld(map);
        world.addCollectable(new Key(2, 3));
        return world;
    }

    @Override
    public void dispose() {
        Screen current = getScreen();
        if (current != null) {
            current.dispose();
        }
        if (activeGame != null && activeGame != current) {
            activeGame.dispose();
        }
        if (assets != null) assets.dispose();
        if (audio != null) audio.dispose();
        if (batch != null) batch.dispose();
        if (skin != null) skin.dispose();
    }
}
