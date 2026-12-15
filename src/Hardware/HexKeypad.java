package Hardware;

// COSC 3P92 Final Project - Phase 3
// Arya Trivedi and Dylan Zireva
//
// The ET-3400's 16-key hex keypad, wired as a matrix like the real one
// (EE-3401 Unit 8, Figure 8-3). Mapped at $C000-$C0FF, read-only, polled.
//
// Reading selects a COLUMN with the low address bits (the 0 bit picks it):
//   $C006 (A0 = 0) -> left column     $C005 (A1 = 0) -> centre column
//   $C003 (A2 = 0) -> right column
//
// The ROWS come back on D0-D5. A pressed key reads as 0, a released key as 1:
//
//          left   centre  right
//   D5:     0       -       -
//   D4:     1       2       3
//   D3:     4       5       6
//   D2:     7       8       9
//   D1:     A       B       C
//   D0:     D       E       F
//
// Bits 6-7 (and any row with no key) always read 1.
// e.g. with "5" held down, reading $C005 gives $F7 (bit 3 = 0).
//
// The RESET key is NOT part of the matrix: the GUI calls computer.reset().
public class HexKeypad implements IODevice {

    public static final int START = 0xC000;
    public static final int END = 0xC0FF;

    // Where each key 0-F sits: its column (0 = left, 1 = centre, 2 = right)
    // and its row (the data bit it pulls to 0).
    private static final int[] COLUMN  = {0,  0, 1, 2,  0, 1, 2,  0, 1, 2,  0, 1, 2,  0, 1, 2};
    private static final int[] ROW_BIT = {5,  4, 4, 4,  3, 3, 3,  2, 2, 2,  1, 1, 1,  0, 0, 0};

    // Keys held down right now: bit k = key k (0x0-0xF).
    // volatile: the GUI thread changes it, the CPU thread reads it.
    private volatile int pressed;

    // CPU reads a column. Start from $FF and clear the row bit of every
    // pressed key whose column is selected by this address.
    @Override
    public int read(int address) {
        int keys = pressed;   // take one copy so it can't change mid-loop
        int value = 0xFF;
        for (int key = 0; key < 16; key++) {
            boolean isDown = (keys & (1 << key)) != 0;
            if (isDown && columnSelected(address, COLUMN[key])) {
                value &= ~(1 << ROW_BIT[key]);
            }
        }
        return value;
    }

    // Column c is selected when address bit c is 0 (A0 = left, A1 = centre, A2 = right)
    private boolean columnSelected(int address, int column) {
        return (address & (1 << column)) == 0;
    }

    // The keypad is input-only: writes do nothing.
    @Override
    public void write(int address, int value) {
    }

    // GUI: a key button was pushed down (key = 0x0-0xF).
    public synchronized void press(int key) {
        pressed |= 1 << (key & 0xF);
    }

    // GUI: the key button was let go.
    public synchronized void release(int key) {
        pressed &= ~(1 << (key & 0xF));
    }

    // GUI: is this key held down? (to draw the button as pressed)
    public boolean isPressed(int key) {
        return (pressed & (1 << (key & 0xF))) != 0;
    }

    // Let go of every key (used on reset).
    public synchronized void clear() {
        pressed = 0;
    }
}