package com.teamname.mazegame.ui.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.teamname.mazegame.audio.AudioManager;
import com.teamname.mazegame.audio.MusicTrack;
import com.teamname.mazegame.audio.SoundId;
import com.teamname.mazegame.controller.GameController;
import com.teamname.mazegame.core.AppConfig;
import com.teamname.mazegame.core.BaseScreen;
import com.teamname.mazegame.core.ScreenManager;
import com.teamname.mazegame.map.MapData;
import com.teamname.mazegame.map.MapLoader;
import com.teamname.mazegame.model.entity.*;
import com.teamname.mazegame.model.world.GameState;
import com.teamname.mazegame.model.world.GameWorld;
import com.teamname.mazegame.model.world.MazeGrid;
import com.teamname.mazegame.model.world.TileType;
import com.teamname.mazegame.ui.hud.HUDOverlay;
import com.teamname.mazegame.view.CameraController;
import com.teamname.mazegame.view.VisualEffectsManager;
import com.teamname.mazegame.view.WorldRenderer;

/**
 * Main active gameplay screen coordinating the simulation loop,
 * world rendering, camera tracking, HUD, and pause overlay.
 */
public class GameScreen extends BaseScreen {
    private final FileHandle mapFile;
    private GameWorld world;
    private GameController controller;
    private WorldRenderer worldRenderer;
    private CameraController cameraController;
    private VisualEffectsManager effectsManager;
    private ShapeRenderer overlayRenderer;

    private OrthographicCamera worldCamera;
    private HUDOverlay hudOverlay;
    private PauseOverlay pauseOverlay;
    private InputMultiplexer inputMultiplexer;

    private float transitionTimer = 0.0f;
    private boolean transitionTriggered = false;

    public GameScreen(ScreenManager screenManager, FileHandle mapFile) {
        super(screenManager);
        this.mapFile = mapFile;
        initializeGame();
    }

