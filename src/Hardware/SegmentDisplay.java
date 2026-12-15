package Hardware;

public class SegmentDisplay implements IODevice {

    public static final int START = 0xC100;
    public static final int END   = 0xC1FF;
    public static final int DIGITS = 6;

    // Current segment pattern of each digit (index 0 = leftmost, 5 = rightmost).
    // The CPU thread writes and the Swing thread reads, so the methods
    // that touch it are synchronized.
    private final int[] digits = new int[DIGITS];

    @Override
    public int read(int address) {
        return 0xFF; // write-only
    }

    // CPU writes a digit. The second hex digit of the address is the row:
    // $C16x -> row 6 -> digit 0 (left) ... $C11x -> row 1 -> digit 5 (right).
    // Rows 0 and 7-F aren't digits, so those writes are ignored.
    @Override
    public synchronized void write(int address, int value) {
        int row = (address >> 4) & 0x0F;
        if (row >= 1 && row <= DIGITS) {
            digits[DIGITS - row] = value & 0xFF;
        }
    }

    // The GUI asks for the pattern of digit i (i = 0 leftmost ... 5 rightmost).
    public synchronized int getDigit(int i) {
        if (i >= 0 && i < DIGITS) {
            return digits[i];
        }
        return 0; // no such digit: draw it blank
    }

    // Blank every digit (used on reset).
    public synchronized void clear() {
        for (int i = 0; i < DIGITS; i++) {
            digits[i] = 0;
        }
    }
}