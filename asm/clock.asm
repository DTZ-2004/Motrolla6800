*
*  clock.asm - A (questionable) clock
*  Arya Trivedi and Dylan Zireva
*
*  Shows HH MM SS on the six digits (24-hour).
*    seconds 00-59, then back to 00 and minutes + 1
*    minutes 00-59, then back to 00 and hours + 1
*    hours   00-23, then back to 00
*
*  The time is stored in BCD (one decimal digit per 4 bits), so OUTBYT
*  shows it as normal decimal digits. To add 1: ADDA #1 then DAA
*  (DAA fixes e.g. $09 + 1 = $0A into $10).
*
*  The "second" is just DELAY burning time, so it's only right at the
*  default speed (100000 instructions/s). That's why it's questionable.
*
*  Run: load as a program, then on the keypad press D 0 0 0 0,
*  then type the start time as 6 digits, e.g. 2 3 5 9 5 5
*  (5 seconds before midnight, to watch everything roll over).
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
ONESEC  EQU     50000       DELAY count for one "second" (2 instructions each)
*
        ORG     $0000
* ---------- Type the start time HH MM SS (shown as you type) ----------
START   JSR     CLRDIS
        JSR     GETBYT
        STAA    HOURS
        JSR     GETBYT
        STAA    MINS
        JSR     GETBYT
        STAA    SECS
*
* ---------- Every "second" ----------
TICK    BSR     SHOW
        LDX     #ONESEC
        JSR     DELAY
*
        LDAA    SECS        seconds + 1
        ADDA    #1
        DAA
        STAA    SECS
        CMPA    #$60        reached 60?
        BNE     TICK
        CLR     SECS
*
        LDAA    MINS        minutes + 1
        ADDA    #1
        DAA
        STAA    MINS
        CMPA    #$60
        BNE     TICK
        CLR     MINS
*
        LDAA    HOURS       hours + 1
        ADDA    #1
        DAA
        STAA    HOURS
        CMPA    #$24        24-hour clock
        BNE     TICK
        CLR     HOURS
        BRA     TICK
*
* SHOW: HH MM SS across the six digits
SHOW    JSR     REDIS
        LDAA    HOURS
        JSR     OUTBYT
        LDAA    MINS
        JSR     OUTBYT
        LDAA    SECS
        JSR     OUTBYT
        RTS
*
HOURS   RMB     1           all three are BCD ($00-$23, $00-$59)
MINS    RMB     1
SECS    RMB     1
        END
