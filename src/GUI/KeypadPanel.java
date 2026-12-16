package GUI;

import javax.swing.*;
import  Hardware.*;
import java.awt.*;
import java.awt.event.*;

// COSC 3P92 Final Project - Phase 3
// Arya Trivedi and Dylan Zireva
//
// The hex keypad buttons, laid out like the ET-3400:
//
//   [RESET]
//   [ C ] [ D ] [ E ] [ F ]      labels also show the monitor command:
//   [ 8 ] [ 9 ] [ A ] [ B ]        D = DO   E = EXAM   F = FWD   C = CHAN
//   [ 4 ] [ 5 ] [ 6 ] [ 7 ]
//   [ 0 ] [ 1 ] [ 2 ] [ 3 ]
//
// Each key button calls keypad.press(key) when pushed down and
// keypad.release(key) when let go (use a MouseListener, not ActionListener,
// so the key stays "held" while the mouse button is down).
// RESET calls computer.reset().

public class KeypadPanel extends JPanel {

    private HexKeypad keypad;
    private Computer computer;
    private JPanel keys = new JPanel(new GridLayout(4, 4, 4, 4));

    public KeypadPanel(HexKeypad keypad, Computer computer) {
        this.keypad = keypad;
        this.computer = computer;
        setBorder(BorderFactory.createTitledBorder("Keypad"));
        setLayout(new BorderLayout(4, 4));

        JButton reset = new JButton("Reset");
        reset.setFocusable(false);
        reset.addActionListener(e -> computer.reset());
        add(reset, BorderLayout.NORTH);

        addKey(0xC, "C CHAN"); addKey(0xD, "D DO");  addKey(0xE, "E EXAM"); addKey(0xF, "F FWD");
        addKey(0x8, "8");      addKey(0x9, "9");     addKey(0xA, "A");      addKey(0xB, "B");
        addKey(0x4, "4");      addKey(0x5, "5");     addKey(0x6, "6");      addKey(0x7, "7");
        addKey(0x0, "0");      addKey(0x1, "1");     addKey(0x2, "2");      addKey(0x3, "3");
        add(keys, BorderLayout.CENTER);
    }

    // Make one key button for hex value `key` with the given label.
    private void addKey(int key, String label) {
        JButton b = new JButton(label);
        b.setFocusable(false);
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) { keypad.press(key); }

            @Override
            public void mouseReleased(MouseEvent e) { keypad.release(key); }
        });
        keys.add(b);
    }
}
