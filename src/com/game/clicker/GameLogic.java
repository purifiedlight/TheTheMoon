package com.game.clicker;

import com.game.clicker.models.Achievement;
import com.game.clicker.models.Star;
import com.game.clicker.models.Vehicle;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Handles all game state and logic, independent of the UI.
 */
public class GameLogic {

    // --- Game State ---
    private long score = 0;
    private long lastClickTime = 0;
    private int clicksCollected = 0;
    private boolean isCountingUp = true;
    public final List<Star> stars = new CopyOnWriteArrayList<>();
    private final Random random = new Random();
    private Vehicle ownedVehicle = Vehicle.NONE;
    private double currentSpeedMultiplier = 1.0;
    private int gasLevel = 0;
    private long pointsSinceLastGasConsumption = 0;

    // --- AI State ---
    private final LinkedList<Long> clickIntervals = new LinkedList<>();
    private Timer aiTimer;
    private long learnedClickInterval = 1000;
    private Timer starTimer;

    // --- Achievements ---
    private final List<Achievement> achievements = new ArrayList<>();
    public final Achievement achBelowZero, achBinary, achCar, achAirplane, achRocket, achMoon;

    // --- UI Callbacks ---
    private Consumer<Long> updateScoreLabelCallback;
    private Runnable updateVehicleUICallback;
    private Runnable updateProgressBarCallback;
    private Runnable repaintStarfallCallback;

    public GameLogic() {
        achBelowZero = new Achievement("Below Zero", "You reached a negative score!");
        achBinary = new Achievement("Binary Target", "Reach a score of exactly 256!");
        achCar = new Achievement("Car", "Reach a score of exactly 500 to unlock the car!");
        achAirplane = new Achievement("Airplane", "Reach a score of exactly 2000 to unlock the airplane!");
        achRocket = new Achievement("Rocket", "Reach a score of exactly 10,000 to unlock the rocket!");
        achMoon = new Achievement("Moon", "Reach a score of exactly 100,000 and win the game!");

        achievements.add(achBelowZero);
        achievements.add(achBinary);
        achievements.add(achCar);
        achievements.add(achAirplane);
        achievements.add(achRocket);
        achievements.add(achMoon);
    }

    // --- Getters for UI ---
    public long getScore() { return score; }
    public int getClicksCollected() { return clicksCollected; }
    public boolean isCountingUp() { return isCountingUp; }
    public Vehicle getOwnedVehicle() { return ownedVehicle; }
    public int getGasLevel() { return gasLevel; }
    public List<Achievement> getAchievements() { return achievements; }

    // --- Event Handlers ---
    public void handleManualClick() {
        clicksCollected++;
        score += (isCountingUp ? 1 : -1);
        notifyScoreUpdate();
        checkContinuousAchievements();

        if (lastClickTime != 0) {
            clickIntervals.add(System.currentTimeMillis() - lastClickTime);
        }
        lastClickTime = System.currentTimeMillis();
        notifyProgressBarUpdate();
    }

    public void handleStarClick(Point clickPoint) {
        Star clickedStar = null;
        for (Star star : stars) {
            if (star.getBounds().contains(clickPoint)) {
                clickedStar = star;
                break;
            }
        }

        if (clickedStar != null) {
            score += (isCountingUp ? 2000 : -2000);
            notifyScoreUpdate();
            stars.remove(clickedStar);
        }
    }

    public void trainAI() {
        if (clickIntervals.isEmpty()) {
            learnedClickInterval = 1000;
        } else {
            learnedClickInterval = (long) clickIntervals.stream().mapToLong(Long::longValue).average().orElse(1000.0);
        }
    }

    public void startAI() {
        if (aiTimer == null) {
            aiTimer = new Timer(0, e -> performAiAction());
        }
        int currentDelay = (int) (learnedClickInterval / currentSpeedMultiplier);
        if (currentDelay <= 0) currentDelay = 1;
        aiTimer.setDelay(currentDelay);
        aiTimer.setInitialDelay(currentDelay);
        aiTimer.start();
    }

    public void stopAI() {
        if (aiTimer != null) {
            aiTimer.stop();
        }
        clicksCollected = 0;
        lastClickTime = 0;
        clickIntervals.clear();
        notifyProgressBarUpdate();
    }

    public void setDirection(boolean countingUp) {
        isCountingUp = countingUp;
    }

