package com.mazerunner;

import java.util.List;

import com.mazerunner.core.GameState;
import com.mazerunner.core.GameWorld;
import com.mazerunner.data.MapCatalog;
import com.mazerunner.graphics.DamageEffects;
import com.mazerunner.graphics.RenderFrame;
import com.mazerunner.graphics.RenderItem;
import com.mazerunner.hud.HudMath;
import com.mazerunner.map.GridPosition;

/**
 * Headless checks for HUD helpers, high scores, map catalog loading,
 * render frame data structures, damage effect timers, and pause transitions.
 * <p>
 * Elmar Memmedzade wrote the HUD math, high-score, and demo pause checks.
 * Ali Hasanov added the cross-module {@code MapCatalog}, {@code RenderFrame},
 * and {@code DamageEffects} checks.
 *
 * @author Elmar Memmedzade
 * @author Ali Hasanov
 */
public final class ScreensSelfTest {

    private ScreensSelfTest() {
    }

    /**
     * Runs all screen, graphics data, and HUD math checks without opening a window.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        // time formatting
        check(HudMath.formatTime(0).equals("00:00"), "0 seconds");
        check(HudMath.formatTime(9.8f).equals("00:09"), "cut decimals");
        check(HudMath.formatTime(75.2f).equals("01:15"), "minutes and seconds");
        check(HudMath.formatTime(-3f).equals("00:00"), "negative clamped");

        // exit arrow angles
        GridPosition center = new GridPosition(3, 3);
        check(Math.abs(HudMath.angleBetween(center, new GridPosition(7, 3)) - 0f) < 0.01f, "right is 0");
        check(Math.abs(HudMath.angleBetween(center, new GridPosition(3, 8)) - 90f) < 0.01f, "up is 90");
        check(Math.abs(HudMath.angleBetween(center, new GridPosition(3, 1)) + 90f) < 0.01f, "down is -90");

        // map name formatting
        check(HudMath.formatMapName("level-1.properties").equals("Level 1"), "level-1 title");
        check(HudMath.formatMapName("small_maze").equals("Small Maze"), "underscore title");

        // high score sorting and top-5 limit
        HighScores scores = new HighScores();
        scores.addScore(300);
        scores.addScore(900);
        scores.addScore(500);
        scores.addScore(100);
        scores.addScore(700);
        scores.addScore(200);
        check(scores.getScores().size() == 5, "keeps top 5");
        check(scores.getScores().get(0) == 900, "highest score first");

        // demo world and pause state
        GameWorld world = MazeRunnerGame.createDemoWorld();
        check(world.getState() == GameState.RUNNING, "starts running");
        check(world.getMap().findNearestExit(world.getPlayer().getPosition()) != null, "has exit");
        world.pause();
        world.tick(1.0f);
        check(world.getState() == GameState.PAUSED && world.getElapsedSeconds() == 0f, "pause stops timer");

        // Cross-module integration checks added by Ali Hasanov
        List<String> validMaps = MapCatalog.listValidMapNames();
        check(validMaps.size() >= 4, "finds 4 stock maps");
        GameWorld loaded = MapCatalog.load(validMaps.get(0));
        check(loaded.getState() == GameState.RUNNING, "catalog map starts running");
        check(loaded.getMap().findNearestExit(loaded.getPlayer().getPosition()) != null, "catalog map has exit");

        // integration check with RenderFrame, RenderItem, and DamageEffects
        RenderFrame frame = new RenderFrame(loaded.getMap().getWidth(), loaded.getMap().getHeight(), 1f, 2f);
        frame.addObject(new RenderItem(RenderItem.Type.SPECIAL_OBSTACLE, 3f, 3f));
        check(frame.getObjects().size() == 1, "frame stores render item");
        check(frame.getObjects().get(0).getType() == RenderItem.Type.SPECIAL_OBSTACLE, "item keeps type");

        DamageEffects effects = new DamageEffects();
        check(!effects.isFlashing(), "starts idle");
        effects.start(2f, 3f);
        check(effects.isFlashing(), "flashes after hit");
        effects.update(0.30f);
        check(!effects.isFlashing(), "flash ends after timer");

        System.out.println("Screens self-test passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
