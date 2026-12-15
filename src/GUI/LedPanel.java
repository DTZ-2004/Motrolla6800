package GUI;

import Hardware.LedBar;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

// COSC 3P92 Final Project - Phase 3
// Arya Trivedi and Dylan Zireva
//
// Draws the 8 LEDs (custom output) as a row of circles:
// bright green when on, dark when off. LED 0 is the leftmost (bit 7).
public class LedPanel extends JPanel {

    private static final int SIZE = 26;   // diameter of one LED
    private static final int GAP = 12;    // space between LEDs
    private static final int MARGIN = 10; // space around the row

    private static final Color ON = new Color(0x39, 0xFF, 0x14);
    private static final Color OFF = new Color(0x1E, 0x3A, 0x1E);
    private static final Color RIM = new Color(0x55, 0x55, 0x55);

    private LedBar leds;

    public LedPanel(LedBar leds) {
        this.leds = leds;
        setBackground(Color.BLACK);
        int width = 2 * MARGIN + 8 * SIZE + 7 * GAP;
        int height = 2 * MARGIN + SIZE;
        setPreferredSize(new Dimension(width, height));
    }

    // Draw 8 circles, using leds.isOn(i) to pick the colour.
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // centre the row if the panel is wider than it needs to be
        int rowWidth = 8 * SIZE + 7 * GAP;
        int x = (getWidth() - rowWidth) / 2;
        int y = (getHeight() - SIZE) / 2;

        for (int i = 0; i < 8; i++) {
            g2.setColor(leds.isOn(i) ? ON : OFF);
            g2.fillOval(x, y, SIZE, SIZE);
            g2.setColor(RIM);
            g2.drawOval(x, y, SIZE, SIZE);
            x += SIZE + GAP;
        }
    }
}
