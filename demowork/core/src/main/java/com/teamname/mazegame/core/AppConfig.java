package com.teamname.mazegame.core;

import com.badlogic.gdx.graphics.Color;

/**
 * Global game constants and configuration parameters.
 */
public final class AppConfig {
    private AppConfig() {}

    public static final String GAME_TITLE = "Labyrinth of the Eclipse Relic";
    public static final String GAME_VERSION = "1.0.0";

    // Viewport dimensions
    public static final float VIRTUAL_WIDTH = 1280.0f;
    public static final float VIRTUAL_HEIGHT = 720.0f;

    // Tile world scale (in pixels)
    public static final float TILE_SIZE = 48.0f;

    // Player gameplay tuning
    public static final float PLAYER_SPEED = 180.0f;
    public static final float PLAYER_HITBOX_SIZE = 34.0f;
    public static final float DAMAGE_DEBOUNCE_TIME = 1.2f;
    public static final int STARTING_LIVES = 3;

    // Hazard tuning
    public static final float ENEMY_SPEED = 95.0f;
    public static final float ENEMY_HITBOX_SIZE = 36.0f;
    public static final float TRAP_DORMANT_TIME = 2.0f;
    public static final float TRAP_ARMING_TIME = 0.6f;
    public static final float TRAP_ACTIVE_TIME = 1.4f;

    public static final float BARRIER_PERMEABLE_TIME = 2.0f;
    public static final float BARRIER_WARNING_TIME = 0.8f;
    public static final float BARRIER_LETHAL_TIME = 1.5f;

    // Visual Palette Colors
    public static final Color COLOR_VOID = new Color(0.05f, 0.07f, 0.09f, 1.0f);
    public static final Color COLOR_WALL = new Color(0.12f, 0.15f, 0.20f, 1.0f);
    public static final Color COLOR_FLOOR = new Color(0.17f, 0.20f, 0.27f, 1.0f);
    public static final Color COLOR_FLOOR_ALT = new Color(0.19f, 0.23f, 0.30f, 1.0f);
    public static final Color COLOR_PLAYER = new Color(0.95f, 0.61f, 0.07f, 1.0f);
    public static final Color COLOR_KEY = new Color(1.0f, 0.84f, 0.0f, 1.0f);
    public static final Color COLOR_PORTAL_LOCKED = new Color(0.9f, 0.2f, 0.2f, 1.0f);
    public static final Color COLOR_PORTAL_OPEN = new Color(0.0f, 0.9f, 1.0f, 1.0f);
    public static final Color COLOR_ENEMY = new Color(0.85f, 0.15f, 0.25f, 1.0f);
    public static final Color COLOR_TRAP_DORMANT = new Color(0.25f, 0.28f, 0.35f, 1.0f);
    public static final Color COLOR_TRAP_ACTIVE = new Color(0.9f, 0.3f, 0.2f, 1.0f);
    public static final Color COLOR_BARRIER_COLD = new Color(0.2f, 0.5f, 0.9f, 0.35f);
    public static final Color COLOR_BARRIER_HOT = new Color(0.6f, 0.2f, 0.9f, 0.95f);
}
