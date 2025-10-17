package com.game.clicker;

import com.game.clicker.models.Achievement;
import com.game.clicker.models.Vehicle;
import com.game.clicker.ui.StarfallPanel;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Builds and wires the entire user interface based on the detailed sketch.
 */
public class UIBuilder {

    private final JFrame frame;
    private final GameLogic logic;

    private JLabel scoreLabel;
    private JButton clickButton, startStopButton, leftDirectionButton, rightDirectionButton, achievementsButton, buyVehicleButton, refuelButton;
    private JToggleButton boostButton;
    private JProgressBar trainingProgressBar, gasProgressBar;
    private JPanel vehicleControlPanel, vehicleCardPanel, mainPanel, vehicleContainerPanel;
    private StarfallPanel starfallPanel;
    private CardLayout vehicleCardLayout;

    private static final int CLICKS_TO_COLLECT = 5;
    private static final Color COLOR_BACKGROUND = new Color(30, 30, 40);
    private static final Color COLOR_BUTTON = new Color(25, 60, 150);
    private static final Color COLOR_BUTTON_ACTIVE = new Color(220, 120, 20);
    private static final Color COLOR_TEXT = Color.WHITE;
    private static final Color COLOR_PROGRESS_BAR = new Color(50, 100, 200);

    public UIBuilder(JFrame frame, GameLogic logic) {
        this.frame = frame;
        this.logic = logic;
    }

    public void buildAndShow() {
        buildUI();
        registerLogicCallbacks();
        frame.setVisible(true);
    }

