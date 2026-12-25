package ru.k1riesshka.spaceshooter.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;

import ru.k1riesshka.spaceshooter.constants.GameSettings;

public class BulletObject extends GameObject {
    private boolean wasHit;
    public BulletObject(Texture texture, int x, int y, int width, int height, World world) {
        super(texture, x, y, width, height, GameSettings.BULLET_BIT, world);
        body.setBullet(true);
        body.setLinearVelocity(new Vector2(0, GameSettings.BULLET_VELOCITY));
        wasHit = false;
    }

    public boolean hasToBeDestroyed() {
        return wasHit || (getY() - height / 2 > GameSettings.SCREEN_HEIGHT);
    }

    public boolean isTooFar(ShipObject shipObject) {
        return Math.abs(shipObject.getY() - getY()) > 500;
    }

    @Override
    public void hit() {
        wasHit = true;
    }
}
