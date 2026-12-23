package com.game.MazeRunner.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3NativesLoader;
import com.mazerunner.MazeRunnerGame;
import org.lwjgl.glfw.GLFW;

/**
 * Desktop launcher that opens the MazeRunnerGame window.
 *
 * @author Elmar Memmedzade
 * @author Asmar Yariyeva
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
        // Prefer X11/XWayland on Linux Wayland sessions so GLFW fullscreen/windowed restore works reliably
        if (System.getenv("WAYLAND_DISPLAY") != null && System.getenv("DISPLAY") != null) {
            Lwjgl3NativesLoader.load();
            if (GLFW.glfwPlatformSupported(GLFW.GLFW_PLATFORM_X11)) {
                GLFW.glfwInitHint(GLFW.GLFW_PLATFORM, GLFW.GLFW_PLATFORM_X11);
            }
        }
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Maze Runner");
        config.useVsync(true);
        config.setForegroundFPS(Lwjgl3ApplicationConfiguration.getDisplayMode().refreshRate + 1);
        config.setWindowedMode(MazeRunnerGame.WINDOW_WIDTH, MazeRunnerGame.WINDOW_HEIGHT);
        config.setResizable(true);
        config.setWindowIcon("libgdx128.png", "libgdx64.png", "libgdx32.png", "libgdx16.png");
        new Lwjgl3Application(new MazeRunnerGame(), config);
    }
}
