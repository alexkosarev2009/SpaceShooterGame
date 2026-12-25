package ru.k1riesshka.spaceshooter.objects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;

import java.util.Random;

import ru.k1riesshka.spaceshooter.constants.GameSettings;
import ru.k1riesshka.spaceshooter.utilities.SoundManager;

public class TrashObject extends GameObject {
    protected int hp;
    protected float rotation;
    protected float rotationSpeed;
    protected float hitFlashTimer = 0f;
    private static int lastSpawnX = -1000;
    public TrashObject(int width, int height, Texture texture, World world) {
        super(
            texture,
            getRandomX(width),
            GameSettings.SCREEN_HEIGHT + height / 2,
            width, height,
            GameSettings.TRASH_BIT,
            world
        );
        hp = 2;
        body.setLinearVelocity(new Vector2(0, -GameSettings.TRASH_VELOCITY));
        this.rotation = MathUtils.random(0f, 360f);
        this.rotationSpeed = MathUtils.random(40f, 120f) * (MathUtils.randomBoolean() ? 1 : -1);
    }

    public boolean isInFrame() {
        return getY() + height / 2 > 0;
    }

    @Override
    public void hit() {
        hp -= 1;
        hitFlashTimer = 0.08f;
        SoundManager.playHit();
        Gdx.input.vibrate(50);
    }

    public boolean isDestroyed() {
        return this.hp <= 0;
    }

    public void update(float delta) {
        rotation += rotationSpeed * delta;
        if (hitFlashTimer > 0) {
            hitFlashTimer -= delta;
        }
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (hitFlashTimer > 0) {
            batch.setColor(1f, 0.45f, 0.45f, 1f);
        }
        batch.draw(
            texture,
            getX() - width / 2f,
            getY() - height / 2f,
            width / 2f,
            height / 2f,
            width,
            height,
            1f,
            1f,
            rotation,
            0, 0,
            texture.getWidth(),
            texture.getHeight(),
            false, false
        );
        if (hitFlashTimer > 0) {
            batch.setColor(com.badlogic.gdx.graphics.Color.WHITE);
        }
    }
    private static int getRandomX(int width) {
        int minX = width / 2;
        int maxX = GameSettings.SCREEN_WIDTH - width / 2;
        int minDistance = width + 40; // Минимальный отступ от прошлого астероида

        int newX;
        int attempts = 0;
        do {
            newX = MathUtils.random(minX, maxX);
            attempts++;
        } while (Math.abs(newX - lastSpawnX) < minDistance && attempts < 10);

        lastSpawnX = newX;
        return newX;
    }

    public void destroyImmediately() {
        this.hp = 1;
        hit();
    }
}
