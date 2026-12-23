package com.mazerunner.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.utils.ScreenUtils;
import com.mazerunner.MazeRunnerGame;
import com.mazerunner.audio.AudioManager;
import com.mazerunner.core.GameState;
import com.mazerunner.core.GameWorld;
import com.mazerunner.data.KeyBindings;
import com.mazerunner.entities.Enemy;
import com.mazerunner.entities.Entry;
import com.mazerunner.entities.Exit;
import com.mazerunner.entities.ExtraLife;
import com.mazerunner.entities.GameObject;
import com.mazerunner.entities.Key;
import com.mazerunner.entities.PowerUp;
import com.mazerunner.entities.TimedSpikeTrap;
import com.mazerunner.entities.Trap;
import com.mazerunner.entities.Wall;
import com.mazerunner.events.EventBus;
import com.mazerunner.events.GameEvent;
import com.mazerunner.graphics.RenderFrame;
import com.mazerunner.graphics.RenderItem;
import com.mazerunner.graphics.Renderer;
import com.mazerunner.hud.Hud;
import com.mazerunner.input.Direction;
import com.mazerunner.map.GridMap;
import com.mazerunner.map.GridPosition;

/**
 * Active gameplay screen: reads configured player input and zoom keys,
 * ticks GameWorld, forwards events to AudioManager and Renderer, pauses on Esc,
 * switches to Victory or Game Over, and draws the sprite maze and HUD.
 * <p>
 * Elmar Memmedzade wrote the screen lifecycle, game-loop polling, pause and
 * victory/game-over screen transitions, and HUD updates.
 * Elmar Memmedzade and Asmar Yariyeva added the F11 fullscreen toggle and
 * Renderer / Hud viewport resize handling.
 * Asmar Yariyeva integrated {@code KeyBindings} input, {@code Renderer} + {@code RenderFrame}
 * conversion (including {@code TimedSpikeTrap}), zoom controls, and {@code EventBus} listeners
 * for {@code AudioManager} and {@code showDamageEffect}.
 *
 * @author Elmar Memmedzade
 * @author Asmar Yariyeva
 */
public class GameScreen extends ScreenAdapter {

    private final MazeRunnerGame game;
    private final GameWorld world;
    private final Renderer renderer;
    private final Hud hud;
    private final InputAdapter zoomScrollInput;

    /**
     * Creates a gameplay screen for the given GameWorld and subscribes
     * audio and damage visual effects to the world's EventBus.
     *
     * @param game main game instance
     * @param world game world session to play
     */
    public GameScreen(MazeRunnerGame game, GameWorld world) {
        this.game = game;
        this.world = world;
        this.renderer = new Renderer(game.getAssets());
        this.hud = new Hud(game.getBatch(), game.getSkin());
        this.zoomScrollInput = new InputAdapter() {
            @Override
            public boolean scrolled(float amountX, float amountY) {
                if (amountY < 0f) {
                    renderer.zoomIn();
                } else if (amountY > 0f) {
                    renderer.zoomOut();
                }
                return true;
            }
        };
        subscribeEvents();
    }

    // EventBus -> AudioManager and DamageEffects wiring integrated by Asmar Yariyeva
    private void subscribeEvents() {
        EventBus bus = world.getEventBus();
        final AudioManager audio = game.getAudio();

        bus.subscribe(GameEvent.LIFE_LOST, e -> {
            renderer.showDamageEffect(e.getPosition().x(), e.getPosition().y());
            if (audio != null) {
                audio.playLifeLost();
            }
        });

        bus.subscribe(GameEvent.KEY_COLLECTED, e -> {
            if (audio != null) {
                audio.playKeyCollected();
            }
        });

        bus.subscribe(GameEvent.VICTORY, e -> {
            if (audio != null) {
                audio.stopMusic();
                audio.playVictory();
            }
        });

        bus.subscribe(GameEvent.GAME_OVER, e -> {
            if (audio != null) {
                audio.stopMusic();
                audio.playGameOver();
            }
        });
    }

    /**
     * Returns the GameWorld currently being played on this screen.
     *
     * @return active GameWorld
     */
    public GameWorld getWorld() {
        return world;
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(zoomScrollInput);
        world.resume();
    }

    @Override
    public void render(float delta) {
        int pauseKey = game.getKeyBindings().keyFor(KeyBindings.Action.PAUSE);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(pauseKey)) {
            world.pause();
            if (game.getAudio() != null) {
                game.getAudio().playPauseMusic();
            }
            game.showMenu();
            return;
        }

        readZoomInput();
        readPlayerInput();

        float step = Math.min(delta, 0.05f);
        world.tick(step);

        if (world.getState() == GameState.VICTORY) {
            game.finishGame(true, world.getScore(), world.getElapsedSeconds());
            return;
        }
        if (world.getState() == GameState.GAME_OVER) {
            game.finishGame(false, world.getScore(), world.getElapsedSeconds());
            return;
        }

