package Hardware;

// A peripheral that "hooks into" one or more memory addresses.
//
// When the CPU reads or writes an address that has a device mapped to it,
// Memory hands the access to the device instead of using normal RAM.
// This is how the keypad and display will plug in for Phase 3, e.g.:
//   - the keypad only answers reads (writes to it do nothing)
//   - the display only takes writes (reads from it don't return stored data)
public interface IODevice {

    // CPU is reading from this device. Return an 8-bit value (0-255).
    int read(int address);

    // CPU is writing an 8-bit value to this device.
    void write(int address, int value);

    // The UI looking at this address (memory viewer). Must NOT change the
    // device. Most devices can just return read(); ones whose read has a
    // side effect (like ArrowButtons clearing its latch) override this.
    default int peek(int address) {
        return read(address);
    }
}
