package ru.k1riesshka.spaceshooter.utilities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.math.MathUtils;
import ru.k1riesshka.spaceshooter.constants.GameResources;

public class SoundManager {
    private static Sound shootSound;
    private static Sound hitSound;
    private static Sound playerHitSound;
    private static Sound playerDieSound;

    private static float volume = 1f;
    private static long lastHitTime = 0;

    public static void load() {
        shootSound = Gdx.audio.newSound(Gdx.files.internal(GameResources.SHOOT_SFX_PATH));
        hitSound = Gdx.audio.newSound(Gdx.files.internal(GameResources.HIT_SFX_PATH));
        playerHitSound = Gdx.audio.newSound(Gdx.files.internal(GameResources.PLAYER_HIT_SFX_PATH));
        playerDieSound = Gdx.audio.newSound(Gdx.files.internal(GameResources.PLAYER_DIE_SFX_PATH));
    }

    public static void playShoot() {
        if (volume > 0 && shootSound != null) {
            shootSound.play(volume * 0.4f);
        }
    }

    public static void playHit() {
        if (volume > 0 && hitSound != null) {
            long now = System.currentTimeMillis();
            if (now - lastHitTime > 45) {
                float pitch = MathUtils.random(0.94f, 1.06f);
                hitSound.play(volume * 0.5f, pitch, 0f);
                lastHitTime = now;
            }
        }
    }

    public static void playPlayerDieSound() {
        if (volume > 0 && playerDieSound != null) {
            float pitch = MathUtils.random(0.85f, 1.15f);
            playerDieSound.play(volume * 0.8f, pitch, 0f);
        }
    }

    public static void setSoundsOn(boolean isOn) {
        volume = isOn ? 1f : 0f;
    }

    public static void dispose() {
        if (shootSound != null) shootSound.dispose();
        if (hitSound != null) hitSound.dispose();
        if (playerDieSound != null) playerDieSound.dispose();
    }

    public static void playPlayerHitSound() {
        if (volume > 0 && playerHitSound != null) {
            float pitch = MathUtils.random(0.85f, 1.15f);
            playerHitSound.play(volume * 0.8f, pitch, 0f);
        }
    }
}
