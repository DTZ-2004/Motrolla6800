# Motorola 6800 / ET-3400 Emulator – Phase 3

COSC 3P92 Final Project · Arya Trivedi and Dylan Zireva

A Java emulator of the Heathkit ET-3400 trainer. It has a Motorola 6800 CPU, a 6-digit
7-segment display, a hex keypad and a monitor ROM. We added two of our own devices:
**4 arrow buttons**, an interrupt-driven input, and **a row of 8 LEDs**, an output.
Everything runs in a Swing window.

---

## 1. Running it


1. Open the project folder in IntelliJ.
2. Run **`Hardware.Main`**. The emulator window opens.
3. **File → Load ROM…** and pick `asm/monitor.s19`.
4. Press **Run**. The display should show **`CPU UP`**.

The monitor is now waiting for keypad commands (section 3).

To run a user program:

1. **File → Load Program…** and pick one of the `.s19` files in `asm/`.
2. Press **RESET** (on the keypad panel), then type **D 0 0 0 0** on the keypad.

All the programs start at `$0000`.

> Leave the speed slider at **100000 /s** (the default). At very slow speeds a quick
> click can be over before the monitor checks the keypad. The programs' pauses
> are also tuned for this speed.

---

## 2. The window

| Part | What it does |
|---|---|
| **File menu** | Load Program (into RAM), Load ROM (read-only), Exit |
| **Reset / Run / Stop / Step** | Reset the CPU (it jumps to the address at `$FFFE`); run on a background thread; pause; run one instruction |
| **Speed slider** | Instructions per second, 1 to 1,000,000 (powers of 10) |
| **Display** | The six 7-segment digits |
| **LEDs** | Our custom output: 8 LEDs, leftmost = bit 7 |
| **Keypad** | RESET plus the 16 hex keys. Hold a key down with the mouse to keep it pressed |
| **Arrows** | Our custom input: ▲ ▼ ◀ ▶. Each click raises IRQ |
| **Registers** | A, B, X, SP, PC, the flags H I N Z V C, and the status (Running / Stopped / WAI / Halted) |
| **Memory** | Type a hex address and press Enter to see 256 bytes from there. It updates live |

The window redraws 30 times a second while the CPU runs on its own thread, so the
window never freezes, even when a program loops forever.

---

## 3. Monitor commands (keypad)

After RESET the display shows `CPU UP`. Then:

| Keys | Command | What happens |
|---|---|---|
| **D** + 4 digits | **DO** | Runs the program at that address. If the program ends with `RTS` or `SWI`, you come back to `CPU UP` |
| **E** + 4 digits | **EXAM** | Shows `AAAA DD`: the address and the byte stored there |
| **F** (while examining) | **FWD** | Moves to the next address |
| **C** (while examining) | **CHAN** | Shows `--`; type 2 digits to store a new byte. Writing to ROM shows the old byte again, because ROM can't change |
| any other key (while examining) | | Back to `CPU UP` |

Example: **E 0 0 0 0** shows `0000 BD` (the first byte of a loaded program).
Then **F F F** steps through the next three bytes.

---

## 4. The programs

All of them are in `asm/`. Every program loads at `$0000` and is run with **D 0 0 0 0**.

| File | What it does | How to use it |
|---|---|---|
| `sum_iter.s19` | **Sum N, iterative.** Stores N values, then adds them in a loop | Press N (0–F). Then type each value as 2 keys; the left digit shows which value you're on. The 16-bit total appears as 4 digits. Press any key to return. *Example: N = 3, then 10 20 F0, shows `0120`* |
| `sum_rec.s19` | **Sum N, recursive.** Same input. `SUMREC` works out sum = first + sum(rest), and each call saves its value on the stack | Same as above, and it gives the same answers. Step through it and watch SP go down 3 per call |
| `counter.s19` | **Oscillating counter.** 00 → 20 → 00 → 20 … forever (hex) | Just watch. RESET to stop |
| `clock.s19` | **Clock.** HH MM SS, 24-hour, stored in BCD and counted up with `DAA` | Type a start time as 6 digits. *Example: 2 3 5 9 5 5 rolls over to `000000` after 5 seconds.* RESET to stop |
| `demo_leds.s19` | **Peripheral demo 1** (custom input + output). One LED is lit. ◀ ▶ move it (it wraps around the ends), ▲ turns all on, ▼ all off. The display shows the pattern in hex | Click the arrows. RESET to stop |
| `demo_interrupt.s19` | **Peripheral demo 2** ("two things happening"). The display counts up. Clicking any arrow interrupts it: a light runs across the LEDs, then `RTI` returns and the count carries on from the same number | Click an arrow while it counts. RESET to stop |

---

## 5. Memory map

