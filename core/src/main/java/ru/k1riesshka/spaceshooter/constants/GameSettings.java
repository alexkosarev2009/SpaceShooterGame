package ru.k1riesshka.spaceshooter.constants;

public class GameSettings {
    public static final int SCREEN_WIDTH = 720;
    public static final int SCREEN_HEIGHT = 1280;
    public static final float SCALE = 0.05f;
    public static final float STEP_TIME = 1f / 60;
    public static final int VELOCITY_ITERATIONS = 6;
    public static final int POSITION_ITERATIONS = 6;

    public static final int SHIP_WIDTH = 150;
    public static final int SHIP_HEIGHT = 150;
    public static final float SHIP_FORCE_RATIO = 10f;
    public static final float SHIP_LINEAR_DAMPING = 10f;
    public static final float TRASH_VELOCITY = 15f;

    public static final float STARTING_TRASH_APPEARANCE_COOL_DOWN = 1000f;
    public static final int TRASH_WIDTH = 140;
    public static final int TRASH_HEIGHT = 100;
    public static final int ASTEROID_WIDTH = 150;
    public static final int ASTEROID_HEIGHT = 150;
    public static final float BULLET_VELOCITY = 200f;
    public static final float SHOOT_INTERVAL = 0.5f;

    public static final int BULLET_WIDTH = 15;
    public static final int BULLET_HEIGHT = 45;

    public static final short TRASH_BIT = 1;
    public static final short SHIP_BIT = 2;
    public static final short BULLET_BIT = 4;

    public static final int SHIP_MAX_HP = 3;
    public static final int TRASH_MAX_HP = 1;
    public static final float BACKGROUND_SPEED = 0.1f;
}
