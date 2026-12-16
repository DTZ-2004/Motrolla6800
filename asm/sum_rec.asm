*
*  sum_rec.asm - Sum N (recursive)
*  Arya Trivedi and Dylan Zireva
*
*  Same input as sum_iter: N, then N values (stored in VALUES first).
*  Then SUMREC adds them up with recursion:
*
*      sum(list) = 0                         if the list is empty
*      sum(list) = first + sum(rest)         otherwise
*
*  Each call pushes the value it's holding (PSHB) and its return
*  address (BSR), so the stack grows by 3 bytes per value, then
*  shrinks again as the calls return and add their value on.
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
* ---------- Read N and the values into VALUES (same as sum_iter) ----------
START   JSR     CLRDIS
        JSR     GETKEY      N
        STAA    COUNT
        CLR     INDEX
        LDX     #VALUES
        STX     PTR
*
READ    LDAA    INDEX
        CMPA    COUNT
        BEQ     ADDUP
        INCA
        STAA    INDEX
        JSR     CLRDIS
        JSR     OUTHEX      value number on the left
        JSR     DIGADD
        JSR     DIGADD
        JSR     DIGADD
        JSR     GETBYT
        LDX     PTR
        STAA    0,X
        INX
        STX     PTR
        BRA     READ
*
* ---------- Add them up with recursion ----------
ADDUP   LDX     #VALUES     the whole list
        LDAA    COUNT       its length
        BSR     SUMREC      A:B = total (A = high byte, B = low byte)
*
* ---------- Show the total, wait for a key, back to the monitor ----------
        JSR     CLRDIS
        JSR     OUTBYT      high byte
        TBA
        JSR     OUTBYT      low byte
        JSR     GETKEY
        RTS
*
* SUMREC: add up a list of bytes, recursively.
*   In:  X = address of the first value, A = how many values
*   Out: A:B = 16-bit sum (A = high byte, B = low byte)
SUMREC  TSTA                empty list?
        BNE     SREC1
        CLRB                sum = 0 (A is already 0)
        RTS
SREC1   LDAB    0,X         B = first value
        PSHB                keep it on the stack for later
        INX                 X = rest of the list
        DECA                one value fewer
        BSR     SUMREC      A:B = sum(rest)
        TSX                 X points at the value we pushed
        ADDB    0,X         add it to the low byte
        ADCA    #0          carry into the high byte
        INS                 drop it from the stack
        RTS
*
* ---------- Variables ----------
COUNT   RMB     1
INDEX   RMB     1
PTR     RMB     2
VALUES  RMB     15
        END
