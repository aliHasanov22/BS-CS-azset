package com.mazerunner.graphics;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Manages short visual feedback after damage: player flash, camera shake, and particles.
 *
 * @author Asmar Yariyeva
 */
public class DamageEffects {

    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();
    private float flashTime = 0f;
    private float shakeTime = 0f;

    /**
     * Creates an idle damage effect controller.
     */
    public DamageEffects() {
    }

    /**
     * Starts a short flash, camera shake, and burst of particles at the hit tile.
     *
     * @param x hit tile x coordinate
     * @param y hit tile y coordinate
     */
    public void start(float x, float y) {
        flashTime = 0.25f;
        shakeTime = 0.18f;
        particles.clear();

        for (int i = 0; i < 8; i++) {
            float angle = i * 45f;
            float speed = 1.2f + random.nextFloat();
            float vx = (float) Math.cos(Math.toRadians(angle)) * speed;
            float vy = (float) Math.sin(Math.toRadians(angle)) * speed;
            particles.add(new Particle(x + 0.5f, y + 0.5f, vx, vy));
        }
    }

    /**
     * Advances flash, shake, and particle timers by delta seconds.
     *
     * @param delta elapsed frame time in seconds
     */
    public void update(float delta) {
        flashTime = Math.max(0f, flashTime - delta);
        shakeTime = Math.max(0f, shakeTime - delta);

        for (int i = particles.size() - 1; i >= 0; i--) {
            Particle p = particles.get(i);
            p.x += p.vx * delta;
            p.y += p.vy * delta;
            p.life -= delta;
            if (p.life <= 0f) {
                particles.remove(i);
            }
        }
    }

    /**
     * Checks whether the red player hit flash is currently active.
     *
     * @return true while flashing
     */
    public boolean isFlashing() {
        return flashTime > 0f;
    }

    /**
     * Returns a small horizontal camera shake offset while shaking.
     *
     * @return x offset in tile units
     */
    public float getShakeOffsetX() {
        return shakeTime > 0f ? (random.nextFloat() - 0.5f) * 0.18f : 0f;
    }

    /**
     * Returns a small vertical camera shake offset while shaking.
     *
     * @return y offset in tile units
     */
    public float getShakeOffsetY() {
        return shakeTime > 0f ? (random.nextFloat() - 0.5f) * 0.18f : 0f;
    }

    /**
     * Draws active hit particles using the given shape renderer and camera matrix.
     *
     * @param shapeRenderer shape renderer used for particle circles
     * @param cameraMatrix combined camera projection matrix
     */
    public void render(ShapeRenderer shapeRenderer, Matrix4 cameraMatrix) {
        if (particles.isEmpty()) {
            return;
        }

        shapeRenderer.setProjectionMatrix(cameraMatrix);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(1f, 0.55f, 0.15f, 1f);
        for (Particle p : particles) {
            shapeRenderer.circle(p.x, p.y, 0.07f);
        }
        shapeRenderer.end();
    }

    private static class Particle {
        float x;
        float y;
        final float vx;
        final float vy;
        float life = 0.35f;

        Particle(float x, float y, float vx, float vy) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
        }
    }
}
