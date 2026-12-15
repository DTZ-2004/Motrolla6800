package GUI;

import Hardware.*;
import javax.swing.JPanel;

// COSC 3P92 Final Project - Phase 3
// Arya Trivedi and Dylan Zeriva
//
// The four arrow buttons (custom input), arranged like a D-pad:
//
//          [ ^ ]
//    [ < ]       [ > ]
//          [ v ]
//
// Each button calls arrows.press(ArrowButtons.UP / DOWN / LEFT / RIGHT),
// which latches the button and raises IRQ.
public class ArrowPanel extends JPanel {

    private ArrowButtons arrows;

    public ArrowPanel(ArrowButtons arrows) {
        this.arrows = arrows;
        // TODO: BorderLayout or GridBagLayout with 4 JButtons
    }
}


