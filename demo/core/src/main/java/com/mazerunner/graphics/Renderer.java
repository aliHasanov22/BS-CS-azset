package com.mazerunner.graphics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * Draws a RenderFrame with sprites, camera follow, zoom limits, and damage effects.
 * Asmar Yariyeva wrote the sprite renderer, FitViewport camera follow, zoom limits,
 * and damage effects; Ali Hasanov added viewport.apply() in render() so the maze
 * viewport resets after HUD drawing.
 *
 * @author Asmar Yariyeva
 * @author Ali Hasanov
 */
public class Renderer implements Disposable {

    private static final float WORLD_WIDTH = 16f;
    private static final float WORLD_HEIGHT = 9f;
    private static final float MIN_ZOOM = 0.5f;
    private static final float MAX_ZOOM = 2f;
    private static final float ZOOM_STEP = 0.1f;

    private final GameAssets assets;
    private final SpriteBatch batch;
    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final DamageEffects damageEffects;

    /**
     * Creates the maze renderer with its camera, FitViewport, and sprite batch.
     *
     * @param assets loaded texture assets
     */
    public Renderer(GameAssets assets) {
        if (assets == null) {
            throw new IllegalArgumentException("GameAssets cannot be null.");
        }
        this.assets = assets;
        this.batch = new SpriteBatch();
        this.shapeRenderer = new ShapeRenderer();
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(WORLD_WIDTH, WORLD_HEIGHT, camera);
        this.damageEffects = new DamageEffects();
        this.camera.zoom = 1f;
        this.viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
    }

    /**
     * Draws the floor, visible maze objects, player sprite, and active damage particles.
     *
     * @param frame current frame snapshot to draw
     * @param delta elapsed frame time in seconds
     */
    public void render(RenderFrame frame, float delta) {
        if (frame == null) {
            return;
        }

        damageEffects.update(delta);

        // Added by Ali Hasanov during HUD integration so FitViewport resets each frame
        viewport.apply();
        camera.position.set(
                frame.getPlayerX() + 0.5f + damageEffects.getShakeOffsetX(),
                frame.getPlayerY() + 0.5f + damageEffects.getShakeOffsetY(),
                0f
        );
        camera.update();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        for (int y = 0; y < frame.getMapHeight(); y++) {
            for (int x = 0; x < frame.getMapWidth(); x++) {
                batch.draw(assets.getFloorTexture(), x, y, 1f, 1f);
            }
        }

        for (RenderItem item : frame.getObjects()) {
            batch.draw(assets.getTexture(item.getType()), item.getX(), item.getY(), 1f, 1f);
        }

        if (damageEffects.isFlashing()) {
            batch.setColor(1f, 0.35f, 0.35f, 1f);
        } else {
            batch.setColor(Color.WHITE);
        }
        batch.draw(assets.getPlayerTexture(), frame.getPlayerX(), frame.getPlayerY(), 1f, 1f);
        batch.setColor(Color.WHITE);
        batch.end();

        damageEffects.render(shapeRenderer, camera.combined);
    }

    /**
     * Updates the maze viewport when the desktop window is resized.
     *
     * @param width new window width in pixels
     * @param height new window height in pixels
     */
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        viewport.update(width, height, true);
    }

    /**
     * Sets camera zoom clamped between 0.5 and 2.0.
     *
     * @param zoom desired zoom level
     */
    public void setZoom(float zoom) {
        camera.zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom));
    }

    /**
     * Zooms the camera in by one step.
     */
    public void zoomIn() {
        setZoom(camera.zoom - ZOOM_STEP);
    }

    /**
     * Zooms the camera out by one step.
     */
    public void zoomOut() {
        setZoom(camera.zoom + ZOOM_STEP);
    }

    /**
     * Returns the current camera zoom factor.
     *
     * @return current zoom
     */
    public float getZoom() {
        return camera.zoom;
    }

    /**
     * Starts the hit flash, shake, and particle effect at the player's position.
     *
     * @param playerX player x coordinate
     * @param playerY player y coordinate
     */
    public void showDamageEffect(float playerX, float playerY) {
        damageEffects.start(playerX, playerY);
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapeRenderer.dispose();
    }
}
