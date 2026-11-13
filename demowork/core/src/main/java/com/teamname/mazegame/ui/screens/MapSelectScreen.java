package com.teamname.mazegame.ui.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.teamname.mazegame.audio.AudioManager;
import com.teamname.mazegame.audio.SoundId;
import com.teamname.mazegame.core.BaseScreen;
import com.teamname.mazegame.core.ScreenManager;
import com.teamname.mazegame.map.MapData;
import com.teamname.mazegame.map.MapLoader;
import com.teamname.mazegame.map.MapValidator;
import com.teamname.mazegame.map.ValidationReport;
import com.teamname.mazegame.ui.hud.UIAssetFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * Map Selection and Validation Screen.
 */
public class MapSelectScreen extends BaseScreen {
    private final MapLoader mapLoader;
    private final MapValidator mapValidator;

    private final List<FileHandle> mapFiles = new ArrayList<>();
    private FileHandle selectedFile;
    private MapData selectedMapData;
    private ValidationReport selectedReport;

    private Label detailsLabel;
    private Label validationLabel;
    private TextButton btnLaunch;

    public MapSelectScreen(ScreenManager screenManager) {
        super(screenManager);
        this.mapLoader = new MapLoader();
        this.mapValidator = new MapValidator();
        scanMapFiles();
        buildUI();
    }

    private void scanMapFiles() {
        mapFiles.clear();
        FileHandle dir = Gdx.files.internal("maps");
        if (dir.exists() && dir.isDirectory()) {
            for (FileHandle f : dir.list(".properties")) {
                mapFiles.add(f);
            }
        }
        if (mapFiles.isEmpty()) {
            // Fallback: Add known map paths
            mapFiles.add(Gdx.files.internal("maps/map_level1.properties"));
            mapFiles.add(Gdx.files.internal("maps/map_level2.properties"));
            mapFiles.add(Gdx.files.internal("maps/invalid_no_spawn.properties"));
            mapFiles.add(Gdx.files.internal("maps/invalid_unreachable_key.properties"));
        }
        if (!mapFiles.isEmpty()) {
            selectMap(mapFiles.get(0));
        }
    }

    private void selectMap(FileHandle file) {
        this.selectedFile = file;
        try {
            this.selectedMapData = mapLoader.loadMap(file);
            this.selectedReport = mapValidator.validate(selectedMapData);
        } catch (Exception e) {
            this.selectedMapData = null;
            this.selectedReport = new ValidationReport();
            this.selectedReport.addError("Parse Error: " + e.getMessage());
            this.selectedReport.setPathSolvable(false);
        }
        updateDetailsView();
    }

    private void updateDetailsView() {
        if (detailsLabel == null || validationLabel == null || btnLaunch == null) return;

        if (selectedMapData != null) {
            String details = String.format("Map Name: %s\nAuthor: %s\nDimensions: %d x %d tiles\nSpawn Point: (Col: %d, Row: %d)\nExit Portal: (Col: %d, Row: %d)",
                    selectedMapData.getName(), selectedMapData.getAuthor(),
                    selectedMapData.getWidth(), selectedMapData.getHeight(),
                    selectedMapData.getSpawnCol(), selectedMapData.getSpawnRow(),
                    selectedMapData.getExitCol(), selectedMapData.getExitRow());
            detailsLabel.setText(details);
        } else {
            detailsLabel.setText("File: " + (selectedFile != null ? selectedFile.name() : "None") + "\nFailed to parse map specification.");
        }

        if (selectedReport != null) {
            validationLabel.setText(selectedReport.getFormattedSummary());
            if (selectedReport.isValid()) {
                validationLabel.setColor(0.2f, 0.9f, 0.4f, 1.0f);
                btnLaunch.setDisabled(false);
            } else {
                validationLabel.setColor(0.95f, 0.3f, 0.3f, 1.0f);
                btnLaunch.setDisabled(true);
            }
        }
    }

    private void buildUI() {
        Skin skin = UIAssetFactory.getInstance().getSkin();

        Table root = new Table();
        root.setFillParent(true);
        root.pad(30);

        Label title = new Label("MAP SELECTION & VALIDATION", skin, "title");
        root.add(title).colspan(2).padBottom(25).row();

        // Left: Map File List
        Table fileListTable = new Table();
        fileListTable.top().left();
        fileListTable.setBackground(skin.getDrawable("panel-bg"));
        fileListTable.pad(15);

        fileListTable.add(new Label("AVAILABLE MAPS", skin, "gold")).padBottom(15).row();

        for (FileHandle f : mapFiles) {
            TextButton mapBtn = new TextButton(f.name(), skin);
            mapBtn.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    AudioManager.getInstance().playSound(SoundId.CLICK);
                    selectMap(f);
                }
            });
            fileListTable.add(mapBtn).width(280).height(42).padBottom(8).row();
        }

        // Right: Map Details & Validation Status
        Table detailsPanel = new Table();
        detailsPanel.top().left();
        detailsPanel.setBackground(skin.getDrawable("panel-bg"));
        detailsPanel.pad(20);

        detailsPanel.add(new Label("MAP SPECIFICATION DETAILS", skin, "gold")).left().padBottom(12).row();
        detailsLabel = new Label("", skin);
        detailsPanel.add(detailsLabel).left().padBottom(20).row();

        detailsPanel.add(new Label("TOPOLOGY & BFS REACHABILITY STATUS", skin, "gold")).left().padBottom(10).row();
        validationLabel = new Label("", skin);
        validationLabel.setWrap(true);
        detailsPanel.add(validationLabel).width(500).left().row();

        root.add(fileListTable).width(320).top().expandY().fillY().padRight(20);
        root.add(detailsPanel).width(560).top().expandY().fillY().row();

        // Bottom Action Buttons
        Table bottomButtons = new Table();
        btnLaunch = new TextButton("LAUNCH MAP", skin);
        TextButton btnBack = new TextButton("BACK TO MENU", skin);

        btnLaunch.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!btnLaunch.isDisabled() && selectedFile != null) {
                    AudioManager.getInstance().playSound(SoundId.CLICK);
                    screenManager.setScreen(new GameScreen(screenManager, selectedFile));
                }
            }
        });

        btnBack.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                AudioManager.getInstance().playSound(SoundId.CLICK);
                screenManager.setScreen(new MainMenuScreen(screenManager));
            }
        });

        bottomButtons.add(btnLaunch).width(220).height(50).padRight(25);
        bottomButtons.add(btnBack).width(220).height(50);

        root.add(bottomButtons).colspan(2).padTop(20);

        stage.addActor(root);
        updateDetailsView();
    }
}