        ScreenUtils.clear(0.06f, 0.06f, 0.09f, 1f);
        renderer.render(buildRenderFrame(), step);
        String unlocked = game.getAchievements().pollRecentUnlock();
        if (unlocked != null) {
            hud.showBanner("Achievement Unlocked! " + unlocked);
        }
        hud.update(world);
        hud.draw();
    }

    private void readZoomInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.EQUALS)
                || Gdx.input.isKeyJustPressed(Input.Keys.PLUS)
                || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_ADD)
                || Gdx.input.isKeyJustPressed(Input.Keys.PAGE_UP)) {
            renderer.zoomIn();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.MINUS)
                || Gdx.input.isKeyJustPressed(Input.Keys.NUMPAD_SUBTRACT)
                || Gdx.input.isKeyJustPressed(Input.Keys.PAGE_DOWN)) {
            renderer.zoomOut();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_0)) {
            renderer.setZoom(1.0f);
        }
    }

    private void readPlayerInput() {
        KeyBindings keys = game.getKeyBindings();
        int upKey = keys.keyFor(KeyBindings.Action.UP);
        int downKey = keys.keyFor(KeyBindings.Action.DOWN);
        int leftKey = keys.keyFor(KeyBindings.Action.LEFT);
        int rightKey = keys.keyFor(KeyBindings.Action.RIGHT);
        int sprintKey = keys.keyFor(KeyBindings.Action.SPRINT);

        boolean sprint = Gdx.input.isKeyPressed(sprintKey)
                || (sprintKey == Input.Keys.SHIFT_LEFT && Gdx.input.isKeyPressed(Input.Keys.SHIFT_RIGHT));
        Direction dir = null;
        if (Gdx.input.isKeyPressed(upKey) || (upKey == Input.Keys.UP && Gdx.input.isKeyPressed(Input.Keys.W))) {
            dir = Direction.UP;
        } else if (Gdx.input.isKeyPressed(downKey) || (downKey == Input.Keys.DOWN && Gdx.input.isKeyPressed(Input.Keys.S))) {
            dir = Direction.DOWN;
        } else if (Gdx.input.isKeyPressed(leftKey) || (leftKey == Input.Keys.LEFT && Gdx.input.isKeyPressed(Input.Keys.A))) {
            dir = Direction.LEFT;
        } else if (Gdx.input.isKeyPressed(rightKey) || (rightKey == Input.Keys.RIGHT && Gdx.input.isKeyPressed(Input.Keys.D))) {
            dir = Direction.RIGHT;
        }
        world.setMovement(dir, sprint);
    }

    // Converts GameWorld state into RenderFrame (integrated by Asmar Yariyeva)
    private RenderFrame buildRenderFrame() {
        GridMap map = world.getMap();
        GridPosition playerPos = world.getPlayer().getPosition();
        boolean hasKey = world.getPlayer().hasKey();

        RenderFrame frame = new RenderFrame(map.getWidth(), map.getHeight(), playerPos.x(), playerPos.y());

        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                GameObject tile = map.getTileAt(x, y);
                if (tile instanceof Wall) {
                    frame.addObject(new RenderItem(RenderItem.Type.WALL, x, y));
                } else if (tile instanceof Entry) {
                    frame.addObject(new RenderItem(RenderItem.Type.ENTRY, x, y));
                } else if (tile instanceof Exit) {
                    RenderItem.Type exitType = hasKey
                            ? RenderItem.Type.OPEN_EXIT
                            : RenderItem.Type.LOCKED_EXIT;
                    frame.addObject(new RenderItem(exitType, x, y));
                } else if (tile instanceof Trap) {
                    frame.addObject(new RenderItem(RenderItem.Type.TRAP, x, y));
                } else if (tile instanceof TimedSpikeTrap) {
                    if (((TimedSpikeTrap) tile).isActive()) {
                        frame.addObject(new RenderItem(RenderItem.Type.SPECIAL_OBSTACLE, x, y));
                    }
                }
            }
        }

        for (GameObject item : world.getCollectables()) {
            if (item instanceof Key) {
                frame.addObject(new RenderItem(RenderItem.Type.KEY, item.getX(), item.getY()));
            } else if (item instanceof ExtraLife) {
                frame.addObject(new RenderItem(RenderItem.Type.EXTRA_LIFE, item.getX(), item.getY()));
            } else if (item instanceof PowerUp) {
                frame.addObject(new RenderItem(RenderItem.Type.SPEED_POWER_UP, item.getX(), item.getY()));
            }
        }

        for (Enemy enemy : map.getEnemies()) {
            frame.addObject(new RenderItem(RenderItem.Type.ENEMY, enemy.getX(), enemy.getY()));
        }

        return frame;
    }

    @Override
    public void resize(int width, int height) {
        renderer.resize(width, height);
        hud.resize(width, height);
    }

    @Override
    public void hide() {
        if (Gdx.input.getInputProcessor() == zoomScrollInput) {
            Gdx.input.setInputProcessor(null);
        }
        world.pause();
    }

    @Override
    public void dispose() {
        hud.dispose();
        renderer.dispose();
    }
}
