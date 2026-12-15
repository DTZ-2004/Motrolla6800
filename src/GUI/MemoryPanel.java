package GUI;
import Hardware.*;

import javax.swing.*;

// COSC 3P92 Final Project - Phase 3
// Arya Trivedi and Dylan Zeriva
//
// Memory viewer: type a start address, see 16 rows x 16 bytes, e.g.
//   0000: 86 3F 8B 05 ...
// Use a JTextField for the address and a JTextArea (monospaced, not editable)
// for the dump. Reads go through memory.read(), so ROM and devices show too.
public class MemoryPanel extends JPanel {

    private Memory memory;
    private int startAddress = 0x0000;

    public MemoryPanel(Memory memory) {
        this.memory = memory;
        // TODO: address field (Enter = setStartAddress) + text area
    }

    // Change which address the dump starts at (from the address field).
    public void setStartAddress(int address) {
    }

    // Rebuild the 16 x 16 dump text (called by the timer).
    public void refresh() {
    }
}