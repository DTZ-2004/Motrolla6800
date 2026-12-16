*
*  sum_iter.asm - Sum N (iterative)
*  Arya Trivedi and Dylan Zireva
*
*  1. Press one key for N (how many values, 0-F).
*  2. Type N values, 2 hex keys each. The left digit shows which
*     value you're on (1, 2, 3 ...), the right two show what you type.
*  3. A loop adds them up and shows the total as 4 hex digits
*     (16-bit, so it can't overflow: 15 x $FF = $0EF1 at most).
*  4. Press any key to go back to the monitor.
*
*  Run: load as a program, then on the keypad press D 0 0 0 0.
*  e.g. N = 3, values 10 20 F0  ->  0120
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
        ORG     $0000
*
* ---------- Read N and the values into VALUES ----------
START   JSR     CLRDIS
        JSR     GETKEY      N
        STAA    COUNT
        CLR     INDEX
        LDX     #VALUES
        STX     PTR         PTR = where the next value goes
*
READ    LDAA    INDEX       done all N?
        CMPA    COUNT
        BEQ     ADDUP
        INCA                value number, counting from 1
        STAA    INDEX
        JSR     CLRDIS
        JSR     OUTHEX      show the value number on the left
        JSR     DIGADD      skip to digit 5
        JSR     DIGADD
        JSR     DIGADD
        JSR     GETBYT      type the value (GETBYT changes X,
        LDX     PTR         so the pointer lives in PTR)
        STAA    0,X
        INX
        STX     PTR
        BRA     READ
*
* ---------- Add them up with a loop ----------
* TOTAL = TOTAL + VALUES[i], for i = 0 .. N-1. The carry out of the
* low byte (ADDA) goes into the high byte (ADCA #0).
ADDUP   CLR     TOTAL
        CLR     TOTAL+1
        LDX     #VALUES
        LDAB    COUNT       B counts down the values left
        BEQ     SHOW        N = 0: total is 0
ALOOP   LDAA    TOTAL+1     low byte
        ADDA    0,X
        STAA    TOTAL+1
        LDAA    TOTAL       high byte + carry
        ADCA    #0
        STAA    TOTAL
        INX
        DECB
        BNE     ALOOP
*
* ---------- Show the total, wait for a key, back to the monitor ----------
SHOW    JSR     CLRDIS
        LDAA    TOTAL
        JSR     OUTBYT
        LDAA    TOTAL+1
        JSR     OUTBYT
        JSR     GETKEY      keep the answer up until a key is pressed
        RTS                 back to the monitor (D used JSR)
*
* ---------- Variables ----------
COUNT   RMB     1           N
INDEX   RMB     1           how many values typed so far
PTR     RMB     2           where the next value goes
TOTAL   RMB     2           16-bit total (high byte first)
VALUES  RMB     15          the values typed in
        END
