package ru.k1riesshka.spaceshooter.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import ru.k1riesshka.spaceshooter.SpaceShooterGame;
import ru.k1riesshka.spaceshooter.constants.GameResources;
import ru.k1riesshka.spaceshooter.constants.GameSettings;
import ru.k1riesshka.spaceshooter.utilities.MemoryManager;

public class SettingsScreen implements Screen {
    private final SpaceShooterGame game;
    private OrthographicCamera camera;
    private FitViewport viewport;

    private Texture backgroundTexture;
    private Texture shortButtonTexture;
    private Texture panelBackgroundTexture;
    private float backgroundY;

    private Stage stage;
    private Table rootTable;
    private Table settingsCardTable;

    private Label titleLabel;
    private Label musicLabel;
    private Label soundLabel;
    private Label clearRecordsLabel;
    private TextButton returnButton;

    private boolean isMusicOn = MemoryManager.loadIsMusicOn();
    private boolean isSoundOn = MemoryManager.loadIsSoundOn();

    public SettingsScreen(SpaceShooterGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT, camera);

        backgroundTexture = new Texture(GameResources.BACKGROUND_IMG_PATH);
        backgroundTexture.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        backgroundY = 0;

        shortButtonTexture = new Texture(GameResources.SHORT_BUTTON_BACKGROUND_IMG_PATH);
        panelBackgroundTexture = createPanelTexture();

        stage = new Stage(viewport, game.batch);
        Gdx.input.setInputProcessor(stage);

        game.getMontserratFont().getRegion().getTexture().setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        Label.LabelStyle titleStyle = new Label.LabelStyle(game.getMontserratFont(), Color.WHITE);
        Label.LabelStyle itemStyle = new Label.LabelStyle(game.getMontserratFont(), Color.WHITE);

        titleLabel = new Label("Settings", titleStyle);
        titleLabel.setFontScale(3f);

        musicLabel = new Label(getMusicText(), itemStyle);
        musicLabel.setFontScale(1.8f);
        musicLabel.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.toggleMusic(isMusicOn);
                isMusicOn = !isMusicOn;
                musicLabel.setText(getMusicText());
            }
        });

        soundLabel = new Label(getSoundText(), itemStyle);
        soundLabel.setFontScale(1.8f);
        soundLabel.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.toggleSound();
                isSoundOn = !isSoundOn;
                soundLabel.setText(getSoundText());
            }
        });

        clearRecordsLabel = new Label("clear records", itemStyle);
        clearRecordsLabel.setFontScale(1.8f);
        clearRecordsLabel.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                clearRecordsLabel.setText("records cleared!");
                MemoryManager.saveTableOfRecords(new java.util.ArrayList<>());
            }
        });

        TextureRegionDrawable buttonDrawable = new TextureRegionDrawable(shortButtonTexture);
        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.up = buttonDrawable;
        buttonStyle.down = buttonDrawable.tint(Color.LIGHT_GRAY);
        buttonStyle.font = game.getMontserratFont();
        buttonStyle.fontColor = Color.BLACK;

        returnButton = new TextButton("return", buttonStyle);
        returnButton.getLabel().setFontScale(1.8f);
        returnButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(game.getMenuScreen());
            }
        });

        settingsCardTable = new Table();
        settingsCardTable.setBackground(new TextureRegionDrawable(panelBackgroundTexture));
        settingsCardTable.pad(50, 60, 50, 60);

        settingsCardTable.add(musicLabel).left().padBottom(30).row();
        settingsCardTable.add(soundLabel).left().padBottom(30).row();
        settingsCardTable.add(clearRecordsLabel).left().padBottom(60).row();
        settingsCardTable.add(returnButton).center();

        rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.setTouchable(Touchable.childrenOnly);

        rootTable.add(titleLabel).padBottom(80).row();
        rootTable.add(settingsCardTable).width(GameSettings.SCREEN_WIDTH * 0.82f);

        stage.addActor(rootTable);
    }

    private String getMusicText() {
        return "music: " + (MemoryManager.loadIsMusicOn() ? "on" : "off");
    }

    private String getSoundText() {
        return "sound: " + (MemoryManager.loadIsSoundOn() ? "on" : "off");
    }

    private Texture createPanelTexture() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(0.03f, 0.05f, 0.1f, 0.75f);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    @Override
    public void render(float delta) {
        backgroundY += GameSettings.BACKGROUND_SPEED * delta;
        if (backgroundY >= 1f) {
            backgroundY -= 1f;
        }
        draw();
        stage.act(delta);
        stage.draw();
    }

    private void draw() {
        viewport.apply();
        camera.update();
        game.batch.setProjectionMatrix(camera.combined);
        ScreenUtils.clear(Color.CLEAR);

        float u2 = (float) GameSettings.SCREEN_WIDTH / backgroundTexture.getWidth();
        float v2 = (float) GameSettings.SCREEN_HEIGHT / backgroundTexture.getHeight();

        game.batch.begin();
        game.batch.draw(
            backgroundTexture,
            0, 0,
            GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT,
            0, backgroundY,
            u2, v2 + backgroundY
        );
        game.batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        backgroundTexture.dispose();
        shortButtonTexture.dispose();
        panelBackgroundTexture.dispose();
        stage.dispose();
    }
}
