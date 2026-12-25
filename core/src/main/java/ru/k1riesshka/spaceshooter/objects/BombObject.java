package ru.k1riesshka.spaceshooter.objects;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.physics.box2d.World;

public class BombObject extends AsteroidObject {
    private float pulseTimer = 0f;
    private boolean detonated = false;

    public BombObject(int width, int height, Texture texture, World world, Animation<TextureRegion> explodeAnimation) {
        super(width, height, texture, world, explodeAnimation);
        this.hp = 1;
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        pulseTimer += delta * 10f;
    }

    public boolean hasDetonated() {
        return detonated;
    }

    public void markDetonated() {
        this.detonated = true;
    }

    @Override
    public void draw(SpriteBatch batch) {
        if (!isExploding()) {
            float pulse = (MathUtils.sin(pulseTimer) + 1f) / 2f;
            batch.setColor(1f, 1f - 0.75f * pulse, 1f - 0.75f * pulse, 1f);
        }

        super.draw(batch);
        batch.setColor(1f, 1f, 1f, 1f);
    }
}
