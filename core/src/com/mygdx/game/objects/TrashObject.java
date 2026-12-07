package com.mygdx.game.objects;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.mygdx.game.GameSettings;

import java.util.Random;

public class TrashObject extends GameObject {

    private static final int paddingHorizontal = 30;
    private int livesLeft;
    private int scoreValue;

    public TrashObject(int width, int height, String texturePath, World world, int lives, int score, float velocity) {
        super(
                texturePath,
                width / 2 + paddingHorizontal + (new Random()).nextInt((GameSettings.SCREEN_WIDTH - 2 * paddingHorizontal - width)),
                GameSettings.SCREEN_HEIGHT + height / 2,
                width,
                height,
                GameSettings.TRASH_BIT,
                world
        );
        this.livesLeft = lives;
        this.scoreValue = score;
        body.setLinearVelocity(new Vector2(0, -velocity * SCALE));
    }

    public TrashObject(int width, int height, String texturePath, World world) {
        this(width, height, texturePath, world, 1, 100, GameSettings.TRASH_VELOCITY);
    }

    public boolean isInFrame() {
        return getY() + height / 2 > 0;
    }

    @Override
    public void hit() {
        livesLeft -= 1;
    }

    public boolean isAlive() {
        return livesLeft > 0;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    @Override
    public void dispose() {
        super.dispose();
        body.getWorld().destroyBody(body);
    }
}