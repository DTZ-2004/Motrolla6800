package Hardware;

// Memory: the 6800's 64 KB address space ($0000-$FFFF).
// Each address is RAM, ROM (read-only for the CPU) or mapped to an IODevice.
public class Memory {

    public static final int SIZE = 0x10000; // 64 KB
    private int[] data;
    private boolean[] isRom;
    private IODevice[] devices;

    // CPU writes go through write(): ROM is protected here.
// The loader uses load() instead, so an S19 file can still fill ROM.
    public Memory() {

        data = new int[SIZE]; // 64KB of memory
        isRom = new boolean[SIZE]; // all false = all RAM
        devices = new IODevice[SIZE];
    }

    // ---------- What the CPU uses ----------

    // CPU read: devices first, otherwise the stored
    public int read(int address) {
        address &= 0xffff; // Keep it in $0000-$FFFF
        if (devices[address] != null) {
            return devices[address].read(address) & 0xff;
        }

        return data[address];
    }

    // CPU write: devices first, ROM is ignored, otherwise store the byte
    public void write(int address, int value) {
        address &= 0xffff;
        if (devices[address] != null) {
            devices[address].write(address, value & 0xff);
            return; // the device handled it - don't also store it in RAM
        }

        if (isRom[address]) {
            return; // can't STORE into ROM
        }
        data[address] = value & 0xff;
    }


    // ---------- Setting up peripherals ----------

    // Map a device onto every address from start to end (inclusive).
    // e.g. attach(leds, 0xC300, 0xC300) for a one-register device.
    public void attach(IODevice device, int start, int end) {
        for (int a = start & 0xFFFF; a <= (end & 0xFFFF); a++) {
            devices[a] = device;
        }
    }


    // ---------- Used by the loader and the UI (not the CPU) ----------

    // Put a byte in memory directly, even into ROM. If asRom is true,
    // the address is also marked read-only for the CPU from now on.
    public void load(int address, int value, boolean asRom) {
        address &= 0xFFFF;
        data[address] = value & 0xFF;
        isRom[address] = asRom;
    }

    // Change one byte from the UI. Works on RAM and ROM.
    public void poke(int address, int value) {
        address &= 0xFFFF;
        data[address] = value & 0xFF;
    }

    // Look at a byte for the UI without side effects on devices.
    public int peek(int address) {
        address &= 0xFFFF;
        if (devices[address] != null) {
            return devices[address].peek(address) & 0xFF;
        }
        return data[address];
    }

    public boolean isRom(int address) {return isRom[address & 0xFFFF];}

    // Wipe RAM only (ROM keeps its contents)
    public void clearRam(){
        for (int a = 0; a < SIZE; a++) {
            if (!isRom(a)) {
                data[a] = 0;
            }
        }
    }

}