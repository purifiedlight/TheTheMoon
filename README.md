# Clicker AI: To The Moon!

A simple "clicker" game built in Java with a Swing GUI. The player trains a simple AI by repeatedly clicking, which then learns their speed and takes over the clicking for them. The goal is to achieve a high enough score to purchase better vehicles and ultimately "fly to the Moon."

## 📦 Project Description

The application demonstrates the separation of game logic from the user interface. The player first clicks manually to "teach" the AI their rhythm. After training, they can start the automatic clicking. By earning points, they unlock new vehicles that accelerate game progress through a "boost" mechanic and fuel consumption. The final goal is to reach a score of 100,000.

## ✅ Features

### 1. AI Training & Automation
- The player must click the "Speed" button 5 times to train the AI.
- The AI learns the average interval between clicks.
- The player can start or stop the automatic clicking.
- It's possible to choose the score counting direction (up or down).

### 2. Progression and Vehicles
- Reaching specific score milestones unlocks achievements.
- Unlocked achievements allow the purchase of vehicles: **Car**, **Airplane**, and **Rocket**.
- Each vehicle has its own speed multiplier ("boost") and fuel tank.

### 3. Fuel & Boost Management
- The player can activate a "boost" to accelerate the AI's score generation.
- An active boost gradually consumes fuel.
- Fuel can be refilled in exchange for a portion of the current score.

### 4. Achievements System
- The game includes several achievements for different milestones (e.g., reaching a score of 256, 500, or a negative score).
- A list of all achievements and their status (unlocked/locked) can be viewed at any time.

### 5. Bonus Minigame
- After purchasing the Rocket, a falling stars animation begins.
- Clicking on a falling star grants the player a large score bonus.

## ⚙️ Tech Stack

- **Language:** Java
- **GUI Framework:** Java Swing (with Nimbus Look and Feel)
- **Key Concepts:**
    - Object-Oriented Programming (OOP)
    - Logic/UI Separation
    - Event Handling
    - Basic AI Logic (Learning & Automation)
    - Threads (Swing Timers, Event Dispatch Thread)