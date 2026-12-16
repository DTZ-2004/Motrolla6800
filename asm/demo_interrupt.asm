*
*  demo_interrupt.asm - Peripheral demo 2: two things at once
*  Arya Trivedi and Dylan Zireva
*
*  MAIN counts up on the display forever (00, 01, 02 ...).
*  Clicking ANY arrow interrupts it: the handler runs a light across the
*  LEDs from left to right, turns them off, and returns with RTI.
*  The counter freezes while the light runs, then carries on from the
*  same number, which shows the hand-over and the return.
*
*  The handler only uses the LEDs. It doesn't touch the display because
*  MAIN might be in the middle of OUTCH (which uses the monitor's
*  DIGADR and XSAVE) when the interrupt happens.
*  A, B, X and the flags don't need saving: the 6800 pushes all of them
*  when the interrupt starts and RTI pulls them back.
*
*  Run: load as a program, then on the keypad press D 0 0 0 0,
*  then click an arrow. Stop it with RESET.
*
* ---------- Monitor subroutines (jump table in ROM) ----------
REDIS   EQU     $F800       DIGADR = leftmost digit
OUTCH   EQU     $F803       show segment pattern in A, move right
DIGADD  EQU     $F806       move one digit right
OUTHEX  EQU     $F809       show low 4 bits of A as hex
OUTBYT  EQU     $F80C       show A as two hex digits
CLRDIS  EQU     $F80F       blank the display
GETKEY  EQU     $F812       wait for a key, A = 0-F
GETBYT  EQU     $F815       read 2 keys, A = byte
DELAY   EQU     $F818       burn time, X = how long
LEDOUT  EQU     $F81B       show A on the LEDs
MONITR  EQU     $F81E       back to the monitor
*
* ---------- Hardware ----------
ARROWS  EQU     $C200       arrow buttons (read = which, clears IRQ)
LEDS    EQU     $C300       8 LEDs
IRQJMP  EQU     $00F7       put JMP <handler> here to catch IRQs
*
PAUSE   EQU     $4000      DELAY between counts (about 1/3 s at 100000/s)
STEP    EQU     $2000      DELAY between LED steps
*
        ORG     $0000
* ---------- Set up ----------
START   JSR     CLRDIS
        LDAA    #$7E        IRQJMP = JMP HANDLR
        STAA    IRQJMP
        LDX     #HANDLR
        STX     IRQJMP+1
        CLRA                LEDs off
        JSR     LEDOUT
        CLR     COUNT
        CLI                 allow interrupts
*
* ---------- Thing 1: count up on the display ----------
MAIN    JSR     REDIS
        LDAA    COUNT
        JSR     OUTBYT
        LDX     #PAUSE
        JSR     DELAY
        INC     COUNT
        BRA     MAIN
*
* ---------- Thing 2: the interrupt (an arrow was clicked) ----------
HANDLR  LDAA    ARROWS      clear the IRQ (which arrow doesn't matter)
        LDAA    #$80        start at the leftmost LED
HLOOP   JSR     LEDOUT
        LDX     #STEP
        JSR     DELAY
        LSRA                move the light one place right
        BNE     HLOOP       until it falls off the end (A = 0)
        JSR     LEDOUT      A = 0: all off
        RTI                 back to counting
*
COUNT   RMB     1
        END
