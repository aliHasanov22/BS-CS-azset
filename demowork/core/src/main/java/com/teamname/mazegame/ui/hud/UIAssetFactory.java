package com.teamname.mazegame.ui.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Window.WindowStyle;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;

/**
 * Creates and initializes a procedural, resolution-independent Scene2D Skin.
 */
public class UIAssetFactory implements Disposable {
    private static UIAssetFactory instance;
    private final Skin skin;
    private final BitmapFont defaultFont;
    private final BitmapFont titleFont;

    private UIAssetFactory() {
        this.skin = new Skin();

        // 1. Generate crisp procedural fonts
        this.defaultFont = new BitmapFont();
        this.defaultFont.getData().setScale(1.15f);

        this.titleFont = new BitmapFont();
        this.titleFont.getData().setScale(2.1f);

        skin.add("default-font", defaultFont);
        skin.add("title-font", titleFont);

        // 2. Generate Drawables via Pixmap
        TextureRegionDrawable whiteDrawable = createColorDrawable(1, 1, Color.WHITE);
        TextureRegionDrawable panelBg = createColorDrawable(32, 32, new Color(0.08f, 0.11f, 0.16f, 0.92f));
        TextureRegionDrawable btnNormal = createButtonDrawable(new Color(0.16f, 0.22f, 0.32f, 1.0f), new Color(0.28f, 0.36f, 0.50f, 1.0f));
        TextureRegionDrawable btnHover = createButtonDrawable(new Color(0.24f, 0.32f, 0.46f, 1.0f), new Color(0.95f, 0.75f, 0.20f, 1.0f));
        TextureRegionDrawable btnPressed = createButtonDrawable(new Color(0.10f, 0.14f, 0.20f, 1.0f), new Color(0.85f, 0.65f, 0.15f, 1.0f));
        TextureRegionDrawable btnDisabled = createButtonDrawable(new Color(0.12f, 0.14f, 0.18f, 0.6f), new Color(0.20f, 0.24f, 0.30f, 0.6f));

        skin.add("white", whiteDrawable, com.badlogic.gdx.scenes.scene2d.utils.Drawable.class);
        skin.add("panel-bg", panelBg, com.badlogic.gdx.scenes.scene2d.utils.Drawable.class);
        skin.add("btn-normal", btnNormal, com.badlogic.gdx.scenes.scene2d.utils.Drawable.class);
        skin.add("btn-hover", btnHover, com.badlogic.gdx.scenes.scene2d.utils.Drawable.class);
        skin.add("btn-pressed", btnPressed, com.badlogic.gdx.scenes.scene2d.utils.Drawable.class);
        skin.add("btn-disabled", btnDisabled, com.badlogic.gdx.scenes.scene2d.utils.Drawable.class);

        // Register colors
        skin.add("red", new Color(0.95f, 0.3f, 0.3f, 1.0f));
        skin.add("gold", new Color(1.0f, 0.85f, 0.2f, 1.0f));
        skin.add("cyan", new Color(0.2f, 0.85f, 1.0f, 1.0f));
        skin.add("white", Color.WHITE);

        // 3. Label Styles
        LabelStyle defaultLabel = new LabelStyle(defaultFont, Color.WHITE);
        LabelStyle goldLabel = new LabelStyle(defaultFont, new Color(1.0f, 0.85f, 0.2f, 1.0f));
        LabelStyle cyanLabel = new LabelStyle(defaultFont, new Color(0.2f, 0.85f, 1.0f, 1.0f));
        LabelStyle redLabel = new LabelStyle(defaultFont, new Color(0.95f, 0.3f, 0.3f, 1.0f));
        LabelStyle titleLabel = new LabelStyle(titleFont, new Color(1.0f, 0.84f, 0.2f, 1.0f));

        skin.add("default", defaultLabel);
        skin.add("gold", goldLabel);
        skin.add("cyan", cyanLabel);
        skin.add("red", redLabel);
        skin.add("title", titleLabel);

        // 4. TextButton Styles
        TextButtonStyle textButtonStyle = new TextButtonStyle();
        textButtonStyle.font = defaultFont;
        textButtonStyle.up = btnNormal;
        textButtonStyle.over = btnHover;
        textButtonStyle.down = btnPressed;
        textButtonStyle.disabled = btnDisabled;
        textButtonStyle.fontColor = Color.WHITE;
        textButtonStyle.overFontColor = new Color(1.0f, 0.9f, 0.3f, 1.0f);
        textButtonStyle.downFontColor = new Color(0.8f, 0.8f, 0.8f, 1.0f);
        textButtonStyle.disabledFontColor = new Color(0.5f, 0.5f, 0.5f, 0.7f);

        skin.add("default", textButtonStyle);

        // 5. Window / Dialog Style
        WindowStyle windowStyle = new WindowStyle();
        windowStyle.titleFont = defaultFont;
        windowStyle.titleFontColor = new Color(1.0f, 0.84f, 0.2f, 1.0f);
        windowStyle.background = panelBg;
        skin.add("default", windowStyle);
    }

    public static UIAssetFactory getInstance() {
        if (instance == null) {
            instance = new UIAssetFactory();
        }
        return instance;
    }

    public Skin getSkin() {
        return skin;
    }

    public static TextureRegionDrawable createColorDrawable(int width, int height, Color color) {
        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        pixmap.setColor(color);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return new TextureRegionDrawable(new TextureRegion(texture));
    }

    public static TextureRegionDrawable createButtonDrawable(Color fillColor, Color borderColor) {
        int w = 64;
        int h = 32;
        Pixmap pixmap = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        pixmap.setColor(fillColor);
        pixmap.fill();
        pixmap.setColor(borderColor);
        pixmap.drawRectangle(0, 0, w, h);
        pixmap.drawRectangle(1, 1, w - 2, h - 2);
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return new TextureRegionDrawable(new TextureRegion(texture));
    }

    @Override
    public void dispose() {
        skin.dispose();
        defaultFont.dispose();
        titleFont.dispose();
    }
}
