package com.teamname.mazegame.view;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.teamname.mazegame.core.AppConfig;
import com.teamname.mazegame.event.EventManager;
import com.teamname.mazegame.event.GameEvent;
import com.teamname.mazegame.event.GameEventListener;
import com.teamname.mazegame.event.GameEventType;

/**
 * Manages game juice: camera screenshake and red damage vignette flash.
 */
public class VisualEffectsManager implements GameEventListener {
    private float shakeTimer;
    private float shakeDuration;
    private float shakeMagnitude;
    private float currentShakeX;
    private float currentShakeY;

    private float flashTimer;
    private float flashDuration;
    private final Color flashColor = new Color(0.9f, 0.1f, 0.1f, 0.0f);

    public VisualEffectsManager() {
        EventManager.getInstance().subscribe(GameEventType.PLAYER_DAMAGED, this);
    }

    @Override
    public void onGameEvent(GameEvent event) {
        if (event.getType() == GameEventType.PLAYER_DAMAGED) {
            triggerShake(0.3f, 8.0f);
            triggerFlash(0.25f, 0.35f);
        }
    }

    public void triggerShake(float duration, float magnitude) {
        this.shakeDuration = duration;
        this.shakeTimer = duration;
        this.shakeMagnitude = magnitude;
    }

    public void triggerFlash(float duration, float maxAlpha) {
        this.flashDuration = duration;
        this.flashTimer = duration;
        this.flashColor.a = maxAlpha;
    }

    public void update(float delta) {
        if (shakeTimer > 0.0f) {
            shakeTimer -= delta;
            float damping = shakeTimer / shakeDuration;
            currentShakeX = MathUtils.random(-1.0f, 1.0f) * shakeMagnitude * damping;
            currentShakeY = MathUtils.random(-1.0f, 1.0f) * shakeMagnitude * damping;
        } else {
            currentShakeX = 0.0f;
            currentShakeY = 0.0f;
        }

        if (flashTimer > 0.0f) {
            flashTimer -= delta;
            float ratio = flashTimer / flashDuration;
            flashColor.a = 0.35f * ratio;
        } else {
            flashColor.a = 0.0f;
        }
    }

    public void renderOverlay(ShapeRenderer shapeRenderer) {
        if (flashColor.a > 0.01f) {
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(flashColor);
            shapeRenderer.rect(0, 0, AppConfig.VIRTUAL_WIDTH, AppConfig.VIRTUAL_HEIGHT);
            shapeRenderer.end();
        }
    }

    public float getShakeOffsetX() { return currentShakeX; }
    public float getShakeOffsetY() { return currentShakeY; }

    public void dispose() {
        EventManager.getInstance().unsubscribe(GameEventType.PLAYER_DAMAGED, this);
    }
}
