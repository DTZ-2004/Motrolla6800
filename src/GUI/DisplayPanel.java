package GUI;

import Hardware.*;
import java.awt.*;
import javax.swing.JPanel;

// COSC 3P92 Final Project - Phase 3
// Arya Trivedi and Dylan Zireva
//
// Draws the six 7-segment digits (plus decimal points) from SegmentDisplay.
// Segment positions in one digit:
//
//      aaa
//     f   b
//      ggg
//     e   c
//      ddd  .dp
//
// Pattern bits: 7 = dp, 6 = a, 5 = b, 4 = c, 3 = d, 2 = e, 1 = f, 0 = g
public class DisplayPanel extends JPanel {

    private SegmentDisplay display;

    public DisplayPanel(SegmentDisplay display) {
        this.display = display;
        // TODO: setPreferredSize, dark background
    }

    // Draw all six digits, left to right.
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
    }

    // Draw one digit at (x, y): fill each segment red if its bit is set,
    // dark grey if not.
    private void drawDigit(Graphics g, int x, int y, int pattern) {
    }
}