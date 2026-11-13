package com.teamname.mazegame.core;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;

/**
 * Manages screen lifecycles and transitions for the application.
 */
public class ScreenManager {
    private final Game game;
    private Screen currentScreen;

    public ScreenManager(Game game) {
        this.game = game;
    }

    public void setScreen(Screen newScreen) {
        if (Gdx.app == null) {
            // Non-GL environment or tests
            if (currentScreen != null) {
                currentScreen.hide();
                currentScreen.dispose();
            }
            currentScreen = newScreen;
            game.setScreen(currentScreen);
            return;
        }

        // Post to the render thread to ensure safe transition after input event dispatch
        Gdx.app.postRunnable(() -> {
            Screen oldScreen = currentScreen;
            currentScreen = newScreen;
            game.setScreen(currentScreen);
            if (oldScreen != null) {
                oldScreen.dispose();
            }
        });
    }

    public Screen getCurrentScreen() {
        return currentScreen;
    }
}
