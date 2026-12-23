package com.mazerunner.hud;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.mazerunner.core.GameWorld;
import com.mazerunner.entities.Exit;
import com.mazerunner.entities.Player;

/**
 * Draws the HUD overlay on top of the game: lives, key status,
 * arrow pointing to the nearest exit, score, timer, and achievement unlock banner.
 *
 * @author Elmar Memmedzade
 * @author Maryamkhanim Babayeva
 */
public class Hud implements Disposable {

    private final ScreenViewport viewport;
    private final Stage stage;
    private final Label livesLabel;
    private final Label keyLabel;
    private final Label scoreLabel;
    private final Label timeLabel;
    private final Label bannerLabel;
    private final Image arrowImage;
    private final Texture arrowTexture;
    private float bannerTimer;

    /**
     * Creates the HUD stage and top bar widgets.
     *
     * @param batch shared sprite batch
     * @param skin UI skin for fonts and panels
     */
    public Hud(SpriteBatch batch, Skin skin) {
        viewport = new ScreenViewport();
        stage = new Stage(viewport, batch);

        livesLabel = new Label("Lives: 3", skin);
        keyLabel = new Label("Key: Missing", skin);
        scoreLabel = new Label("Score: 0", skin);
        timeLabel = new Label("Time: 00:00", skin);
        bannerLabel = new Label("", skin);
        bannerLabel.setColor(Color.GOLD);
        bannerLabel.setVisible(false);

        arrowTexture = makeArrowTexture();
        arrowImage = new Image(arrowTexture);
        arrowImage.setColor(Color.YELLOW);

        Drawable bg = skin.newDrawable("white", new Color(0f, 0f, 0f, 0.6f));

        Table leftBox = new Table();
        leftBox.setBackground(bg);
        leftBox.pad(8, 12, 8, 12);
        leftBox.add(livesLabel).left().row();
        leftBox.add(keyLabel).left().padTop(4);

        Table centerBox = new Table();
        centerBox.setBackground(bg);
        centerBox.pad(6, 12, 6, 12);
        centerBox.add(arrowImage).size(28).row();
        centerBox.add(new Label("EXIT", skin)).padTop(2);

        Table rightBox = new Table();
        rightBox.setBackground(bg);
        rightBox.pad(8, 12, 8, 12);
        rightBox.add(scoreLabel).right().row();
        rightBox.add(timeLabel).right().padTop(4);

        Table root = new Table();
        root.setFillParent(true);
        root.top().pad(10);
        root.add(leftBox).expandX().left().top();
        root.add(centerBox).top();
        root.add(rightBox).expandX().right().top().row();
        root.add(bannerLabel).colspan(3).center().padTop(8);
        stage.addActor(root);
    }

    /**
     * Updates all HUD labels and rotates the exit arrow from the current GameWorld.
     *
     * @param world active game world
     */
    public void update(GameWorld world) {
        Player player = world.getPlayer();
        livesLabel.setText("Lives: " + player.getLives() + " / " + Player.MAX_LIVES);
        livesLabel.setColor(player.getLives() <= 1 ? Color.SCARLET : Color.WHITE);

        if (player.hasKey()) {
            keyLabel.setText("Key: Collected");
            keyLabel.setColor(Color.GOLD);
        } else {
            keyLabel.setText("Key: Missing");
            keyLabel.setColor(Color.LIGHT_GRAY);
        }

        scoreLabel.setText("Score: " + world.getScore());
        timeLabel.setText("Time: " + HudMath.formatTime(world.getElapsedSeconds()));

        Exit exit = world.getMap().findNearestExit(player.getPosition());
        if (exit != null) {
            arrowImage.setVisible(true);
            arrowImage.setOrigin(Align.center);
            arrowImage.setRotation(HudMath.angleBetween(player.getPosition(), exit.getPosition()));
        } else {
            arrowImage.setVisible(false);
        }
    }

    /**
     * Shows a short banner message (such as an unlocked achievement) for 3 seconds.
     *
     * @param text message to display
     */
    public void showBanner(String text) {
        bannerLabel.setText(text);
        bannerLabel.setVisible(true);
        bannerTimer = 3.0f;
    }

    /**
     * Draws the HUD stage using its own screen viewport so maze zoom does not affect it.
     */
    public void draw() {
        if (bannerTimer > 0f) {
            bannerTimer -= Gdx.graphics.getDeltaTime();
            if (bannerTimer <= 0f) {
                bannerLabel.setVisible(false);
            }
        }
        viewport.apply();
        stage.act();
        stage.draw();
    }

    /**
     * Updates the HUD viewport when the window size changes.
     *
     * @param width new window width in pixels
     * @param height new window height in pixels
     */
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        // scale slightly on large windows so text stays easy to read
        float scale = height < 540 ? 1.0f : Math.min(2.0f, height / 640f);
        viewport.setUnitsPerPixel(1f / scale);
        viewport.update(width, height, true);
    }

    private static Texture makeArrowTexture() {
        Pixmap pixmap = new Pixmap(32, 32, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fillTriangle(4, 6, 4, 26, 28, 16);
        Texture tex = new Texture(pixmap);
        pixmap.dispose();
        return tex;
    }

    @Override
    public void dispose() {
        stage.dispose();
        arrowTexture.dispose();
    }
}
