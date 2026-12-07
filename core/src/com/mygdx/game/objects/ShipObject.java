package com.mygdx.game.objects;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.TimeUtils;
import com.mygdx.game.GameSettings;

public class ShipObject extends GameObject {

    private static final float SPEED_LIMIT = 10f;
    private long lastShotTime;
    private int livesLeft;

    public ShipObject(int x, int y, int width, int height, String texturePath, World world) {
        super(texturePath, x, y, width, height, GameSettings.SHIP_BIT, world);
        lastShotTime = TimeUtils.millis();
        livesLeft = 3;
        body.setLinearDamping(10);
    }

    @Override
    public void hit() {
        livesLeft -= 1;
    }

    public boolean isAlive() {
        return livesLeft > 0;
    }

    public int getLivesLeft() {
        return livesLeft;
    }

    public void move(Vector3 vector3) {
        float targetX = vector3.x * SCALE;
        float targetY = vector3.y * SCALE;

        float dx = targetX - body.getPosition().x;
        float dy = targetY - body.getPosition().y;

        Vector2 velocity = new Vector2(dx * SPEED_LIMIT, dy * SPEED_LIMIT);

        float maxSpeed = 15f;
        if (velocity.len() > maxSpeed) {
            velocity.setLength(maxSpeed);
        }

        body.setLinearVelocity(velocity);
    }

    public void stop() {
        body.setLinearVelocity(0, 0);
    }

    public boolean needToShoot() {
        if (TimeUtils.millis() - lastShotTime >= GameSettings.SHOOTING_COOL_DOWN) {
            lastShotTime = TimeUtils.millis();
            return true;
        }
        return false;
    }

    private void putInFrame() {
        if (getY() > (GameSettings.SCREEN_HEIGHT / 2f - height / 2f)) {
            setY(GameSettings.SCREEN_HEIGHT / 2 - height / 2);
        }
        if (getY() <= (height / 2f)) {
            setY(height / 2);
        }
        if (getX() < (-width / 2f)) {
            setX(GameSettings.SCREEN_WIDTH);
        }
        if (getX() > (GameSettings.SCREEN_WIDTH + width / 2f)) {
            setX(0);
        }
    }

    @Override
    public void draw(SpriteBatch batch) {
        putInFrame();
        super.draw(batch);
    }
}