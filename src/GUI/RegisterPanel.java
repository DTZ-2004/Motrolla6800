package GUI;
import Hardware.*;

import javax.swing.*;
import java.awt.*;

// COSC 3P92 Final Project - Phase 3
// Arya Trivedi and Dylan Zireva
//
// Shows the CPU's registers and flags, e.g.
//   A: 0F   B: 00   X: 001E   SP: 0FF8   PC: 0010
//   H I N Z V C:  0 1 0 0 0 0        status: RUNNING / WAI / HALTED
public class RegisterPanel extends JPanel {

    private CPU cpu;
    private Computer computer;
    private JLabel regLabel = new JLabel();
    private JLabel flagLabel = new JLabel();

    public RegisterPanel(CPU cpu, Computer computer) {
        this.cpu = cpu;
        this.computer = computer;
        setBorder(BorderFactory.createTitledBorder("Registers"));
        setLayout(new GridLayout(2, 1));

        Font mono = new Font("Monospaced", Font.PLAIN, 14);
        regLabel.setFont(mono);
        flagLabel.setFont(mono);
        add(regLabel);
        add(flagLabel);
        refresh();
    }

    // Read the CPU's registers and update the labels (called by the timer).
    public void refresh() {
        regLabel.setText(String.format("A: %02X   B: %02X   X: %04X   SP: %04X   PC: %04X",
                cpu.getA(), cpu.getB(), cpu.getX(), cpu.getSP(), cpu.getPC()));

        // CCR bits: H = 5, I = 4, N = 3, Z = 2, V = 1, C = 0
        int ccr = cpu.getCCR();
        String flags = "";
        for (int bit = 5; bit >= 0; bit--) {
            flags += ((ccr >> bit) & 1) + " ";
        }

        String status;
        if (cpu.isHalted()) status = "Halted";
        else if (cpu.isWaiting()) status = "WAI";
        else if (computer.isRunning()) status = "Running";
        else status = "Stopped";

        flagLabel.setText("H I N Z V C:  " + flags + "   status: " + status);
    }
}