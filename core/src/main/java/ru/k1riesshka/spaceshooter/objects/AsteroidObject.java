package ru.k1riesshka.spaceshooter.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.physics.box2d.World;

import ru.k1riesshka.spaceshooter.utilities.SoundManager;

public class AsteroidObject extends TrashObject {
    private final Animation<TextureRegion> explodeAnimation;
    private float stateTime = 0f;

    private boolean isExploding = false;
    private boolean bodyDestroyed = false;
    public AsteroidObject(int width, int height, Texture texture, World world, Animation<TextureRegion> explodeAnimation) {
        super(width, height, texture, world);
        this.explodeAnimation = explodeAnimation;
    }
    @Override
    public void hit() {
        if (!isExploding) {
            isExploding = true;
            stateTime = 0f;
            this.x = getX();
            this.y = getY();
        }
        SoundManager.playHit();
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (isExploding) {
            TextureRegion currentFrame = explodeAnimation.getKeyFrame(stateTime, false);
            batch.draw(
                currentFrame,
                this.x - width / 2f,
                this.y - height / 2f,
                width / 2f,
                height / 2f,
                width,
                height,
                1f,
                1f,
                -90f
            );
        } else {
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
        }
    }

    public boolean isExploding() {
        return isExploding;
    }

    public boolean isBodyDestroyed() {
        return bodyDestroyed;
    }

    public void markBodyDestroyed() {
        this.bodyDestroyed = true;
    }

    public boolean isAnimationFinished() {
        return isExploding && explodeAnimation.isAnimationFinished(stateTime);
    }

    @Override
    public void update(float delta) {
        if (isExploding) {
            stateTime += delta;
        }
        else {
            rotation += rotationSpeed * delta;
        }
    }
}
