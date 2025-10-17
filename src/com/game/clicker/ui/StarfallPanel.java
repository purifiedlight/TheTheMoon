package com.game.clicker.ui;

import com.game.clicker.models.Star;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * A panel responsible for drawing the falling stars animation.
 */
public class StarfallPanel extends JPanel {

    private final List<Star> stars;

    public StarfallPanel(List<Star> stars) {
        this.stars = stars;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        try {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(Color.YELLOW);

            for (Star star : stars) {
                drawStar(g2d, star.x, star.y, star.size);
            }
        } finally {
            g2d.dispose();
        }
    }

    private void drawStar(Graphics2D g2d, int x, int y, int size) {
        int outerRadius = size / 2;
        int innerRadius = size / 4;
        int numPoints = 5;

        int centerX = x + outerRadius;
        int centerY = y + outerRadius;

        Polygon starPolygon = new Polygon();
        double angleStep = Math.PI / numPoints;

        for (int i = 0; i < 2 * numPoints; i++) {
            double radius = (i % 2 == 0) ? outerRadius : innerRadius;
            double angle = (i * angleStep) - (Math.PI / 2);

            int pointX = (int) (centerX + radius * Math.cos(angle));
            int pointY = (int) (centerY + radius * Math.sin(angle));
            starPolygon.addPoint(pointX, pointY);
        }

        g2d.fill(starPolygon);
    }
}