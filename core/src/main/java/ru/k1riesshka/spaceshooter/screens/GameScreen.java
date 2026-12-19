package ru.k1riesshka.spaceshooter.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import ru.k1riesshka.spaceshooter.constants.GameResources;
import ru.k1riesshka.spaceshooter.constants.GameState;
import ru.k1riesshka.spaceshooter.utilities.MemoryManager;
import ru.k1riesshka.spaceshooter.utilities.SessionManager;
import ru.k1riesshka.spaceshooter.constants.GameSettings;
import ru.k1riesshka.spaceshooter.SpaceShooterGame;
import ru.k1riesshka.spaceshooter.objects.BulletObject;
import ru.k1riesshka.spaceshooter.objects.ShipObject;
import ru.k1riesshka.spaceshooter.objects.TrashObject;

public class GameScreen implements Screen {

    private OrthographicCamera camera;
    private FitViewport gameViewport;

    private Stage stage;
    private Table rootTable;
    private Label label;
    private ImageButton pauseButton;

    private Table pauseTable;
    private TextButton resumeButton;
    private TextButton homeButton;
    private Label pauseLabel;


    private Texture lifeTexture;
    private Array<Image> lifeImages;

    private Texture backgroundTexture;
    private float backgroundY;

    SpaceShooterGame game;
    private ShipObject shipObject;
    private SessionManager session;
    private Array<TrashObject> trashObjects;
    private Array<BulletObject> bullets;

    private Texture shipTexture;
    private Texture bulletTexture;
    private Texture trashTexture;
    private Texture topBarTexture;
    private Texture fullBlackoutTexture;
    private Texture shortButtonTexture;
    private long score;

    private int lastHp = GameSettings.SHIP_MAX_HP;
    private long lastScore = 0;

    private Sound shootSound;
    private float volume = 1f;

    private Table endedTable;
    private Label endedTitleLabel;
    private Label recordsLabel;
    private TextButton endedHomeButton;

    public GameScreen(SpaceShooterGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();

        gameViewport = new FitViewport(GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT, camera);

        shipTexture = new Texture(GameResources.SHIP_IMG_PATH);
        trashTexture = new Texture(GameResources.TRASH_IMG_PATH);
        bulletTexture = new Texture(GameResources.BULLET_IMG_PATH);

        shipObject = new ShipObject(
            GameSettings.SCREEN_WIDTH / 2, 150,
            GameSettings.SHIP_WIDTH, GameSettings.SHIP_HEIGHT,
            shipTexture,
            game.world
        );
        session = new SessionManager();
        session.startGame();
        trashObjects = new Array<>();
        bullets = new Array<>();

        score = 0;

        stage = new Stage(gameViewport, game.batch);
        Gdx.input.setInputProcessor(stage);

        backgroundTexture = new Texture(GameResources.BACKGROUND_IMG_PATH);
        backgroundTexture.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);

        topBarTexture = new Texture(GameResources.TOP_BAR_IMG_PATH);
        fullBlackoutTexture = new Texture(GameResources.FULL_BLACKOUT_IMG_PATH);

        backgroundY = 0;

        initRootTable();

        initPauseTable();

        initEndedTable();

