package ru.k1riesshka.spaceshooter.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;

import java.util.Random;

import ru.k1riesshka.spaceshooter.constants.GameSettings;

public class TrashObject extends GameObject {

    private static int paddingHorizontal = 30;
    private int hp;
    public TrashObject(int width, int height, Texture texture, World world) {
        super(
            texture,
            width / 2 + paddingHorizontal + (new Random()).nextInt((GameSettings.SCREEN_WIDTH - 2 * paddingHorizontal - width)),
            GameSettings.SCREEN_HEIGHT + height / 2,
            width, height,
            GameSettings.TRASH_BIT,
            world
        );
        hp = 1;
        body.setLinearVelocity(new Vector2(0, -GameSettings.TRASH_VELOCITY));
    }

    public boolean isInFrame() {
        return getY() + height / 2 > 0;
    }

    @Override
    public void hit() {
        hp -= 1;
    }

    public boolean isDestroyed() {
        return this.hp <= 0;
    }
}
