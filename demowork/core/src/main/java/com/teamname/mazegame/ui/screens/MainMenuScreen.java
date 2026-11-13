package com.teamname.mazegame.ui.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.teamname.mazegame.audio.AudioManager;
import com.teamname.mazegame.audio.MusicTrack;
import com.teamname.mazegame.audio.SoundId;
import com.teamname.mazegame.core.AppConfig;
import com.teamname.mazegame.core.BaseScreen;
import com.teamname.mazegame.core.ScreenManager;
import com.teamname.mazegame.ui.hud.UIAssetFactory;

/**
 * Main Menu Screen: Title, New Game, Load Map, and Exit.
 */
public class MainMenuScreen extends BaseScreen {

    public MainMenuScreen(ScreenManager screenManager) {
        super(screenManager);
        buildUI();
    }

    private void buildUI() {
        Skin skin = UIAssetFactory.getInstance().getSkin();

        Table root = new Table();
        root.setFillParent(true);
        root.center();

        Label title = new Label(AppConfig.GAME_TITLE, skin, "title");
        Label subtitle = new Label("--- A Subterranean 2D Maze Survival Adventure ---", skin, "cyan");

        TextButton btnNewGame = new TextButton("NEW GAME", skin);
        TextButton btnLoadMap = new TextButton("LOAD MAP", skin);
        TextButton btnExit = new TextButton("EXIT GAME", skin);

        Label footer = new Label("Version " + AppConfig.GAME_VERSION + " | Controls: WASD / Arrows to Move, ESC to Pause", skin, "default");

        btnNewGame.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playSound(SoundId.CLICK);
                screenManager.setScreen(new GameScreen(screenManager, Gdx.files.internal("maps/map_level1.properties")));
            }
        });

        btnLoadMap.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playSound(SoundId.CLICK);
                screenManager.setScreen(new MapSelectScreen(screenManager));
            }
        });

        btnExit.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playSound(SoundId.CLICK);
                Gdx.app.exit();
            }
        });

        root.add(title).padBottom(15).row();
        root.add(subtitle).padBottom(50).row();

        root.add(btnNewGame).width(340).height(54).padBottom(16).row();
        root.add(btnLoadMap).width(340).height(54).padBottom(16).row();
        root.add(btnExit).width(340).height(54).padBottom(45).row();

        root.add(footer).padTop(20);

        stage.addActor(root);
    }

    @Override
    public void show() {
        super.show();
        AudioManager.getInstance().playMusic(MusicTrack.MENU, true);
    }
}
