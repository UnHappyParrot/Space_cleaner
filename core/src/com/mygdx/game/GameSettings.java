package com.mygdx.game;

public class GameSettings {
    public static final int SCREEN_WIDTH = 720;
    public static final int SCREEN_HEIGHT = 1280;

    public static final float STEP_TIME = 1f / 60;
    public static final int VELOCITY_ITERATIONS = 6;
    public static final int POSITION_ITERATIONS = 6;

    public static final int SHIP_WIDTH = 150;
    public static final int SHIP_HEIGHT = 150;
    public static final float SHIP_FORCE_RATIO = 10;

    public static final int TRASH_WIDTH = 140;
    public static final int TRASH_HEIGHT = 100;
    public static final float TRASH_VELOCITY = 150;

    public static final int ASTEROID_WIDTH = 180;
    public static final int ASTEROID_HEIGHT = 180;
    public static final float ASTEROID_VELOCITY = 100;
    public static final int ASTEROID_LIVES = 3;
    public static final int ASTEROID_SCORE = 300;

    public static final int BULLET_WIDTH = 15;
    public static final int BULLET_HEIGHT = 45;
    public static final float BULLET_VELOCITY = 200;

    public static final long STARTING_TRASH_APPEARANCE_COOL_DOWN = 2000;

    public static final long SHOOTING_COOL_DOWN = 1000;

    public static final short TRASH_BIT = 1;
    public static final short SHIP_BIT = 2;
    public static final short BULLET_BIT = 4;
}