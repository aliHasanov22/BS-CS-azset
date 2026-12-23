package com.mazerunner.screens;

import java.util.List;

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
import com.mazerunner.data.Achievement;

/**
 * Screen showing the top 5 saved high scores and the player's achievements
 * with Unlocked or Locked status.
 *
 * @author Elmar Memmedzade
 * @author Maryamkhanim Babayeva
 */
public class HighScoreScreen extends ScreenAdapter {

    private final MazeRunnerGame game;
    private final Stage stage;

    /**
     * Creates the high score and achievements screen.
     *
     * @param game main game instance
     */
    public HighScoreScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ExtendViewport(800, 480), game.getBatch());
        Skin skin = game.getSkin();

        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);

        Table scoresBox = new Table();
        Label scoresTitle = new Label("High Scores", skin, "subtitle");
        scoresTitle.setFontScale(1.3f);
        scoresBox.add(scoresTitle).left().padBottom(14).row();

        List<Integer> scores = game.getHighScores().getScores();
        if (scores.isEmpty()) {
            scoresBox.add(new Label("No scores recorded yet.", skin)).left().padBottom(8).row();
        } else {
            for (int i = 0; i < scores.size(); i++) {
                scoresBox.add(new Label((i + 1) + ".  " + scores.get(i) + " pts", skin))
                        .left().padBottom(8).row();
            }
        }

        Table achieveBox = new Table();
        Label achieveTitle = new Label("Achievements", skin, "subtitle");
        achieveTitle.setFontScale(1.3f);
        achieveBox.add(achieveTitle).left().padBottom(14).row();

        List<Achievement> items = game.getAchievements().getAchievements();
        for (Achievement item : items) {
            String status = item.isUnlocked() ? "[Unlocked] " : "[Locked] ";
            Label row = new Label(status + item.getTitle(), skin);
            row.setColor(item.isUnlocked() ? Color.GOLD : Color.GRAY);
            achieveBox.add(row).left().padBottom(8).row();
        }

        Table columns = new Table();
        columns.add(scoresBox).top().padRight(40);
        columns.add(achieveBox).top();
        root.add(columns).padBottom(24).row();

        TextButton backBtn = new TextButton("Back", skin);
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.showMenu();
            }
        });
        root.add(backBtn).width(240).height(44);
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
        if (width <= 0 || height <= 0) {
            return;
        }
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