    public void buyVehicle() {
        Vehicle toBuy = Vehicle.NONE;
        if (achRocket.unlocked && ownedVehicle.ordinal() < Vehicle.ROCKET.ordinal()) toBuy = Vehicle.ROCKET;
        else if (achAirplane.unlocked && ownedVehicle.ordinal() < Vehicle.AIRPLANE.ordinal()) toBuy = Vehicle.AIRPLANE;
        else if (achCar.unlocked && ownedVehicle.ordinal() < Vehicle.CAR.ordinal()) toBuy = Vehicle.CAR;

        if (toBuy != Vehicle.NONE) {
            ownedVehicle = toBuy;
            score = 0;
            gasLevel = ownedVehicle.maxGas;
            notifyScoreUpdate();
            notifyVehicleUIUpdate();
            if (ownedVehicle == Vehicle.ROCKET) {
                startStarfall();
            }
        }
    }

    public void toggleBoost(boolean isSelected) {
        if (isSelected && gasLevel > 0) {
            currentSpeedMultiplier = ownedVehicle.speedMultiplier;
        } else {
            currentSpeedMultiplier = 1.0;
        }
        if (aiTimer != null && aiTimer.isRunning()) {
            startAI();
        }
        notifyVehicleUIUpdate();
    }

    public void refuel() {
        if (score >= ownedVehicle.refuelCost && gasLevel < ownedVehicle.maxGas) {
            score -= ownedVehicle.refuelCost;
            gasLevel = ownedVehicle.maxGas;
            notifyScoreUpdate();
            notifyVehicleUIUpdate();
        }
    }

    private void performAiAction() {
        long scoreChange = isCountingUp ? 1 : -1;
        score += scoreChange;

        if (currentSpeedMultiplier > 1.0) {
            pointsSinceLastGasConsumption += Math.abs(scoreChange);
            if (pointsSinceLastGasConsumption >= ownedVehicle.gasConsumptionRate) {
                gasLevel--;
                pointsSinceLastGasConsumption = 0;
                if (gasLevel <= 0) {
                    toggleBoost(false);
                }
            }
        }

        notifyScoreUpdate();
        notifyVehicleUIUpdate();
        checkContinuousAchievements();
    }

    // --- Achievement Logic ---
    private void checkContinuousAchievements() {
        checkAndUnlock(achBelowZero, -1, ach -> score < 0, ach -> unlockAchievement(ach, null));
    }

    public boolean checkAndUnlock(Achievement achievement, long targetScore, Consumer<Achievement> onUnlock) {
        return checkAndUnlock(achievement, targetScore, ach -> score == ach, onUnlock);
    }

    public boolean checkAndUnlock(Achievement achievement, long targetScore, java.util.function.Predicate<Long> condition, Consumer<Achievement> onUnlock) {
        if (!achievement.unlocked && condition.test(targetScore)) {
            onUnlock.accept(achievement);
            return true;
        }
        return false;
    }

    public void unlockAchievement(Achievement ach, Component parent) {
        if (ach.unlocked) return;
        ach.unlocked = true;
        JOptionPane.showMessageDialog(parent, "Achievement Unlocked!\n\n" + ach.name + "\n" + ach.description, "New Achievement!", JOptionPane.INFORMATION_MESSAGE);
    }

    private void startStarfall() {
        if (starTimer != null && starTimer.isRunning()) return;
        starTimer = new Timer(30, e -> {
            if (random.nextInt(15) == 0) {
                int x = random.nextInt(400);
                int size = random.nextInt(20) + 15;
                int speed = random.nextInt(4) + 2;
                stars.add(new Star(x, -size, size, speed));
            }

            List<Star> toRemove = new ArrayList<>();
            for (Star star : stars) {
                star.y += star.speed;
                if (star.y > 800) {
                    toRemove.add(star);
                }
            }
            stars.removeAll(toRemove);
            notifyRepaint();
        });
        starTimer.start();
    }

    public void stopTimers() {
        if (aiTimer != null) aiTimer.stop();
        if (starTimer != null) starTimer.stop();
    }

    // --- Notifiers for UI updates ---
    private void notifyScoreUpdate() {
        if (updateScoreLabelCallback != null) updateScoreLabelCallback.accept(score);
    }
    private void notifyVehicleUIUpdate() {
        if (updateVehicleUICallback != null) updateVehicleUICallback.run();
    }
    private void notifyProgressBarUpdate() {
        if (updateProgressBarCallback != null) updateProgressBarCallback.run();
    }
    private void notifyRepaint() {
        if (repaintStarfallCallback != null) repaintStarfallCallback.run();
    }

    // --- Setters for Callbacks ---
    public void setUpdateScoreLabelCallback(Consumer<Long> callback) { this.updateScoreLabelCallback = callback; }
    public void setUpdateVehicleUICallback(Runnable callback) { this.updateVehicleUICallback = callback; }
    public void setUpdateProgressBarCallback(Runnable callback) { this.updateProgressBarCallback = callback; }
    public void setRepaintStarfallCallback(Runnable callback) { this.repaintStarfallCallback = callback; }
}