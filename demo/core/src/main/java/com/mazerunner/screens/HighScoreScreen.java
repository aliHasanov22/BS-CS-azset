package com.mazerunner.screens;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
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

/**
 * Leaderboard screen showing the top 5 saved high scores.
 *
 * @author Elmar Memmedzade
 */
public class HighScoreScreen extends ScreenAdapter {

    private final MazeRunnerGame game;
    private final Stage stage;

    /**
     * Creates the high score leaderboard screen.
     *
     * @param game main game instance
     */
    public HighScoreScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ExtendViewport(800, 480), game.getBatch());
        Skin skin = game.getSkin();

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label title = new Label("High Scores", skin, "subtitle");
        title.setFontScale(1.5f);
        table.add(title).padBottom(24).row();

        List<Integer> scores = game.getHighScores().getScores();
        if (scores.isEmpty()) {
            table.add(new Label("No scores recorded yet.", skin)).padBottom(24).row();
        } else {
            for (int i = 0; i < scores.size(); i++) {
                table.add(new Label((i + 1) + ".  " + scores.get(i) + " pts", skin)).padBottom(8).row();
            }
            table.add().padBottom(16).row();
        }

        TextButton backBtn = new TextButton("Back", skin);
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.showMenu();
            }
        });
        table.add(backBtn).width(240).height(46);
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

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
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
