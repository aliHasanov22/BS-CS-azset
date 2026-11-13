package com.teamname.mazegame.controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.teamname.mazegame.model.entity.Player;

/**
 * Maps keyboard inputs (WASD / Arrows) to player movement velocity.
 */
public class PlayerInputController {
    private final Player player;

    public PlayerInputController(Player player) {
        this.player = player;
    }

    public void processInput() {
        if (player == null || !player.isActive()) return;

        float moveX = 0.0f;
        float moveY = 0.0f;

        if (Gdx.input.isKeyPressed(Keys.A) || Gdx.input.isKeyPressed(Keys.LEFT)) {
            moveX -= 1.0f;
        }
        if (Gdx.input.isKeyPressed(Keys.D) || Gdx.input.isKeyPressed(Keys.RIGHT)) {
            moveX += 1.0f;
        }
        if (Gdx.input.isKeyPressed(Keys.W) || Gdx.input.isKeyPressed(Keys.UP)) {
            moveY += 1.0f;
        }
        if (Gdx.input.isKeyPressed(Keys.S) || Gdx.input.isKeyPressed(Keys.DOWN)) {
            moveY -= 1.0f;
        }

        // Normalize diagonal movement vector so diagonal isn't faster
        if (moveX != 0.0f && moveY != 0.0f) {
            float invSqrt = 0.70710678f;
            moveX *= invSqrt;
            moveY *= invSqrt;
        }

        float speed = player.getMoveSpeed();
        player.setVelocity(moveX * speed, moveY * speed);
    }
}
