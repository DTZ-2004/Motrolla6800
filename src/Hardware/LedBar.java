package Hardware;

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

    // volatile: the Hardware.CPU thread writes it, the Swing thread reads it to draw
    private volatile int value; // current LED pattern (0-255)

    // Hardware.CPU reads the LED register: return the current pattern.
    @Override
    public int read(int address) {
        return value;
    }

    // Hardware.CPU writes a new pattern: store it (keep it 8-bit).
    @Override
    public void write(int address, int value) {
        this.value = value & 0xFF;
    }

    // The GUI asks whether LED i is on (i = 0 leftmost ... 7 rightmost).
    // LED 0 is bit 7, LED 7 is bit 0.
    public boolean isOn(int i) {
        return (value & (0x80 >> i)) != 0;
    }

    // Turn every LED off (used on reset).
    public void clear() {
        value = 0;
    }
}