        shootSound = Gdx.audio.newSound(Gdx.files.internal(GameResources.SHOOT_SFX_PATH));
    }

    @Override
    public void render(float delta) {
        switch (session.getState()) {
            case PLAYING:
                pauseTable.setVisible(false);
                rootTable.setVisible(true);
                pauseButton.setVisible(true);
                endedTable.setVisible(false);

                if (session.shouldSpawnTrash()) {
                    TrashObject trashObject = new TrashObject(
                        GameSettings.TRASH_WIDTH, GameSettings.TRASH_HEIGHT,
                        trashTexture,
                        game.world
                    );
                    trashObjects.add(trashObject);
                }

                if (shipObject.needToShoot(delta)) {
                    BulletObject laserBullet = new BulletObject(
                        bulletTexture,
                        shipObject.getX(),
                        shipObject.getY() + shipObject.getHeight() / 2 + 25,
                        GameSettings.BULLET_WIDTH, GameSettings.BULLET_HEIGHT,
                        game.world
                    );
                    bullets.add(laserBullet);
                    shootSound.play(volume);
                }

                updateBullets();
                updateTrash();
                updateHUD();
                updateShip();

                handleInput();

                game.stepWorld();

                backgroundY += GameSettings.BACKGROUND_SPEED * delta;
                if (backgroundY >= 1f) {
                    backgroundY -= 1f;
                }
                break;
            case PAUSED:
                pauseTable.setVisible(true);
                rootTable.setVisible(true);
                pauseButton.setVisible(false);
                endedTable.setVisible(false);
                break;
            case OVER:
                endedTable.setVisible(true);
                rootTable.setVisible(false);
                pauseButton.setVisible(false);
                break;
        }

        draw();

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        gameViewport.update(width, height);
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

    private void handleInput() {
        if (Gdx.input.isTouched()) {
            game.touch = gameViewport.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
            if (game.touch.x < 0) game.touch.x = 0;
            if (game.touch.x > GameSettings.SCREEN_WIDTH) game.touch.x = GameSettings.SCREEN_WIDTH;

            if (stage.hit(game.touch.x, game.touch.y, true) == null) {
                shipObject.move(game.touch);
            }
        }

    }

    private void draw() {
        float u2 = (float) GameSettings.SCREEN_WIDTH / backgroundTexture.getWidth();
        float v2 = (float) GameSettings.SCREEN_HEIGHT / backgroundTexture.getHeight();

        gameViewport.apply();
        camera.update();
        game.batch.setProjectionMatrix(camera.combined);
        ScreenUtils.clear(Color.CLEAR);

        game.batch.begin();

        game.batch.draw(backgroundTexture, 0, 0,
            GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT,
            0, backgroundY,
            u2, v2 + backgroundY);

        if (session.getState() != GameState.OVER) {
            game.batch.draw(topBarTexture, 0, GameSettings.SCREEN_HEIGHT - topBarTexture.getHeight());
        }


        shipObject.draw(game.batch);

        for (TrashObject trash : trashObjects) trash.draw(game.batch);

        for (BulletObject bulletObject : bullets) bulletObject.draw(game.batch);


        if (session.getState() == GameState.PAUSED || session.getState() == GameState.OVER) {
            game.batch.draw(fullBlackoutTexture, 0, 0, GameSettings.SCREEN_WIDTH, GameSettings.SCREEN_HEIGHT);
        }

        game.batch.end();
    }

    private void updateTrash() {
        for (int i = 0; i < trashObjects.size; i++) {
            if (!trashObjects.get(i).isInFrame() || trashObjects.get(i).isDestroyed()) {
                game.world.destroyBody(trashObjects.get(i).getBody());
                trashObjects.removeIndex(i--);
                score++;
                session.updateScore((int) score);
            }
        }
    }

    private void updateBullets() {
        for (int i = 0; i < bullets.size; i++) {
            if (bullets.get(i).hasToBeDestroyed()) {
                game.world.destroyBody(bullets.get(i).getBody());
                bullets.removeIndex(i--);
            }
        }
    }

    private void updateShip() {
        if (!shipObject.isAlive()) {
            session.updateScore((int) score);
            session.endGame();

            java.util.ArrayList<Integer> records = MemoryManager.loadRecordsTable();
            StringBuilder sb = new StringBuilder();
            if (records != null) {
                int limit = Math.min(records.size(), 5);
                for (int i = 0; i < limit; i++) {
                    sb.append(i + 1).append(". - ").append(records.get(i));
                    if (i < limit - 1) sb.append("\n");
                }
            }
            recordsLabel.setText(sb.toString());
        }
    }



    private void updateHUD() {
        int currentHp = shipObject.getHp();
        if (currentHp != lastHp) {
            for (int i = 0; i < lifeImages.size; i++) {
                Image heart = lifeImages.get(i);
                if (i < currentHp) {
                    heart.clearActions();
                    heart.setScale(1f);
                    heart.setVisible(true);
                } else if (i < lastHp) {
                    heart.clearActions();
                    heart.addAction(Actions.sequence(
                        Actions.scaleTo(1.5f, 1.5f, 0.2f, Interpolation.swingOut),
                        Actions.scaleTo(0f, 0f, 0.2f, Interpolation.pow2In),
                        Actions.visible(false)
                    ));
                }
            }
            lastHp = currentHp;
        }
        if (lastScore != score) {
            label.setText(String.format("%06d", score));
            lastScore = score;
        }
    }

    @Override
    public void dispose() {
        shipObject.dispose();
        for (TrashObject trashObject : trashObjects) {
            trashObject.dispose();
        }
        for (BulletObject bulletObject : bullets) {
            bulletObject.dispose();
        }
        stage.dispose();
        lifeTexture.dispose();
        backgroundTexture.dispose();
        topBarTexture.dispose();
        fullBlackoutTexture.dispose();
        shortButtonTexture.dispose();
    }

    private void initRootTable() {
        Label.LabelStyle labelStyle = new Label.LabelStyle(game.getMontserratFont(), Color.WHITE);
        label = new Label(String.format("%06d", score), labelStyle);
        label.setFontScale(3f);

        pauseButton = new ImageButton(new TextureRegionDrawable(new Texture(GameResources.PAUSE_BUTTON_IMG_PATH)));
        pauseButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (session.getState() == GameState.PLAYING) session.pauseGame();

            }
        });

        lifeTexture = new Texture(GameResources.LIFE_IMG_PATH);
        float lifeScale = 1.1f;


        lifeImages = new Array<>();

        rootTable = new Table();
        rootTable.setFillParent(true);
        rootTable.setTouchable(Touchable.childrenOnly);
        stage.addActor(rootTable);

        rootTable.pad(15, 30, 30, 30);
        rootTable.top().left();

        for (int i = 0; i < GameSettings.SHIP_MAX_HP; i++) {
            lifeImages.add(new Image(lifeTexture));
            rootTable.add(lifeImages.get(i)).size(lifeTexture.getWidth() * lifeScale, lifeTexture.getHeight() * lifeScale);

            if (i < GameSettings.SHIP_MAX_HP - 1) {
                rootTable.add().width(20);
            }
        }

        for (Image heart : lifeImages) {
            heart.setOrigin(Align.center);
        }

        rootTable.add().expandX();

        rootTable.add(label).padRight(50);

        rootTable.add(pauseButton).size(40, 40);

        rootTable.pack();
    }

    private void initPauseTable() {
        pauseTable = new Table();
        pauseTable.setVisible(false);
        pauseTable.setFillParent(true);
        pauseTable.setTouchable(Touchable.childrenOnly);
        stage.addActor(pauseTable);

        shortButtonTexture = new Texture(GameResources.SHORT_BUTTON_BACKGROUND_IMG_PATH);

        TextureRegionDrawable buttonDrawable = new TextureRegionDrawable(shortButtonTexture);

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.up = buttonDrawable;
        buttonStyle.down = buttonDrawable.tint(Color.LIGHT_GRAY);
        buttonStyle.font = game.getMontserratFont();
        buttonStyle.fontColor = Color.BLACK;

        resumeButton = new TextButton("Resume", buttonStyle);
        resumeButton.getLabel().setFontScale(2f);

        resumeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                session.resumeGame();
            }
        });

        homeButton = new TextButton("Home", buttonStyle);
        homeButton.getLabel().setFontScale(2f);

        homeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(game.getMenuScreen());
            }
        });

        Label.LabelStyle labelStyle = new Label.LabelStyle(game.getMontserratFont(), Color.WHITE);
        pauseLabel = new Label("Paused", labelStyle);
        pauseLabel.setFontScale(3f);

        pauseTable.padBottom(80);

        pauseTable.add(pauseLabel).colspan(2).padBottom(80);
        pauseTable.row();

        pauseTable.add(resumeButton);
        pauseTable.add(homeButton).padLeft(20);

    }
    private void initEndedTable() {
        endedTable = new Table();
        endedTable.setVisible(false);
        endedTable.setFillParent(true);
        endedTable.setTouchable(Touchable.childrenOnly);
        stage.addActor(endedTable);

        TextureRegionDrawable buttonDrawable = new TextureRegionDrawable(shortButtonTexture);

        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.up = buttonDrawable;
        buttonStyle.down = buttonDrawable.tint(Color.LIGHT_GRAY);
        buttonStyle.font = game.getMontserratFont();
        buttonStyle.fontColor = Color.BLACK;

        endedHomeButton = new TextButton("Home", buttonStyle);
        endedHomeButton.getLabel().setFontScale(2f);
        endedHomeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(game.getMenuScreen());
            }
        });

        Label.LabelStyle titleStyle = new Label.LabelStyle(game.getMontserratFont(), Color.WHITE);
        endedTitleLabel = new Label("Last records", titleStyle);
        endedTitleLabel.setFontScale(3f);

        Label.LabelStyle recordStyle = new Label.LabelStyle(game.getMontserratFont(), Color.WHITE);
        recordsLabel = new Label("", recordStyle);
        recordsLabel.setFontScale(1.8f);
        recordsLabel.setAlignment(Align.center);

        endedTable.add(endedTitleLabel).padBottom(60).row();
        endedTable.add(recordsLabel).padBottom(70).row();
        endedTable.add(endedHomeButton);
    }
    public void setSoundsOn(boolean isSoundOn) {
        if (isSoundOn) {
            volume = 1f;
        }
        else {
            volume = 0f;
        }
    }
}