    private void buildUI() {
        frame.setTitle("To The Moon!");
        frame.setResizable(false);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = (int) (screenSize.width / 4.5);
        int height = (int) (screenSize.height / 1.8);
        frame.setSize(width, height);
        frame.setLocationRelativeTo(null);

        JLayeredPane layeredPane = new JLayeredPane();
        frame.setContentPane(layeredPane);

        JPanel backgroundPanel = new JPanel();
        backgroundPanel.setBackground(COLOR_BACKGROUND);
        backgroundPanel.setBounds(0, 0, width, height);
        layeredPane.add(backgroundPanel, Integer.valueOf(0));

        starfallPanel = new StarfallPanel(logic.stars);
        starfallPanel.setBounds(0, 0, width, height);
        layeredPane.add(starfallPanel, Integer.valueOf(1));

        mainPanel = new JPanel(null);
        mainPanel.setOpaque(false);
        mainPanel.setBounds(0, 0, width, height);
        layeredPane.add(mainPanel, Integer.valueOf(2));

        int componentWidthLg = 300;
        int componentWidthMd = 100;
        int componentWidthSm = 180;
        int centerX = (width / 2);

        // --- Score Panel ---
        int scorePanelHeight = 80;
        JPanel scorePanel = new JPanel(new BorderLayout());
        scorePanel.setOpaque(false);
        scoreLabel = new JLabel("<html><center>Score<br>" + logic.getScore() + "</center></html>", SwingConstants.CENTER);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 40));
        scoreLabel.setForeground(COLOR_TEXT);
        scorePanel.add(scoreLabel);
        scorePanel.setBounds(centerX - (componentWidthLg / 2), 50, componentWidthLg, scorePanelHeight);
        mainPanel.add(scorePanel);

        // --- Achievements Button ---
        int achievementsButtonHeight = 40;
        achievementsButton = createStyledButton("Achievements");
        achievementsButton.setFont(new Font("Arial", Font.BOLD, 14));
        achievementsButton.setBounds(centerX - (componentWidthMd / 2) - 20, 150, componentWidthMd + 40, achievementsButtonHeight);
        mainPanel.add(achievementsButton);

        // --- Speed Button ---
        int speedButtonHeight = 50;
        clickButton = createStyledButton("Speed");
        clickButton.setFont(new Font("Arial", Font.BOLD, 16));
        clickButton.setBounds(centerX - (componentWidthMd / 2), 280, componentWidthMd, speedButtonHeight);
        mainPanel.add(clickButton);

        // --- Progress Bar ---
        int progressBarHeight = 30;
        trainingProgressBar = new JProgressBar(0, CLICKS_TO_COLLECT);
        styleProgressBar(trainingProgressBar);
        trainingProgressBar.setBounds(centerX - (componentWidthLg / 2), 350, componentWidthLg, progressBarHeight);
        mainPanel.add(trainingProgressBar);
        updateProgressBar();

        // --- AI Controls ---
        int aiControlPanelHeight = 45;
        JPanel aiControlPanel = new JPanel(new BorderLayout(8, 0));
        aiControlPanel.setOpaque(false);
        leftDirectionButton = createStyledButton("<");
        leftDirectionButton.setFont(new Font("Arial", Font.BOLD, 14));
        leftDirectionButton.setPreferredSize(new Dimension(aiControlPanelHeight, aiControlPanelHeight));
        startStopButton = createStyledButton("Start");
        startStopButton.setFont(new Font("Arial", Font.BOLD, 14));
        startStopButton.setEnabled(false);
        rightDirectionButton = createStyledButton(">");
        rightDirectionButton.setFont(new Font("Arial", Font.BOLD, 14));
        rightDirectionButton.setPreferredSize(new Dimension(aiControlPanelHeight, aiControlPanelHeight));
        aiControlPanel.add(leftDirectionButton, BorderLayout.WEST);
        aiControlPanel.add(startStopButton, BorderLayout.CENTER);
        aiControlPanel.add(rightDirectionButton, BorderLayout.EAST);
        updateDirectionButtonsState();
        aiControlPanel.setBounds(centerX - (componentWidthSm / 2), 400, componentWidthSm, aiControlPanelHeight);
        mainPanel.add(aiControlPanel);

        // --- Vehicle Menu ---
        vehicleContainerPanel = new JPanel(new BorderLayout());
        vehicleContainerPanel.setOpaque(false);
        TitledBorder titledBorder = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.GRAY), "");
        titledBorder.setTitleColor(Color.WHITE);
        titledBorder.setTitleJustification(TitledBorder.CENTER);
        titledBorder.setTitleFont(new Font("Arial", Font.BOLD, 16));
        vehicleContainerPanel.setBorder(BorderFactory.createCompoundBorder(
            titledBorder,
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        vehicleContainerPanel.setBounds(centerX - (componentWidthLg / 2) - 20, 600, componentWidthLg + 40, 100);
        mainPanel.add(vehicleContainerPanel);

        vehicleCardLayout = new CardLayout();
        vehicleCardPanel = new JPanel(vehicleCardLayout);
        vehicleCardPanel.setOpaque(false);
        vehicleContainerPanel.add(vehicleCardPanel, BorderLayout.CENTER);

        // --- Card 1: The "Buy Vehicle" Button View ---
        buyVehicleButton = createStyledButton("");
        buyVehicleButton.setFont(new Font("Arial", Font.BOLD, 20));
        JPanel buyPanel = new JPanel(new GridBagLayout());
        buyPanel.setOpaque(false);
        GridBagConstraints gbcBuy = new GridBagConstraints();
        gbcBuy.fill = GridBagConstraints.BOTH;
        gbcBuy.weightx = 1.0;
        gbcBuy.weighty = 1.0;
        gbcBuy.insets = new Insets(2, 2, 2, 2);
        buyPanel.add(buyVehicleButton, gbcBuy);

        // --- Card 2: The "Vehicle Controls" View ---
        vehicleControlPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        vehicleControlPanel.setOpaque(false);
        boostButton = new JToggleButton("Boost");
        styleToggleButton(boostButton);
        boostButton.setFont(new Font("Arial", Font.BOLD, 14));
        gasProgressBar = new JProgressBar(0, 1);
        styleProgressBar(gasProgressBar);
        gasProgressBar.setString("Fuel");
        refuelButton = createStyledButton("Refuel");
        refuelButton.setFont(new Font("Arial", Font.PLAIN, 12));
        vehicleControlPanel.add(boostButton);
        vehicleControlPanel.add(gasProgressBar);
        vehicleControlPanel.add(refuelButton);
        
        // --- Card 3: The initial empty view ---
        JPanel emptyPanel = new JPanel(new GridBagLayout());
        emptyPanel.setOpaque(false);
        JLabel noneLabel = new JLabel("No Vehicle");
        noneLabel.setFont(new Font("Arial", Font.BOLD, 24));
        noneLabel.setForeground(Color.GRAY);
        emptyPanel.add(noneLabel);

        // --- Add all views as cards to the panel ---
        vehicleCardPanel.add(emptyPanel, "EMPTY");
        vehicleCardPanel.add(buyPanel, "BUY");
        vehicleCardPanel.add(vehicleControlPanel, "CONTROL");

        addListeners();
    }

    private void registerLogicCallbacks() {
        logic.setUpdateScoreLabelCallback(this::updateScoreLabel);
        logic.setUpdateVehicleUICallback(this::updateVehicleUI);
        logic.setUpdateProgressBarCallback(this::updateProgressBar);
        logic.setRepaintStarfallCallback(frame::repaint);
    }

    public void updateScoreLabel(long newScore) {
        scoreLabel.setText("<html><center>Score<br>" + newScore + "</center></html>");
    }

    public void updateAiStatusLabel(String text) {
    }

    public void updateProgressBar() {
        int clicks = logic.getClicksCollected();
        trainingProgressBar.setValue(clicks);
        trainingProgressBar.setString(clicks + "/" + CLICKS_TO_COLLECT);
    }

    public void updateVehicleUI() {
        Vehicle vehicle = logic.getOwnedVehicle();
        if (vehicle == Vehicle.NONE) return;

        // --- Boost Button Styling ---
        boostButton.setText(vehicle.name());
        if (boostButton.isSelected() && logic.getGasLevel() > 0) {
            boostButton.setBackground(COLOR_BUTTON_ACTIVE);
        } else {
            boostButton.setBackground(COLOR_BUTTON);
        }
        
        // --- Other Controls ---
        gasProgressBar.setMaximum(vehicle.maxGas);
        gasProgressBar.setValue(logic.getGasLevel());
        gasProgressBar.setString("Fuel: " + logic.getGasLevel() + "/" + vehicle.maxGas);

        refuelButton.setText("Refuel (" + vehicle.refuelCost + ")");
        refuelButton.setEnabled(logic.getScore() >= vehicle.refuelCost && logic.getGasLevel() < vehicle.maxGas);

        boostButton.setEnabled(logic.getGasLevel() > 0 || boostButton.isSelected());

        if (logic.getGasLevel() <= 0 && boostButton.isSelected()) {
            boostButton.setSelected(false);
            logic.toggleBoost(false);
            boostButton.setBackground(COLOR_BUTTON);
        }
    }

    private void addListeners() {
        mainPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                logic.handleStarClick(e.getPoint());
            }
        });

        clickButton.addActionListener(e -> {
            logic.handleManualClick();
            if (logic.getClicksCollected() >= CLICKS_TO_COLLECT) {
                logic.trainAI();
                startStopButton.setEnabled(true);
                clickButton.setEnabled(false);
            }
        });

        startStopButton.addActionListener(e -> {
            if (startStopButton.getText().equals("Stop")) {
                logic.stopAI();
                checkAchievementsOnStop();
                clickButton.setEnabled(true);
                startStopButton.setText("Start");
                startStopButton.setEnabled(false);
                updateDirectionButtonsState();
                if (boostButton.isSelected()) boostButton.doClick();
            } else {
                logic.startAI();
                startStopButton.setText("Stop");
                // Direction buttons remain enabled
            }
        });

        leftDirectionButton.addActionListener(e -> {
            logic.setDirection(false);
            updateDirectionButtonsState();
        });

        rightDirectionButton.addActionListener(e -> {
            logic.setDirection(true);
            updateDirectionButtonsState();
        });

        buyVehicleButton.addActionListener(e -> {
            logic.buyVehicle();
            vehicleContainerPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            vehicleCardLayout.show(vehicleCardPanel, "CONTROL");
            updateVehicleUI();
        });

        boostButton.addActionListener(e -> {
            logic.toggleBoost(boostButton.isSelected());
            updateVehicleUI();
        });

        refuelButton.addActionListener(e -> logic.refuel());

        achievementsButton.addActionListener(e -> showAchievements());
    }

    private void updateDirectionButtonsState() {
        rightDirectionButton.setEnabled(!logic.isCountingUp());
        leftDirectionButton.setEnabled(logic.isCountingUp());
    }

    private void checkAchievementsOnStop() {
        logic.checkAndUnlock(logic.achBinary, 256, ach -> logic.unlockAchievement(ach, frame));
        logic.checkAndUnlock(logic.achCar, 500, this::unlockVehicleAchievement);
        logic.checkAndUnlock(logic.achAirplane, 2000, this::unlockVehicleAchievement);
        logic.checkAndUnlock(logic.achRocket, 10000, this::unlockVehicleAchievement);
        if (logic.checkAndUnlock(logic.achMoon, 100000, ach -> logic.unlockAchievement(ach, frame))) {
            handleGameWin();
        }
    }

    private void unlockVehicleAchievement(Achievement ach) {
        logic.unlockAchievement(ach, frame);
        if (ach == logic.achCar) buyVehicleButton.setText("Buy Car (500)");
        if (ach == logic.achAirplane) buyVehicleButton.setText("Buy Airplane (2000)");
        if (ach == logic.achRocket) buyVehicleButton.setText("Buy Rocket (10,000)");
        vehicleCardLayout.show(vehicleCardPanel, "BUY");
    }

    private void handleGameWin() {
        JOptionPane.showMessageDialog(frame, "Congratulations! You reached the Moon and won the game!", "VICTORY!", JOptionPane.INFORMATION_MESSAGE);
        logic.stopTimers();
        frame.dispose();
    }

    private void showAchievements() {
        StringBuilder text = new StringBuilder("<html><h2>List of Achievements</h2><body style='width: 300px;'><ul>");
        for (Achievement ach : logic.getAchievements()) {
            String status = ach.unlocked ? "<b>(<font color='green'>UNLOCKED</font>)</b>" : "<i>(LOCKED)</i>";
            text.append("<li><b>").append(ach.name).append("</b> ").append(status).append(": ").append(ach.description).append("</li>");
        }
        text.append("</ul></body></html>");
        JOptionPane.showMessageDialog(frame, new JLabel(text.toString()), "Achievements", JOptionPane.PLAIN_MESSAGE);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(COLOR_BUTTON);
        button.setForeground(COLOR_TEXT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return button;
    }

    private void styleToggleButton(JToggleButton button) {
        button.setBackground(COLOR_BUTTON);
        button.setForeground(COLOR_TEXT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
    }

    private void styleProgressBar(JProgressBar progressBar) {
        progressBar.setStringPainted(true);
        progressBar.setForeground(COLOR_PROGRESS_BAR);
        progressBar.setBackground(COLOR_BACKGROUND.darker());
        progressBar.setBorderPainted(false);
    }
}