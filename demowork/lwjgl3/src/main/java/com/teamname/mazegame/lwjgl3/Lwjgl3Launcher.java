package com.teamname.mazegame.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.teamname.mazegame.core.AppConfig;
import com.teamname.mazegame.core.LabyrinthGame;

/**
 * Desktop LWJGL3 platform launcher.
 */
public class Lwjgl3Launcher {
    public static void main(String[] args) {
        if (StartupHelper.startNewJvmIfRequired()) return; // Required for macOS support
        createApplication();
    }

    private static Lwjgl3Application createApplication() {
        return new Lwjgl3Application(new LabyrinthGame(), getDefaultConfiguration());
    }

    private static Lwjgl3ApplicationConfiguration getDefaultConfiguration() {
        Lwjgl3ApplicationConfiguration configuration = new Lwjgl3ApplicationConfiguration();
        configuration.setTitle(AppConfig.GAME_TITLE);
        configuration.useVsync(true);
        configuration.setForegroundFPS(Lwjgl3ApplicationConfiguration.getDisplayMode().refreshRate + 1);
        configuration.setWindowedMode((int) AppConfig.VIRTUAL_WIDTH, (int) AppConfig.VIRTUAL_HEIGHT);
        configuration.setWindowSizeLimits(854, 480, -1, -1);
        return configuration;
    }
}
