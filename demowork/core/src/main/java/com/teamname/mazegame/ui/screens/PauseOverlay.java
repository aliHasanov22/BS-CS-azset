package com.teamname.mazegame.ui.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.teamname.mazegame.audio.AudioManager;
import com.teamname.mazegame.audio.SoundId;
import com.teamname.mazegame.core.AppConfig;
import com.teamname.mazegame.ui.hud.UIAssetFactory;

/**
 * Semi-transparent pause modal overlay with options to Resume, Restart, or return to Menu.
 */
public class PauseOverlay implements Disposable {
    private final Stage stage;

    public PauseOverlay(Runnable onResume, Runnable onRestart, Runnable onMainMenu) {
        this.stage = new Stage(new FitViewport(AppConfig.VIRTUAL_WIDTH, AppConfig.VIRTUAL_HEIGHT));
        Skin skin = UIAssetFactory.getInstance().getSkin();

        Table root = new Table();
        root.setFillParent(true);
        root.center();

        Table dialog = new Table();
        dialog.setBackground(skin.getDrawable("panel-bg"));
        dialog.pad(35, 50, 40, 50);

        Label title = new Label("GAME PAUSED", skin, "gold");

        TextButton btnResume = new TextButton("RESUME (ESC)", skin);
        TextButton btnRestart = new TextButton("RESTART LEVEL", skin);
        TextButton btnMenu = new TextButton("MAIN MENU", skin);
        TextButton btnExit = new TextButton("EXIT GAME", skin);

        btnResume.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playSound(SoundId.CLICK);
                if (onResume != null) onResume.run();
            }
        });

        btnRestart.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playSound(SoundId.CLICK);
                if (onRestart != null) onRestart.run();
            }
        });

        btnMenu.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playSound(SoundId.CLICK);
                if (onMainMenu != null) onMainMenu.run();
            }
        });

        btnExit.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playSound(SoundId.CLICK);
                Gdx.app.exit();
            }
        });

        dialog.add(title).padBottom(30).row();
        dialog.add(btnResume).width(280).height(48).padBottom(14).row();
        dialog.add(btnRestart).width(280).height(48).padBottom(14).row();
        dialog.add(btnMenu).width(280).height(48).padBottom(14).row();
        dialog.add(btnExit).width(280).height(48);

        root.add(dialog);
        stage.addActor(root);
    }

    public void render(float delta) {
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
