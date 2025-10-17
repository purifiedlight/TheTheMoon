package com.game.clicker.models;

/**
 * Enum representing player vehicles with their specific stats encapsulated.
 */
public enum Vehicle {
    NONE(0, 0, 1.0, Integer.MAX_VALUE),
    CAR(5, 250, 5.0, 100),
    AIRPLANE(10, 1000, 10.0, 250),
    ROCKET(20, 5000, 25.0, 1000);

    public final int maxGas;
    public final int refuelCost;
    public final double speedMultiplier;
    public final int gasConsumptionRate;

    Vehicle(int maxGas, int refuelCost, double speedMultiplier, int gasConsumptionRate) {
        this.maxGas = maxGas;
        this.refuelCost = refuelCost;
        this.speedMultiplier = speedMultiplier;
        this.gasConsumptionRate = gasConsumptionRate;
    }
}