package com.game.clicker;

import javax.swing.*;

/**
 * Main application class. Initializes the frame, logic, and UI builder.
 * This is the entry point of the application.
 */
public class ClickerAI {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            JFrame frame = new JFrame();

            GameLogic logic = new GameLogic();

            UIBuilder uiBuilder = new UIBuilder(frame, logic);
            uiBuilder.buildAndShow();
        });
    }
}