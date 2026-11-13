package com.teamname.mazegame.controller;

import com.teamname.mazegame.model.world.GameWorld;

/**
 * High-level coordinator of the simulation cycle:
 * polls input, updates world entities, executes collision resolution.
 */
public class GameController {
    private final GameWorld world;
    private final PlayerInputController inputController;
    private final CollisionEngine collisionEngine;

    public GameController(GameWorld world) {
        this.world = world;
        this.inputController = new PlayerInputController(world.getPlayer());
        this.collisionEngine = new CollisionEngine(world);
    }

    public void update(float delta) {
        // Clamp delta time to avoid tunneling during major frame hitches
        float clampedDelta = Math.min(delta, 0.0333f);

        if (!world.getState().isPaused() && !world.getState().isGameOver() && !world.getState().isVictory()) {
            inputController.processInput();
            world.update(clampedDelta);
            collisionEngine.update(clampedDelta);
        }
    }

    public GameWorld getWorld() {
        return world;
    }
}
