package GUI;
import Hardware.*;

import javax.swing.*;

// COSC 3P92 Final Project - Phase 3
// Arya Trivedi and Dylan Zireva
//
// Shows the CPU's registers and flags, e.g.
//   A: 0F   B: 00   X: 001E   SP: 0FF8   PC: 0010
//   H I N Z V C:  0 1 0 0 0 0        status: RUNNING / WAI / HALTED
//
// Needs getters in CPU (getA, getB, getX, getSP, getPC, getCCR,
// isWaiting, isHalted) - see PLAN.md.
public class RegisterPanel extends JPanel {

    private CPU cpu;

    public RegisterPanel(CPU cpu) {
        this.cpu = cpu;
        // TODO: one JLabel per register (monospaced font)
    }

    // Read the CPU's registers and update the labels (called by the timer).
    public void refresh() {
    }
}