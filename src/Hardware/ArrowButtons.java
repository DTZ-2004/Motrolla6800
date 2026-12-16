package Hardware;

// COSC 3P92 Final Project - Phase 3
// Arya Trivedi and Dylan Zireva
//
// CUSTOM INPUT: 4 arrow buttons, interrupt driven. Mapped at $C301 (one register).
//
// Pressing an arrow sets its bit in the register and raises IRQ:
//   bit 0 = UP   ($01)     bit 2 = LEFT  ($04)
//   bit 1 = DOWN ($02)     bit 3 = RIGHT ($08)
// Presses are "latched": a quick click isn't missed even if the CPU is busy,
// and two arrows pressed before the CPU reads show up together.
//
// Reading 0xC200 returns the latched bits, then clears them and drops IRQ.
// That read is the program's "acknowledge", so a handler looks like:
//
//   ARROWS  LDAA 0xC200   ; which arrows? (also clears the request)
//           ...          ; react to the bits in A
//           RTI
//
// Writes to 0xC200 are ignored.
public class ArrowButtons implements IODevice {

    public static final int ADDRESS = 0xC200;

    public static final int UP = 0x01;
    public static final int DOWN = 0x02;
    public static final int LEFT = 0x04;
    public static final int RIGHT = 0x08;

    private final CPU cpu;   // the IRQ line goes to the CPU
    private int latched;     // arrows pressed since the last read

    public ArrowButtons(CPU cpu) {
        this.cpu = cpu;
    }

    // GUI: an arrow was clicked. Pass UP, DOWN, LEFT or RIGHT.
    // (synchronized: the GUI thread calls this while the CPU thread reads)
    public synchronized void press(int arrow) {
        latched |= arrow & 0x0F;
        cpu.setIrq(true);
    }

    // CPU reads the register: hand back the presses, then clear them.
    @Override
    public synchronized int read(int address) {
        int value = latched;
        latched = 0;
        cpu.setIrq(false);
        return value;
    }

    // Read-only register.
    @Override
    public void write(int address, int value) {
    }

    // Memory viewer: show the bits without acknowledging them.
    @Override
    public synchronized int peek(int address) {
        return latched;
    }

    // Forget any presses (used on reset).
    public synchronized void clear() {
        latched = 0;
        cpu.setIrq(false);
    }
}
