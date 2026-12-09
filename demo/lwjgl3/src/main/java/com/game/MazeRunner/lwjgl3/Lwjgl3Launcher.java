package com.game.MazeRunner.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.mazerunner.MazeRunnerGame;

/**
 * Desktop launcher that opens the MazeRunnerGame window.
 *
 * @author Elmar Memmedzade
 */
public class Lwjgl3Launcher {

    /**
     * Creates a launcher instance.
     */
    public Lwjgl3Launcher() {
    }

    /**
     * Starts the desktop LWJGL3 game window.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        if (StartupHelper.startNewJvmIfRequired()) {
            return;
        }
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Maze Runner");
        config.useVsync(true);
        config.setForegroundFPS(Lwjgl3ApplicationConfiguration.getDisplayMode().refreshRate + 1);
        config.setWindowedMode(960, 640);
        config.setResizable(true);
        config.setWindowIcon("libgdx128.png", "libgdx64.png", "libgdx32.png", "libgdx16.png");
        new Lwjgl3Application(new MazeRunnerGame(), config);
    }
}
