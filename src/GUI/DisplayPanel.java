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

    private static final int W = 40;      // width of one digit
    private static final int H = 70;      // height of one digit
    private static final int T = 8;       // thickness of a segment
    private static final int GAP = 22;    // space between digits (room for the dp)
    private static final int MARGIN = 15; // space around the row

    private static final Color ON = new Color(0xFF, 0x20, 0x20);
    private static final Color OFF = new Color(0x3A, 0x10, 0x10);

    private SegmentDisplay display;

    public DisplayPanel(SegmentDisplay display) {
        this.display = display;
        setBackground(Color.BLACK);
        int width = 2 * MARGIN + 6 * W + 5 * GAP;
        int height = 2 * MARGIN + H;
        setPreferredSize(new Dimension(width, height));
    }

    // Draw all six digits, left to right.
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int x = MARGIN;
        for (int i = 0; i < 6; i++) {
            drawDigit(g, x, MARGIN, display.getDigit(i));
            x += W + GAP;
        }
    }

    // Draw one digit at (x, y): fill each segment red if its bit is set,
    // dark grey if not.
    private void drawDigit(Graphics g, int x, int y, int pattern) {
        int half = H / 2;
        int side = half - T;   // length of a vertical segment

        // one rectangle per segment: {x, y, width, height}, in order a b c d e f g
        int[][] seg = {
                {x + T,     y,                W - 2 * T, T},     // a (bit 6)
                {x + W - T, y + T,            T,         side},  // b (bit 5)
                {x + W - T, y + half,         T,         side},  // c (bit 4)
                {x + T,     y + H - T,        W - 2 * T, T},     // d (bit 3)
                {x,         y + half,         T,         side},  // e (bit 2)
                {x,         y + T,            T,         side},  // f (bit 1)
                {x + T,     y + half - T / 2, W - 2 * T, T}      // g (bit 0)
        };

        for (int i = 0; i < 7; i++) {
            int bit = 6 - i;
            g.setColor(((pattern >> bit) & 1) == 1 ? ON : OFF);
            g.fillRect(seg[i][0], seg[i][1], seg[i][2], seg[i][3]);
        }

        // decimal point (bit 7)
        g.setColor(((pattern >> 7) & 1) == 1 ? ON : OFF);
        g.fillOval(x + W + 4, y + H - T, T, T);
    }
}