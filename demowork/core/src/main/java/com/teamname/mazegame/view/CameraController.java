package com.teamname.mazegame.view;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.teamname.mazegame.core.AppConfig;
import com.teamname.mazegame.model.entity.Player;
import com.teamname.mazegame.model.world.MazeGrid;

/**
 * Camera controller providing smooth lerped player tracking and world boundary clamping.
 */
public class CameraController {
    private final OrthographicCamera camera;
    private float targetX;
    private float targetY;
    private float lerpSpeed = 6.0f;

    public CameraController(OrthographicCamera camera) {
        this.camera = camera;
    }

    public void update(float delta, Player player, MazeGrid grid, float shakeOffsetX, float shakeOffsetY) {
        if (player == null || grid == null) return;

        targetX = player.getX();
        targetY = player.getY();

        // Smooth exponential lerp
        camera.position.x += (targetX - camera.position.x) * Math.min(1.0f, lerpSpeed * delta);
        camera.position.y += (targetY - camera.position.y) * Math.min(1.0f, lerpSpeed * delta);

        // Calculate world map boundaries
        float worldWidth = grid.getWidth() * AppConfig.TILE_SIZE;
        float worldHeight = grid.getHeight() * AppConfig.TILE_SIZE;

        float halfViewW = camera.viewportWidth * 0.5f;
        float halfViewH = camera.viewportHeight * 0.5f;

        // Clamp camera position so the viewport doesn't drift outside the dungeon walls
        if (worldWidth > camera.viewportWidth) {
            camera.position.x = MathUtils.clamp(camera.position.x, halfViewW, worldWidth - halfViewW);
        } else {
            camera.position.x = worldWidth * 0.5f;
        }

        if (worldHeight > camera.viewportHeight) {
            camera.position.y = MathUtils.clamp(camera.position.y, halfViewH, worldHeight - halfViewH);
        } else {
            camera.position.y = worldHeight * 0.5f;
        }

        // Apply screen shake offsets
        camera.position.x += shakeOffsetX;
        camera.position.y += shakeOffsetY;

        camera.update();
    }
}
