*
*  counter.asm - Oscillating counter
*  Arya Trivedi and Dylan Zireva
*
*  Counts 00, 01, 02 ... up to MAX, then back down to 00, then up again,
*  forever (hex, on the two left digits). Each number stays up for a
*  short pause (DELAY) so you can read it.
*
*  Run: load as a program, then on the keypad press D 0 0 0 0.
*  Stop it with RESET.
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
MAX     EQU     $20        top of the count
PAUSE   EQU     $3000      DELAY count per number (about 1/4 s at 100000/s)
*
        ORG     $0000
START   JSR     CLRDIS      clear the "0000" left over from typing D 0000
        CLR     NUM
        BSR     SHOW        show 00
*
* Count up: 01, 02 ... MAX
UP      INC     NUM
        BSR     SHOW
        LDAA    NUM
        CMPA    #MAX
        BNE     UP
*
* Count down: MAX-1 ... 00, then go back to counting up
DOWN    DEC     NUM
        BSR     SHOW
        TST     NUM
        BNE     DOWN
        BRA     UP
*
* SHOW: put NUM on the two left digits, then pause.
SHOW    JSR     REDIS
        LDAA    NUM
        JSR     OUTBYT
        LDX     #PAUSE
        JSR     DELAY
        RTS
*
NUM     RMB     1           the number being shown
        END
