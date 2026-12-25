package ru.k1riesshka.spaceshooter;

import static ru.k1riesshka.spaceshooter.constants.GameSettings.POSITION_ITERATIONS;
import static ru.k1riesshka.spaceshooter.constants.GameSettings.VELOCITY_ITERATIONS;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.Box2D;
import com.badlogic.gdx.physics.box2d.World;

import ru.k1riesshka.spaceshooter.constants.GameResources;
import ru.k1riesshka.spaceshooter.screens.MenuScreen;
import ru.k1riesshka.spaceshooter.screens.SettingsScreen;
import ru.k1riesshka.spaceshooter.utilities.ContactManager;
import ru.k1riesshka.spaceshooter.screens.GameScreen;
import ru.k1riesshka.spaceshooter.utilities.FontBuilder;
import ru.k1riesshka.spaceshooter.utilities.MemoryManager;
import ru.k1riesshka.spaceshooter.utilities.SoundManager;

public class SpaceShooterGame extends Game {
    public SpriteBatch batch;

    private GameScreen gameScreen;
    private MenuScreen menuScreen;
    private SettingsScreen settingsScreen;
    private BitmapFont montserrat;
    public World world;
    private ContactManager contactManager;

    private Music music;

    public Vector3 touch = new Vector3(0, 0, 0);

    private boolean isSoundOn;

    @Override
    public void create() {
        montserrat = FontBuilder.build(15, Color.WHITE, GameResources.MONTSERRAT_FONT_PATH);
        music = Gdx.audio.newMusic(Gdx.files.internal(GameResources.BACKGROUND_MUSIC_PATH));
        music.setVolume(MemoryManager.loadIsMusicOn() ? 0.1f : 0f);
        isSoundOn = MemoryManager.loadIsSoundOn();
        music.play();
        music.setLooping(true);
        Box2D.init();
        world = new World(new Vector2(0, 0), true);
        batch = new SpriteBatch();
        menuScreen = new MenuScreen(this);
        settingsScreen = new SettingsScreen(this);
        setScreen(menuScreen);

        contactManager = new ContactManager(world);
    }

    @Override
    public void dispose() {
        batch.dispose();
    }

    public void stepWorld() {
        float delta = Math.min(Gdx.graphics.getDeltaTime(), 0.25f);
        world.step(delta, VELOCITY_ITERATIONS, POSITION_ITERATIONS);
    }

    public BitmapFont getMontserratFont() {
        return montserrat;
    }

    public MenuScreen getMenuScreen() {
        return menuScreen;
    }

    public GameScreen newGameScreen() {
        if (gameScreen != null) {
            gameScreen.dispose();
        }
        if (world != null) {
            world.dispose();
        }
        world = new World(new Vector2(0, 0), true);
        contactManager = new ContactManager(world);

        gameScreen = new GameScreen(this);
        SoundManager.setSoundsOn(isSoundOn);
        return gameScreen;
    }

    public Screen getSettingsScreen() {
        return settingsScreen;
    }
    public void toggleMusic(boolean isMusicOn) {
        if (isMusicOn) {
            music.setVolume(0f);
            MemoryManager.saveMusicSettings(false);
        }
        else {
            music.setVolume(0.1f);
            MemoryManager.saveMusicSettings(true);
        }
    }
    public void toggleSound() {
        isSoundOn = !isSoundOn;
        MemoryManager.saveSoundSettings(isSoundOn);
    }
}
