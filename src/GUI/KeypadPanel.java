package GUI;

import javax.swing.*;
import  Hardware.*;

// COSC 3P92 Final Project - Phase 3
// Arya Trivedi and Dylan Zeriva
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

    public KeypadPanel(HexKeypad keypad, Computer computer) {
        this.keypad = keypad;
        this.computer = computer;
        // TODO: GridLayout, add RESET + 16 key buttons
    }

    // Make one key button for hex value `key` with the given label.
    private void addKey(int key, String label) {
    }
}
