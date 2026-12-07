package com.mygdx.game.views;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;

public class View implements Disposable {

    public float x;
    public float y;
    public float width;
    public float height;

    public View(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public View(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public boolean isHit(float tx, float ty) {
        float padding = 20;
        return tx >= x - padding && tx <= x + width + padding && ty >= y - padding && ty <= y + height + padding;
    }

    public void draw(SpriteBatch batch) {
    }

    @Override
    public void dispose() {
    }
}