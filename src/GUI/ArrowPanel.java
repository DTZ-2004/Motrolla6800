package GUI;

import Hardware.*;

import javax.swing.*;
import java.awt.*;

// COSC 3P92 Final Project - Phase 3
// Arya Trivedi and Dylan Zireva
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
        setBorder(BorderFactory.createTitledBorder("Arrow (IRQ)"));

        // 3 x 3 grid, empty labels fill the corners and the middle
        setLayout(new GridLayout(3, 3, 4, 4));
        add(new JLabel());
        add(makeButton("\u25B2", ArrowButtons.UP));
        add(new JLabel());
        add(makeButton("\u25C0", ArrowButtons.LEFT));
        add(new JLabel());
        add(makeButton("\u25B6", ArrowButtons.RIGHT));
        add(new JLabel());
        add(makeButton("\u25BC", ArrowButtons.DOWN));
        add(new JLabel());
    }

    // Make one arrow button that presses `arrow` when clicked.
    private JButton makeButton(String label, int arrow) {
        JButton button = new JButton(label);
        button.setFocusable(false);
        button.addActionListener(e -> arrows.press(arrow));
        return button;
    }
}


