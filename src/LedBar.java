// COSC 3P92 Final Project - Phase 3
// Arya Trivedi and Dylan Zireva
//
// CUSTOM OUTPUT: a row of 8 LEDs. Mapped at $C300 (one register).
//
// Writing a byte turns the LEDs on/off: bit 7 = leftmost LED, bit 0 = rightmost.
//   e.g. $81 = both ends on, $FF = all on, $01 = only the rightmost
// Reading gives back the current pattern (handy for shifting it left/right).
public class LedBar implements IODevice {

    public static final int ADDRESS = 0xC300;

    private int value; // current LED pattern (0-255)

    // CPU reads the LED register: return the current pattern.
    @Override
    public int read(int address) {
        return 0;
    }

    // CPU writes a new pattern: store it (keep it 8-bit).
    @Override
    public void write(int address, int value) {
    }

    // The GUI asks whether LED i is on (i = 0 leftmost ... 7 rightmost).
    public boolean isOn(int i) {
        return false;
    }

    // Turn every LED off (used on reset).
    public void clear() {
    }
}
