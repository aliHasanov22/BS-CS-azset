package com.teamname.mazegame.ui.screens;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.teamname.mazegame.audio.AudioManager;
import com.teamname.mazegame.audio.MusicTrack;
import com.teamname.mazegame.audio.SoundId;
import com.teamname.mazegame.core.BaseScreen;
import com.teamname.mazegame.core.ScreenManager;
import com.teamname.mazegame.model.world.GameState;
import com.teamname.mazegame.ui.hud.UIAssetFactory;

/**
 * Victory Screen displaying final score, completion stats, and restart options.
 */
public class VictoryScreen extends BaseScreen {
    private final FileHandle currentMapFile;
    private final GameState finalState;

    public VictoryScreen(ScreenManager screenManager, FileHandle currentMapFile, GameState finalState) {
        super(screenManager);
        this.currentMapFile = currentMapFile;
        this.finalState = finalState;
        buildUI();
    }

    private void buildUI() {
        Skin skin = UIAssetFactory.getInstance().getSkin();

        Table root = new Table();
        root.setFillParent(true);
        root.center();

        Label title = new Label("*** VICTORY ACHIEVED ***", skin, "title");
        Label subtitle = new Label("You unlocked the Portal of Dawn and escaped the Catacomb!", skin, "cyan");

        Table statsPanel = new Table();
        statsPanel.setBackground(skin.getDrawable("panel-bg"));
        statsPanel.pad(25, 40, 25, 40);

        int totalSecs = (int) finalState.getElapsedTime();
        int minutes = totalSecs / 60;
        int seconds = totalSecs % 60;

        statsPanel.add(new Label("EXPEDITION REPORT", skin, "gold")).colspan(2).padBottom(15).row();
        statsPanel.add(new Label("Time Taken:", skin)).left().padRight(40);
        statsPanel.add(new Label(String.format("%02d:%02d", minutes, seconds), skin, "cyan")).right().row();

        statsPanel.add(new Label("Lives Remaining:", skin)).left().padRight(40);
        statsPanel.add(new Label(finalState.getLives() + " / 3", skin, "red")).right().row();

        statsPanel.add(new Label("Damage Instances:", skin)).left().padRight(40);
        statsPanel.add(new Label(String.valueOf(finalState.getDamageCount()), skin)).right().row();

        statsPanel.add(new Label("FINAL SCORE:", skin, "gold")).left().padTop(10).padRight(40);
        statsPanel.add(new Label(String.format("%05d", finalState.getScore()), skin, "gold")).right().padTop(10).row();

        Table btnTable = new Table();
        TextButton btnPlayAgain = new TextButton("PLAY AGAIN", skin);
        TextButton btnMenu = new TextButton("MAIN MENU", skin);

        btnPlayAgain.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playSound(SoundId.CLICK);
                screenManager.setScreen(new GameScreen(screenManager, currentMapFile));
            }
        });

        btnMenu.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playSound(SoundId.CLICK);
                screenManager.setScreen(new MainMenuScreen(screenManager));
            }
        });

        btnTable.add(btnPlayAgain).width(200).height(50).padRight(20);
        btnTable.add(btnMenu).width(200).height(50);

        root.add(title).padBottom(10).row();
        root.add(subtitle).padBottom(30).row();
        root.add(statsPanel).padBottom(35).row();
        root.add(btnTable);

        stage.addActor(root);
    }

    @Override
    public void show() {
        super.show();
        AudioManager.getInstance().playMusic(MusicTrack.VICTORY, false);
    }
}
