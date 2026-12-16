*
*  demo_leds.asm - Peripheral demo 1: arrows + LEDs
*  Arya Trivedi and Dylan Zireva
*
*  Custom input (arrows, interrupt-driven) + custom output (LEDs).
*  Starts with the rightmost LED lit.
*    LEFT / RIGHT  move the lit pattern one place (wraps around the ends)
*    UP            all LEDs on
*    DOWN          all LEDs off
*  The main loop just copies PATTRN to the LEDs and shows it as hex on
*  the display. All the changes happen in the interrupt handler.
*
*  Run: load as a program, then on the keypad press D 0 0 0 0,
*  then click the arrow buttons. Stop it with RESET.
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
* Arrow bits (what LDAA ARROWS gives back)
UP      EQU     $01
DOWN    EQU     $02
LEFT    EQU     $04
RIGHT   EQU     $08
*
        ORG     $0000
* ---------- Set up ----------
START   JSR     CLRDIS
        LDAA    #$7E        IRQJMP = JMP HANDLR, so the monitor's IRQ
        STAA    IRQJMP      entry jumps to our handler
        LDX     #HANDLR
        STX     IRQJMP+1
        LDAA    #$01        start with the rightmost LED
        STAA    PATTRN
        CLI                 allow interrupts (I flag = 0)
*
* ---------- Main loop: show PATTRN on the LEDs and the display ----------
MAIN    LDAA    PATTRN
        JSR     LEDOUT
        JSR     REDIS
        JSR     OUTBYT
        BRA     MAIN
*
* ---------- Interrupt handler (an arrow was clicked) ----------
* Reading ARROWS says which arrows were pressed AND clears the IRQ.
* Each bit is checked in turn, so two arrows at once both work.
HANDLR  LDAA    ARROWS
*
        BITA    #UP         UP: all on
        BEQ     HDOWN
        LDAB    #$FF
        STAB    PATTRN
*
HDOWN   BITA    #DOWN       DOWN: all off
        BEQ     HLEFT
        CLR     PATTRN
*
HLEFT   BITA    #LEFT       LEFT: rotate left (bit 7 comes back as bit 0)
        BEQ     HRIGHT
        LDAB    PATTRN
        ASLB                bit 7 goes into C
        ADCB    #0          C goes into bit 0
        STAB    PATTRN
*
HRIGHT  BITA    #RIGHT      RIGHT: rotate right (bit 0 comes back as bit 7)
        BEQ     HDONE
        LDAB    PATTRN
        LSRB                bit 0 goes into C
        BCC     HRITE1
        ORAB    #$80        C was 1: put it in bit 7
HRITE1  STAB    PATTRN
*
HDONE   RTI                 back to MAIN, right where it was
*
PATTRN  RMB     1           which LEDs are on (bit 7 = leftmost)
        END
