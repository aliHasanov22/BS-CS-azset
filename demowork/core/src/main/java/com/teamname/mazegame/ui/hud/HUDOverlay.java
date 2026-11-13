package com.teamname.mazegame.ui.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.teamname.mazegame.core.AppConfig;
import com.teamname.mazegame.model.world.GameState;

/**
 * Top-pinned HUD displaying lives, score, key status, elapsed time, and pause button.
 */
public class HUDOverlay implements Disposable {
    private final Stage stage;
    private final GameState gameState;

    private final Label livesLabel;
    private final Label scoreLabel;
    private final Label keyLabel;
    private final Label timeLabel;
    private final TextButton pauseButton;

    public HUDOverlay(GameState gameState, Runnable onPauseClicked) {
        this.gameState = gameState;
        this.stage = new Stage(new FitViewport(AppConfig.VIRTUAL_WIDTH, AppConfig.VIRTUAL_HEIGHT));
        Skin skin = UIAssetFactory.getInstance().getSkin();

        Table rootTable = new Table();
        rootTable.top();
        rootTable.setFillParent(true);

        Table hudBar = new Table();
        hudBar.setBackground(UIAssetFactory.createColorDrawable(1, 1, new Color(0.06f, 0.08f, 0.12f, 0.88f)));
        hudBar.pad(10, 20, 10, 20);

        livesLabel = new Label("LIVES: 3", skin, "red");
        scoreLabel = new Label("SCORE: 00000", skin, "gold");
        keyLabel = new Label("KEY: [LOCKED]", skin, "default");
        timeLabel = new Label("TIME: 00:00", skin, "cyan");

        pauseButton = new TextButton("PAUSE (ESC)", skin);
        pauseButton.addListener(new ClickListener() {
            @Override
            public void clicked(com.badlogic.gdx.scenes.scene2d.InputEvent event, float x, float y) {
                if (onPauseClicked != null) {
                    onPauseClicked.run();
                }
            }
        });

        hudBar.add(livesLabel).left().padRight(40);
        hudBar.add(scoreLabel).center().expandX();
        hudBar.add(keyLabel).center().padRight(40);
        hudBar.add(timeLabel).center().padRight(40);
        hudBar.add(pauseButton).right().width(130).height(36);

        rootTable.add(hudBar).expandX().fillX();
        stage.addActor(rootTable);
    }

    public void update() {
        // Update Lives (render visual heart icons)
        int lives = gameState.getLives();
        StringBuilder hearts = new StringBuilder("LIVES: ");
        for (int i = 0; i < lives; i++) {
            hearts.append("<3 ");
        }
        for (int i = lives; i < AppConfig.STARTING_LIVES; i++) {
            hearts.append(" . ");
        }
        livesLabel.setText(hearts.toString().trim());

        // Update Score
        scoreLabel.setText(String.format("SCORE: %05d", gameState.getScore()));

        // Update Key Status
        if (gameState.hasKey()) {
            keyLabel.setText("KEY: [UNLOCKED!]");
            keyLabel.setColor(AppConfig.COLOR_KEY);
        } else {
            keyLabel.setText("KEY: [LOCKED]");
            keyLabel.setColor(Color.LIGHT_GRAY);
        }

        // Update Elapsed Time (MM:SS)
        int totalSecs = (int) gameState.getElapsedTime();
        int minutes = totalSecs / 60;
        int seconds = totalSecs % 60;
        timeLabel.setText(String.format("TIME: %02d:%02d", minutes, seconds));
    }

    public void render(float delta) {
        update();
        stage.act(delta);
        stage.draw();
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public Stage getStage() {
        return stage;
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
