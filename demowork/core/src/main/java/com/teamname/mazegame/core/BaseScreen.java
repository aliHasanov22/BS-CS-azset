package com.teamname.mazegame.core;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * Base abstract screen implementing LibGDX Screen with FitViewport and Scene2D Stage.
 */
public abstract class BaseScreen implements Screen {
    protected final ScreenManager screenManager;
    protected final Viewport viewport;
    protected final Stage stage;

    public BaseScreen(ScreenManager screenManager) {
        this.screenManager = screenManager;
        this.viewport = new FitViewport(AppConfig.VIRTUAL_WIDTH, AppConfig.VIRTUAL_HEIGHT);
        this.stage = new Stage(viewport);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(AppConfig.COLOR_VOID.r, AppConfig.COLOR_VOID.g, AppConfig.COLOR_VOID.b, 1.0f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
    }

    public Stage getStage() {
        return stage;
    }
}
