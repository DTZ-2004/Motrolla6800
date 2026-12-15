package Hardware;

import java.io.IOException;

// COSC 3P92 Final Project - Phase 3
// Arya Trivedi and Dylan Zireva
//
// The whole machine: CPU + memory + peripherals, and the thread that runs it.
//
// This is the only class the GUI talks to. The panels get the parts they draw
// from the getters, and the buttons/menu call the control methods.
//
// Threads:
//   - The CPU runs on its own "CPU" thread (started by run(), ended by stop()),
//     so the window never freezes, even on an endless loop.
//   - The GUI (Swing thread) calls reset/step/load and draws from the getters.
//   Anything that changes the CPU or memory is synchronized on this object,
//   so the CPU thread and the GUI never change things at the same time.
//
// Memory map (I/O):
//   $C300        LedBar        (custom output, 8 LEDs)
//   $C301        ArrowButtons  (custom input, 4 arrows, IRQ)
//   TODO: SegmentDisplay and HexKeypad once their addresses are set
public class Computer {

    public static final int MIN_SPEED = 1;          // instructions per second
    public static final int MAX_SPEED = 2_000_000;
    public static final int DEFAULT_SPEED = 100_000;

    // The CPU thread works in 10 ms slices: run a batch, then sleep the rest.
    private static final long SLICE_NS = 10_000_000;

    private final Memory memory;
    private final CPU cpu;
    private final LedBar leds;
    private final ArrowButtons arrows;
    private final SegmentDisplay display;
    private final HexKeypad keypad;

    private volatile Thread cpuThread;   // the ONE thread allowed to run the CPU
    private volatile boolean running;
    private volatile int speed = DEFAULT_SPEED;
    private volatile long instructionCount;   // total instructions run (for the GUI)

    public Computer() {
        memory = new Memory();
        cpu = new CPU(memory);
        leds = new LedBar();
        arrows = new ArrowButtons(cpu);
        display = new SegmentDisplay();
        keypad = new HexKeypad();

        memory.attach(leds, LedBar.ADDRESS, LedBar.ADDRESS);
        memory.attach(arrows, ArrowButtons.ADDRESS, ArrowButtons.ADDRESS);
        memory.attach(keypad, HexKeypad.START, HexKeypad.END);

        cpu.reset();
    }

    // ---------- Parts (for the panels to draw from) ----------

    public CPU getCpu() { return cpu; }
    public Memory getMemory() { return memory; }
    public LedBar getLeds() { return leds; }
    public ArrowButtons getArrows() { return arrows; }
    public SegmentDisplay getDisplay() { return display; }
    public HexKeypad getKeypad() { return keypad; }

    // ---------- Controls (for the buttons and menu) ----------

    // RESET: clear the peripherals and restart the CPU from the reset vector.
    // If the computer is running, it keeps running from the new PC.
    public synchronized void reset() {
        leds.clear();
        arrows.clear();
        keypad.clear();
        cpu.reset();
        instructionCount = 0;
    }

    // RUN: start the CPU thread. Does nothing if it's already running.
    public synchronized void run() {
        if (running) {
            return;
        }
        running = true;
        cpuThread = new Thread(this::runLoop, "CPU");
        cpuThread.setDaemon(true);   // don't keep the program alive after the window closes
        cpuThread.start();
    }

    // STOP: ask the CPU thread to finish and wait (briefly) until it has.
    // Not synchronized on purpose: the CPU thread needs the lock to finish
    // its current batch, so holding it here while waiting would deadlock.
    public void stop() {
        running = false;
        Thread t = cpuThread;
        if (t != null && t != Thread.currentThread()) {
            try {
                t.join(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // STEP: run exactly one instruction (only while stopped).
    public synchronized void step() {
        if (running) {
            return;
        }
        runOne();
    }

    public boolean isRunning() {
        return running;
    }

    // Instructions per second, clamped to MIN_SPEED..MAX_SPEED.
    public void setSpeed(int instructionsPerSecond) {
        speed = Math.max(MIN_SPEED, Math.min(MAX_SPEED, instructionsPerSecond));
    }

    public int getSpeed() {
        return speed;
    }

    public long getInstructionCount() {
        return instructionCount;
    }

    // Load a user program (S19) into RAM. If the file has a start address
    // (S9 record), PC is set to it so RUN starts the program.
    public S19Loader.Result loadProgram(String path) throws IOException {
        stop();
        synchronized (this) {
            S19Loader.Result result = S19Loader.load(path, memory, false);
            if (result.startAddress >= 0) {
                cpu.setPC(result.startAddress);
            }
            return result;
        }
    }

    // Load a ROM image (S19), e.g. the monitor. The bytes become read-only
    // for the CPU, then the computer is reset so it starts from the ROM's
    // reset vector at $FFFE.
    public S19Loader.Result loadRom(String path) throws IOException {
        stop();
        synchronized (this) {
            S19Loader.Result result = S19Loader.load(path, memory, true);
            reset();
            return result;
        }
    }

    // One CPU step. Counted only if something happened: a step while
    // sitting in WAI (no interrupt yet) does nothing, so it isn't counted.
    private void runOne() {
        boolean wasWaiting = cpu.isWaiting();
        cpu.step();
        if (!(wasWaiting && cpu.isWaiting())) {
            instructionCount++;
        }
    }

    // ---------- The CPU thread ----------

    // Every 10 ms: run (speed / 100) instructions, then sleep until the next
    // slice. "credit" carries the fractions over, so slow speeds work too
    // (at 5 instructions/second, one instruction runs every 20 slices).
    private void runLoop() {
        double credit = 0;
        long nextSlice = System.nanoTime();

        // Also check we're still THE CPU thread: if this thread was told to stop
        // and Run was pressed again before it noticed, a new thread has taken
        // over, and this old one must quit instead of running alongside it.
        while (running && cpuThread == Thread.currentThread()) {
            credit += speed * (SLICE_NS / 1e9);
            int batch = (int) credit;
            credit -= batch;

            synchronized (this) {
                if (cpuThread != Thread.currentThread()) {
                    break;                    // replaced while waiting for the lock
                }
                for (int i = 0; i < batch && running; i++) {
                    runOne();
                    if (cpu.isHalted()) {
                        running = false;      // invalid opcode: stop for good
                    } else if (cpu.isWaiting()) {
                        credit = 0;           // WAI: nothing to do until an interrupt
                        break;
                    }
                }
            }

            nextSlice += SLICE_NS;
            long sleep = nextSlice - System.nanoTime();
            if (sleep > 0) {
                try {
                    Thread.sleep(sleep / 1_000_000, (int) (sleep % 1_000_000));
                } catch (InterruptedException e) {
                    running = false;
                }
            } else {
                nextSlice = System.nanoTime(); // fell behind: don't try to "catch up"
            }
        }
    }
}
