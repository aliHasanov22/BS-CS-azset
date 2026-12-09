package com.mazerunner.graphics;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.utils.Disposable;

import java.util.HashMap;
import java.util.Map;

/**
 * Loads and disposes all maze sprite textures once per game run.
 *
 * @author Asmar Yariyeva
 */
public class GameAssets implements Disposable {

    private final Map<RenderItem.Type, Texture> objectTextures = new HashMap<>();
    private final Texture floorTexture;
    private final Texture playerTexture;

    /**
     * Loads all sprite PNG textures from assets/graphics.
     */
    public GameAssets() {
        floorTexture = loadTexture("graphics/floor.png");
        playerTexture = loadTexture("graphics/player.png");

        objectTextures.put(RenderItem.Type.WALL, loadTexture("graphics/wall.png"));
        objectTextures.put(RenderItem.Type.ENTRY, loadTexture("graphics/entry.png"));
        objectTextures.put(RenderItem.Type.LOCKED_EXIT, loadTexture("graphics/locked_exit.png"));
        objectTextures.put(RenderItem.Type.OPEN_EXIT, loadTexture("graphics/open_exit.png"));
        objectTextures.put(RenderItem.Type.TRAP, loadTexture("graphics/trap.png"));
        objectTextures.put(RenderItem.Type.ENEMY, loadTexture("graphics/enemy.png"));
        objectTextures.put(RenderItem.Type.SPECIAL_OBSTACLE, loadTexture("graphics/special_obstacle.png"));
        objectTextures.put(RenderItem.Type.KEY, loadTexture("graphics/key.png"));
        objectTextures.put(RenderItem.Type.EXTRA_LIFE, loadTexture("graphics/extra_life.png"));
        objectTextures.put(RenderItem.Type.SPEED_POWER_UP, loadTexture("graphics/speed_power_up.png"));
    }

    private Texture loadTexture(String path) {
        Texture texture = new Texture(Gdx.files.internal(path));
        texture.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
        return texture;
    }

    /**
     * Returns the floor tile texture.
     *
     * @return floor texture
     */
    public Texture getFloorTexture() {
        return floorTexture;
    }

    /**
     * Returns the player character texture.
     *
     * @return player texture
     */
    public Texture getPlayerTexture() {
        return playerTexture;
    }

    /**
     * Returns the texture registered for the given object type.
     *
     * @param type render item type
     * @return matching sprite texture
     */
    public Texture getTexture(RenderItem.Type type) {
        Texture texture = objectTextures.get(type);
        if (texture == null) {
            throw new IllegalArgumentException("Missing texture for type: " + type);
        }
        return texture;
    }

    @Override
    public void dispose() {
        floorTexture.dispose();
        playerTexture.dispose();
        for (Texture texture : objectTextures.values()) {
            texture.dispose();
        }
    }
}
