package ru.k1riesshka.spaceshooter.utilities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Animator {
    public static Animation<TextureRegion> loadAnimation(Texture sheet, int frameCount, float frameDuration) {
        sheet.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        TextureRegion[][] tmp = TextureRegion.split(
            sheet,
            sheet.getWidth() / frameCount,
            sheet.getHeight()
        );

        TextureRegion[] frames = new TextureRegion[frameCount];
        for (int j = 0; j < frameCount; j++) {
            frames[j] = tmp[0][j];
        }
        return new Animation<>(frameDuration, frames);
    }

}
