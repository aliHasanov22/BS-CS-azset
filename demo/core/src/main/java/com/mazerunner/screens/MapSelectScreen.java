package com.mazerunner.screens;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.mazerunner.MazeRunnerGame;
import com.mazerunner.data.MapCatalog;
import com.mazerunner.data.MapInfo;
import com.mazerunner.hud.HudMath;

/**
 * Screen that lists all validated .properties map files in assets/maps
 * so the player can choose a level.
 * <p>
 * Elmar Memmedzade wrote the Scene2D scrollable map menu layout, map buttons,
 * and back navigation. Ali Hasanov replaced raw file listing with
 * {@code MapCatalog.listMaps()} validation filtering and the invalid-map notice.
 *
 * @author Elmar Memmedzade
 * @author Ali Hasanov
 */
public class MapSelectScreen extends ScreenAdapter {

    private final MazeRunnerGame game;
    private final Stage stage;

    /**
     * Creates the map selection screen using validated maps from MapCatalog.
     *
     * @param game main game instance
     */
    public MapSelectScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ExtendViewport(800, 480), game.getBatch());
        Skin skin = game.getSkin();

        Table root = new Table();
        root.setFillParent(true);
        stage.addActor(root);

        Label title = new Label("Select Map", skin, "subtitle");
        title.setFontScale(1.5f);
        root.add(title).padBottom(24).row();

        // MapCatalog validation scan integrated by Ali Hasanov
        List<MapInfo> scanned = MapCatalog.listMaps();
        List<String> validMaps = new ArrayList<>();
        int rejectedCount = 0;
        for (MapInfo info : scanned) {
            if (info.isValid()) {
                validMaps.add(info.getFileName());
            } else {
                rejectedCount++;
            }
        }

        Table listTable = new Table();
        if (validMaps.isEmpty()) {
            addMapButton(listTable, skin, "Demo Level", "demo");
        } else {
            for (String fileName : validMaps) {
                addMapButton(listTable, skin, HudMath.formatMapName(fileName), fileName);
            }
        }

        ScrollPane scroll = new ScrollPane(listTable);
        scroll.setFadeScrollBars(false);
        root.add(scroll).maxHeight(260).padBottom(12).row();

        if (rejectedCount > 0) {
            Label note = new Label("Skipped " + rejectedCount + " invalid map file(s).", skin);
            note.setColor(Color.LIGHT_GRAY);
            root.add(note).padBottom(12).row();
        }

        TextButton backBtn = new TextButton("Back", skin);
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.showMenu();
            }
        });
        root.add(backBtn).width(240).height(46);
    }

    private void addMapButton(Table table, Skin skin, String label, final String mapPath) {
        TextButton btn = new TextButton(label, skin);
        btn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.startGame(mapPath);
            }
        });
        table.add(btn).width(280).height(46).padBottom(10).row();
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
