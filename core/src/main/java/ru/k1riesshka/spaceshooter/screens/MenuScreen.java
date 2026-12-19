package ru.k1riesshka.spaceshooter.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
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

public class MenuScreen implements Screen {
    private final SpaceShooterGame game;
    private OrthographicCamera camera;
    private FitViewport viewport;
    private Texture backgroundTexture;
    private float backgroundY;

    private Texture longButtonTexture;

    private Stage stage;
    private Table rootTable;
    private Label label;
    private TextButton startButton;
    private TextButton exitButton;
    private TextButton settingsButton;

    public MenuScreen(SpaceShooterGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT, camera);

        backgroundTexture = new Texture(GameResources.BACKGROUND_IMG_PATH);
        backgroundTexture.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        backgroundY = 0;

        stage = new Stage(viewport, game.batch);
        Gdx.input.setInputProcessor(stage);

        rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.setTouchable(Touchable.childrenOnly);

        stage.addActor(rootTable);

        game.getMontserratFont().getRegion().getTexture().setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        Label.LabelStyle labelStyle = new Label.LabelStyle(game.getMontserratFont(), Color.WHITE);

        label = new Label("Space Cleaner", labelStyle);
        label.setFontScale(3f);

        longButtonTexture = new Texture(GameResources.LONG_BUTTON_BACKGROUND_IMG_PATH);

        TextureRegionDrawable buttonDrawable = new TextureRegionDrawable(longButtonTexture);

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.up = buttonDrawable;
        buttonStyle.down = buttonDrawable.tint(Color.LIGHT_GRAY);
        buttonStyle.font = game.getMontserratFont();
        buttonStyle.fontColor = Color.BLACK;

        exitButton = new TextButton("Exit", buttonStyle);
        exitButton.getLabel().setFontScale(2f);
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        startButton = new TextButton("Start", buttonStyle);
        startButton.getLabel().setFontScale(2f);
        startButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(game.newGameScreen());
            }
        });

        settingsButton = new TextButton("Settings", buttonStyle);
        settingsButton.getLabel().setFontScale(2f);
        settingsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(game.getSettingsScreen());
            }
        });

        rootTable.add(label).padBottom(80);
        rootTable.row();
        rootTable.add(startButton).padBottom(40);
        rootTable.row();
        rootTable.add(settingsButton).padBottom(40);
        rootTable.row();
        rootTable.add(exitButton);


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

    }

    @Override
    public void dispose() {
        backgroundTexture.dispose();
    }

    private void draw() {
        viewport.apply();
        camera.update();
        game.batch.setProjectionMatrix(camera.combined);
        ScreenUtils.clear(Color.CLEAR);

        float u2 = (float) GameSettings.SCREEN_WIDTH / backgroundTexture.getWidth();
        float v2 = (float) GameSettings.SCREEN_HEIGHT / backgroundTexture.getHeight();


        game.batch.begin();


        game.batch.draw(backgroundTexture, 0, 0,
            GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT,
            0, backgroundY,
            u2, v2 + backgroundY);

        game.batch.end();

    }
}
