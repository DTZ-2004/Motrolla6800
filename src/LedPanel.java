import java.awt.Graphics;
import javax.swing.JPanel;

// COSC 3P92 Final Project - Phase ev// Arya Trivedi and Dylan Zeriva
//
// Draws the 8 LEDs (custom output) as a row of circles:
// bright green when on, dark when off. LED 0 is the leftmost (bit 7).
public class LedPanel extends JPanel {

    private LedBar leds;

    public LedPanel(LedBar leds) {
        this.leds = leds;
        // TODO: setPreferredSize
    }

    // Draw 8 circles, using leds.isOn(i) to pick the colour.
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
    }
}
