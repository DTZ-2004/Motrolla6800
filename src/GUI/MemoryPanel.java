package GUI;
import Hardware.*;

import javax.swing.*;
import java.awt.*;

// COSC 3P92 Final Project - Phase 3
// Arya Trivedi and Dylan Zireva
//
// Memory viewer: type a start address, see 16 rows x 16 bytes, e.g.
//   0000: 86 3F 8B 05 ...
// Use a JTextField for the address and a JTextArea (monospaced, not editable)
// for the dump. Reads go through memory.read(), so ROM and devices show too.
public class MemoryPanel extends JPanel {

    private Memory memory;
    private int startAddress = 0x0000;
    private JTextField addressField = new JTextField("0000", 6);
    private JTextArea dump = new JTextArea(16, 54);

    public MemoryPanel(Memory memory) {
        this.memory = memory;
        setBorder(BorderFactory.createTitledBorder("Memory"));
        setLayout(new BorderLayout(4, 4));

        // address field: type hex, press Enter
        JPanel top = new JPanel();
        top.add(new JLabel("Address $"));
        top.add(addressField);
        addressField.addActionListener(e -> {
            try {
                setStartAddress(Integer.parseInt(addressField.getText().trim(), 16));
            } catch (NumberFormatException ex) {
                addressField.setText(String.format("%04X", startAddress));
            }
        });
        add(top,  BorderLayout.NORTH);

        dump.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        dump.setEditable(false);
        add(dump, BorderLayout.CENTER);
        refresh();
    }

    // Change which address the dump starts at (from the address field).
    public void setStartAddress(int address) {
        startAddress = address & 0xFFF0;   // line up rows on 16
        addressField.setText(String.format("%04X", startAddress));
        refresh();
    }

    // Rebuild the 16 x 16 dump text (called by the timer).
    public void refresh() {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < 16; row++) {
            int rowAddr = (startAddress + row * 16) & 0xFFFF;
            sb.append(String.format("%04X:", rowAddr));
            for (int col = 0; col < 16; col++) {
                int addr = (rowAddr + col) & 0xFFFF;
                sb.append(String.format(" %02X", memory.peek(addr)));
            }
            if (row < 15) sb.append('\n');
        }
        dump.setText(sb.toString());
    }

}