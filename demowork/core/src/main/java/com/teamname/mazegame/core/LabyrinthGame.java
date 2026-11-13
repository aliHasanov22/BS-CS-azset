package com.teamname.mazegame.core;

import com.badlogic.gdx.Game;
import com.teamname.mazegame.audio.AudioManager;
import com.teamname.mazegame.audio.MusicTrack;
import com.teamname.mazegame.ui.hud.UIAssetFactory;
import com.teamname.mazegame.ui.screens.MainMenuScreen;

/**
 * Top-level LibGDX Game ApplicationListener entry point.
 */
public class LabyrinthGame extends Game {
    private ScreenManager screenManager;

    @Override
    public void create() {
        // Initialize global factories and managers
        UIAssetFactory.getInstance();
        AudioManager.getInstance().playMusic(MusicTrack.MENU, true);

        screenManager = new ScreenManager(this);
        screenManager.setScreen(new MainMenuScreen(screenManager));
    }

    @Override
    public void dispose() {
        if (screenManager != null && screenManager.getCurrentScreen() != null) {
            screenManager.getCurrentScreen().dispose();
        }
        UIAssetFactory.getInstance().dispose();
        AudioManager.getInstance().dispose();
        super.dispose();
    }

    public ScreenManager getScreenManager() {
        return screenManager;
    }
}
