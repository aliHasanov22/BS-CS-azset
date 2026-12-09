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
import com.mazerunner.hud.HudMath;

/**
 * Victory and Game Over screen showing final score, elapsed time, and menu buttons.
 *
 * @author Elmar Memmedzade
 */
public class EndScreen extends ScreenAdapter {

    private final MazeRunnerGame game;
    private final Stage stage;

    /**
     * Creates the end screen for victory or game over.
     *
     * @param game main game instance
     * @param won true if the player won, false on game over
     * @param score final score
     * @param seconds total play time in seconds
     */
    public EndScreen(MazeRunnerGame game, boolean won, int score, float seconds) {
        this.game = game;
        this.stage = new Stage(new ExtendViewport(800, 480), game.getBatch());
        Skin skin = game.getSkin();

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label title = new Label(won ? "Victory!" : "Game Over", skin, "subtitle");
        title.setFontScale(1.6f);
        title.setColor(won ? Color.GREEN : Color.SCARLET);
        table.add(title).padBottom(24).row();

        table.add(new Label("Score: " + score, skin)).padBottom(8).row();
        table.add(new Label("Time: " + HudMath.formatTime(seconds), skin)).padBottom(28).row();

        TextButton retryBtn = new TextButton("Play Again", skin);
        retryBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.restartGame();
            }
        });
        table.add(retryBtn).width(260).height(48).padBottom(12).row();

        TextButton menuBtn = new TextButton("Return to Menu", skin);
        menuBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.showMenu();
            }
        });
        table.add(menuBtn).width(260).height(48);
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

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            game.showMenu();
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
