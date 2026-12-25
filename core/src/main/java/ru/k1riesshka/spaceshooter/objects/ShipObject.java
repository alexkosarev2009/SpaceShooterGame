package ru.k1riesshka.spaceshooter.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.World;

import ru.k1riesshka.spaceshooter.constants.GameSettings;
import ru.k1riesshka.spaceshooter.utilities.SoundManager;

public class ShipObject extends GameObject {
    private float shootTimer;

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    private int hp;
    public ShipObject(int x, int y, int width, int height, Texture texture, World world) {
        super(texture, x, y, width, height, GameSettings.SHIP_BIT, world);
        body.setLinearDamping(GameSettings.SHIP_LINEAR_DAMPING);
        shootTimer = 0f;
        hp = GameSettings.SHIP_MAX_HP;
    }

    private void putInFrame() {
        if (getY() > (GameSettings.SCREEN_HEIGHT / 2f - height / 2f)) {
            setY(GameSettings.SCREEN_HEIGHT / 2 - height / 2);
        }
        if (getY() <= (height / 2f)) {
            setY(height / 2);
        }
    }

    @Override
    public void draw(SpriteBatch batch) {
        putInFrame();
        super.draw(batch);
    }

    public void move(Vector3 vector3) {
        body.applyForceToCenter(
            new Vector2(
                (vector3.x - getX()) * GameSettings.SHIP_FORCE_RATIO,
                (vector3.y - getY()) * GameSettings.SHIP_FORCE_RATIO
            ),
            true
        );
    }
    public boolean needToShoot(float delta) {
        shootTimer += delta;
        if (shootTimer >= GameSettings.SHOOT_INTERVAL) {
            shootTimer = 0f;
            return true;
        }
        return false;
    }

    @Override
    public void hit() {
        hp -= 1;
        if (hp > 0) SoundManager.playPlayerHitSound();
    }

    public boolean isAlive() {
        return hp > 0;
    }
}
