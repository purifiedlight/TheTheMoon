package com.game.clicker.models;

import java.awt.Rectangle;

/**
 * Represents a single star in the starfall animation.
 */
public class Star {
    public int x, y, size, speed;

    public Star(int x, int y, int size, int speed) {
        this.x = x;
        this.y = y;
        this.size = size;
        this.speed = speed;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, size, size);
    }
}