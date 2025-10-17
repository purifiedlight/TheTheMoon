package com.game.clicker.models;

/**
 * Represents a single achievement in the game.
 */
public class Achievement {
    public final String name;
    public final String description;
    public boolean unlocked;

    public Achievement(String name, String description) {
        this.name = name;
        this.description = description;
        this.unlocked = false;
    }
}