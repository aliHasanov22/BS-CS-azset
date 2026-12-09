package com.mazerunner.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.mazerunner.MazeRunnerGame;
import com.mazerunner.data.KeyBindings;

/**
 * Main menu and pause screen offering Continue, Save/Load Game, Load Map,
 * High Scores, and Exit.
 * <p>
 * Elmar Memmedzade wrote the Scene2D menu layout, pause status label, core buttons
 * (Continue, Load Map, High Scores, Exit), and Escape resume behavior.
 * Ali Hasanov added the Save Game / Load Saved Game buttons and KeyBindings pause key check.
 *
 * @author Elmar Memmedzade
 * @author Ali Hasanov
 */
public class MenuScreen extends ScreenAdapter {

    private final MazeRunnerGame game;
    private final Stage stage;

    /**
     * Creates the menu screen and builds its buttons.
     *
     * @param game main game instance
     */
    public MenuScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ExtendViewport(800, 480), game.getBatch());
        Skin skin = game.getSkin();

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label title = new Label("Maze Runner", skin, "subtitle");
        title.setFontScale(1.6f);
        table.add(title).padBottom(10).row();

        final Label statusLabel = new Label(game.hasActiveGame() ? "Game Paused" : "", skin);
        statusLabel.setColor(Color.LIGHT_GRAY);
        table.add(statusLabel).padBottom(18).row();

        TextButton continueBtn = new TextButton("Continue", skin);
        continueBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.continueGame();
            }
        });
        table.add(continueBtn).width(280).height(46).padBottom(10).row();

        // Save Game and Load Saved Game buttons added by Ali Hasanov for SaveManager integration
        if (game.hasActiveGame()) {
            TextButton saveBtn = new TextButton("Save Game", skin);
            saveBtn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (game.saveCurrentGame()) {
                        statusLabel.setText("Game Saved!");
                        statusLabel.setColor(Color.GREEN);
                    } else {
                        statusLabel.setText("Could not save game.");
                        statusLabel.setColor(Color.SCARLET);
                    }
                }
            });
            table.add(saveBtn).width(280).height(46).padBottom(10).row();
        }

        if (game.hasSavedGame()) {
            TextButton loadSaveBtn = new TextButton("Load Saved Game", skin);
            loadSaveBtn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (!game.loadSavedGame()) {
                        statusLabel.setText("Save file is invalid.");
                        statusLabel.setColor(Color.SCARLET);
                    }
                }
            });
            table.add(loadSaveBtn).width(280).height(46).padBottom(10).row();
        }

        TextButton loadBtn = new TextButton("Load Map", skin);
        loadBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.showMapSelect();
            }
        });
        table.add(loadBtn).width(280).height(46).padBottom(10).row();

        TextButton scoresBtn = new TextButton("High Scores", skin);
        scoresBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.showHighScores();
            }
        });
        table.add(scoresBtn).width(280).height(46).padBottom(10).row();

        TextButton exitBtn = new TextButton("Exit", skin);
        exitBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit();
            }
        });
        table.add(exitBtn).width(280).height(46).row();
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.08f, 0.08f, 0.11f, 1f);
        stage.getViewport().apply();
        stage.act(delta);
        stage.draw();

        int pauseKey = game.getKeyBindings().keyFor(KeyBindings.Action.PAUSE);
        if ((Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(pauseKey))
                && game.hasActiveGame()) {
            game.continueGame();
        }
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void hide() {
        if (Gdx.input.getInputProcessor() == stage) {
            Gdx.input.setInputProcessor(null);
        }
    }

    @Override
    public void dispose() {
        stage.dispose();
    }
}