| Address | What's there |
|---|---|
| `$0000`–`$00EF` | User program and its variables |
| `$00F0`–`$00FF` | Monitor variables (programs must not use these) |
| `$0100`–`$0FFF` | Free RAM; the stack starts at `$0FFF` and grows down |
| `$C000`–`$C0FF` | **Keypad**. Reading `$C006`, `$C005` or `$C003` gives the left, centre or right column; a pressed key reads as 0 (like the real ET-3400) |
| `$C100`–`$C1FF` | **Display**. Each digit has its own address: `$C160` is the leftmost, then `$C150` … `$C110` is the rightmost. Write one segment byte: bit 7 = dp, then a b c d e f g |
| `$C200` | **Arrow buttons (custom input)**: bit 0 = ▲, 1 = ▼, 2 = ◀, 3 = ▶. Reading it returns the clicks and clears the IRQ |
| `$C300` | **LEDs (custom output)**: write a byte, bit 7 = leftmost LED |
| `$F800`–`$FFFF` | Monitor ROM. The jump table is at `$F800` and the vectors at `$FFF8` |

---

## 6. Monitor subroutines (for user programs)

Call these with `JSR`. Their addresses are fixed by a jump table at `$F800`, so programs keep
working even if the monitor code changes. Unless it says otherwise, a routine keeps A, B and X unchanged.

| Address | Name | What it does |
|---|---|---|
| `$F800` | REDIS | Next digit = leftmost |
| `$F803` | OUTCH | Write the segment pattern in A to the next digit, then move right |
| `$F806` | DIGADD | Move one digit right |
| `$F809` | OUTHEX | Show the low 4 bits of A as a hex digit (uses a lookup table) |
| `$F80C` | OUTBYT | Show A as 2 hex digits |
| `$F80F` | CLRDIS | Blank all six digits, then REDIS |
| `$F812` | GETKEY | Wait for a key press and release, return 0–F in A (changes X) |
| `$F815` | GETBYT | Read 2 keys (showing them), return the byte in A (changes X) |
| `$F818` | DELAY | Count X down to 0 to burn time (X ends at 0) |
| `$F81B` | LEDOUT | Show A on the LEDs |
| `$F81E` | MAIN | Back to the monitor |

**Using the arrow interrupt in a program:** store `$7E` (the `JMP` opcode) at `$00F7` and
your handler's address at `$00F8`, then run `CLI`. In the handler, read `$C200` (this
tells you which arrow and clears the IRQ), then end with `RTI`. The IRQ vector
`$FFF8` points to the monitor, which jumps to `$00F7`, like the real ET-3400.

---

## 7. How it works

- **CPU** (`Hardware/CPU.java`): all 197 opcodes and every addressing mode, run as
  fetch → decode → execute. Interrupts are checked before each instruction: IRQ is
  taken only when the I flag is clear. `WAI` saves the registers and waits for an interrupt.
- **Memory** (`Memory.java`): 64 KB. Each address is RAM, ROM, or a device. CPU writes
  to ROM are ignored, but the S19 loader can still fill ROM.
- **Devices** (`IODevice` interface): `HexKeypad`, `SegmentDisplay`, `ArrowButtons` and `LedBar`
  are mapped onto addresses, so reads and writes to those addresses go to the device.
  The memory viewer uses `peek()`, so viewing `$C200` doesn't clear the arrow clicks.
- **Computer** (`Computer.java`): ties it all together and runs the CPU on its own thread,
  in 10 ms slices at the chosen speed. Anything that changes the CPU or memory is
  `synchronized`, so the GUI thread and the CPU thread never clash.
- **Arrows → IRQ:** a click sets a bit in a latch and raises the CPU's IRQ line. The line
  stays up until the program reads `$C200`, so a click is never lost even if the CPU is busy.
- **GUI** (`GUI/`): one panel per part, and a Swing `Timer` redraws them 30 times a second.

---

## 8. Changing the assembly programs

The `.asm` sources are in `asm/`, next to their assembled `.s19` files. We used the `as0`
assembler from **motorola-6800-assembler** (JimInCA on GitHub):

```
as0 sum_iter.asm        ->  sum_iter.s19
```

Then load the new `.s19` with **File → Load Program** (or **Load ROM** for the monitor).

---

## 9. Troubleshooting

| Problem | Fix |
|---|---|
| Display stays blank after Run | Load `monitor.s19` with **File → Load ROM** first |
| Keys don't do anything | Speed is too slow. Put the slider back to 100000 /s |
| Arrows do nothing | Only the demos use them. They need `CLI`, and at `CPU UP` interrupts are off |
| Status says **Halted** | The CPU hit an invalid opcode. Usually the program wasn't loaded; press RESET |
| A program won't stop | They loop forever on purpose. Press RESET |