    private void initializeGame() {
        // 1. Parse and build world from map specification
        MapLoader loader = new MapLoader();
        MapData mapData;
        try {
            mapData = loader.loadMap(mapFile);
        } catch (Exception e) {
            Gdx.app.error("GameScreen", "Failed to load map: " + mapFile.path(), e);
            screenManager.setScreen(new MainMenuScreen(screenManager));
            return;
        }

        GameState gameState = new GameState();
        MazeGrid grid = new MazeGrid(mapData.getWidth(), mapData.getHeight());
        this.world = new GameWorld(grid, gameState);

        float tileSize = AppConfig.TILE_SIZE;
        int hazardCount = 0;

        for (int r = 0; r < mapData.getHeight(); r++) {
            for (int c = 0; c < mapData.getWidth(); c++) {
                int token = mapData.getTile(c, r);
                TileType type = TileType.fromId(token);
                grid.setTile(c, r, type);

                float worldX = c * tileSize + tileSize * 0.5f;
                float worldY = r * tileSize + tileSize * 0.5f;

                if (token == 2) { // Player Spawn
                    Player player = new Player(worldX, worldY);
                    world.setPlayer(player);
                } else if (token == 3) { // Sunstone Key
                    KeyItem key = new KeyItem(worldX, worldY);
                    world.setKeyItem(key);
                } else if (token == 4) { // Portal of Dawn
                    ExitPortal portal = new ExitPortal(worldX, worldY);
                    world.setExitPortal(portal);
                } else if (token == 5) { // Hazard: Alternate between Traps, Enemies, and Chrono-Barriers
                    hazardCount++;
                    if (hazardCount % 3 == 1) {
                        world.addTrap(new SpikeTrap(worldX, worldY));
                    } else if (hazardCount % 3 == 2) {
                        boolean horizontalPatrol = (hazardCount % 2 == 0);
                        world.addEnemy(new GargoyleEnemy(worldX, worldY, horizontalPatrol));
                    } else {
                        world.addBarrier(new ChronoBarrier(worldX, worldY));
                    }
                }
            }
        }

        // 2. Setup Camera and Controllers
        worldCamera = new OrthographicCamera();
        worldCamera.setToOrtho(false, AppConfig.VIRTUAL_WIDTH, AppConfig.VIRTUAL_HEIGHT);

        controller = new GameController(world);
        worldRenderer = new WorldRenderer();
        cameraController = new CameraController(worldCamera);
        effectsManager = new VisualEffectsManager();
        overlayRenderer = new ShapeRenderer();

        // 3. Setup HUD and Pause Overlay
        hudOverlay = new HUDOverlay(gameState, this::togglePause);
        pauseOverlay = new PauseOverlay(
                this::resumeGame,
                () -> screenManager.setScreen(new GameScreen(screenManager, mapFile)),
                () -> screenManager.setScreen(new MainMenuScreen(screenManager))
        );

        // 4. Setup Input Multiplexer
        inputMultiplexer = new InputMultiplexer();
        inputMultiplexer.addProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Keys.ESCAPE) {
                    togglePause();
                    return true;
                }
                return false;
            }
        });
        inputMultiplexer.addProcessor(hudOverlay.getStage());
    }

    private void togglePause() {
        if (world.getState().isGameOver() || world.getState().isVictory()) return;
        boolean paused = !world.getState().isPaused();
        world.getState().setPaused(paused);

        inputMultiplexer.clear();
        inputMultiplexer.addProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Keys.ESCAPE) {
                    togglePause();
                    return true;
                }
                return false;
            }
        });

        if (paused) {
            inputMultiplexer.addProcessor(pauseOverlay.getStage());
        } else {
            inputMultiplexer.addProcessor(hudOverlay.getStage());
        }
        Gdx.input.setInputProcessor(inputMultiplexer);
    }

    private void resumeGame() {
        if (world.getState().isPaused()) {
            togglePause();
        }
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(inputMultiplexer);
        AudioManager.getInstance().playMusic(MusicTrack.GAMEPLAY, true);
    }

    @Override
    public void render(float delta) {
        // 1. Simulation Update
        if (!world.getState().isPaused()) {
            controller.update(delta);
            effectsManager.update(delta);
        }

        // 2. Camera Tracking
        cameraController.update(delta, world.getPlayer(), world.getGrid(),
                effectsManager.getShakeOffsetX(), effectsManager.getShakeOffsetY());

        // 3. Render Maze and World Entities
        worldRenderer.render(world, worldCamera, delta);

        // 4. Render Visual Effects (Screen Flash / Vignette)
        overlayRenderer.setProjectionMatrix(hudOverlay.getStage().getCamera().combined);
        effectsManager.renderOverlay(overlayRenderer);

        // 5. Render HUD Overlay
        hudOverlay.render(delta);

        // 6. Render Pause Menu Modal if active
        if (world.getState().isPaused()) {
            pauseOverlay.render(delta);
        }

        // 7. Check Victory / Defeat Transitions
        if (world.getState().isGameOver()) {
            transitionTimer += delta;
            if (transitionTimer > 0.8f && !transitionTriggered) {
                transitionTriggered = true;
                screenManager.setScreen(new GameOverScreen(screenManager, mapFile, world.getState()));
            }
        } else if (world.getState().isVictory()) {
            transitionTimer += delta;
            if (transitionTimer > 0.8f && !transitionTriggered) {
                transitionTriggered = true;
                screenManager.setScreen(new VictoryScreen(screenManager, mapFile, world.getState()));
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        hudOverlay.resize(width, height);
        pauseOverlay.resize(width, height);
    }

    @Override
    public void dispose() {
        super.dispose();
        worldRenderer.dispose();
        effectsManager.dispose();
        overlayRenderer.dispose();
        hudOverlay.dispose();
        pauseOverlay.dispose();
    }
}
