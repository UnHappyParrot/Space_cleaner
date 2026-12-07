package com.mygdx.game.objects;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.mygdx.game.GameSettings;

public class BulletObject extends GameObject {

    private boolean wasHit;

    public BulletObject(int x, int y, int width, int height, String texturePath, World world) {
        super(texturePath, x, y, width, height, GameSettings.BULLET_BIT, world);
        wasHit = false;
        body.setLinearVelocity(new Vector2(0, GameSettings.BULLET_VELOCITY * SCALE));
        body.setBullet(true);
    }

    @Override
    public void hit() {
        wasHit = true;
    }

    public boolean hasToBeDestroyed() {
        return wasHit || (getY() - height / 2 > GameSettings.SCREEN_HEIGHT);
    }

    @Override
    public void dispose() {
        super.dispose();
        body.getWorld().destroyBody(body);
    }
}