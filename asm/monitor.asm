*
*  monitor.asm - COSC 3P92 Phase 3 monitor ROM
*  Arya Trivedi and Dylan Zireva
*
*  Boots on RESET, shows "CPU UP", and runs keypad commands:
*     D (DO)   - type 4 hex digits = address, then run the program there
*     E (EXAM) - type 4 hex digits = address, show address + byte
*     F (FWD)  - (while examining) go to the next address
*     C (CHAN) - (while examining) type 2 hex digits = new byte
*     any other key while examining goes back to "CPU UP".
*
*  User programs call the subroutines through the JUMP TABLE at $F800,
*  so their addresses never change even if the monitor code moves.
*  A program can end with RTS or SWI: both come back to the monitor.
*
*  Assemble:  as0 monitor.asm      -> monitor.s19 (load as ROM)
*
* ---------- Hardware addresses ----------
KEYBRD  EQU     $C000       keypad (read $C006 / $C005 / $C003 = columns)
DIGIT0  EQU     $C160       leftmost display digit (next digits: -$10 each)
ARROWS  EQU     $C200       arrow buttons (read = which, clears IRQ)
LEDS    EQU     $C300       8 LEDs (bit 7 = leftmost)
*
* ---------- Monitor RAM variables ($00F0-$00FF) ----------
DIGADR  EQU     $00F0       2 bytes: address of the next digit OUTCH writes
ADDR    EQU     $00F2       2 bytes: address typed for DO / EXAM
XSAVE   EQU     $00F4       2 bytes: X saved by OUTCH and REDIS
KEYTMP  EQU     $00F6       1 byte:  high digit while GETBYT reads the low one
IRQJMP  EQU     $00F7       3 bytes: JMP <user IRQ handler> (set by programs)
XSAV2   EQU     $00FA       2 bytes: X saved by OUTHEX
STACK   EQU     $0FFF       top of the stack
*
        ORG     $F800
*
* ---------- Jump table (user programs call these) ----------
        JMP     REDIS       $F800  DIGADR = leftmost digit
        JMP     OUTCH       $F803  show segment pattern in A, move right
        JMP     DIGADD      $F806  move DIGADR one digit right
        JMP     OUTHEX      $F809  show low 4 bits of A as a hex digit
        JMP     OUTBYT      $F80C  show A as two hex digits
        JMP     CLRDIS      $F80F  blank all 6 digits, then REDIS
        JMP     GETKEY      $F812  wait for a key, return 0-F in A
        JMP     GETBYT      $F815  read 2 keys, return the byte in A
        JMP     DELAY       $F818  burn time (X = how long)
        JMP     LEDOUT      $F81B  show A on the LEDs
        JMP     MAIN        $F81E  return to the monitor
*
* ---------- Start-up ----------
* RESET: set the stack, put "JMP IRQDEF" in IRQJMP, turn the LEDs off,
* then fall into MAIN.
RESET   LDS     #STACK
        LDAA    #$7E        $7E = JMP (extended) opcode
        STAA    IRQJMP
        LDX     #IRQDEF
        STX     IRQJMP+1
        CLRA
        JSR     LEDOUT
*
* ---------- Command loop ----------
* MAIN: show "CPU UP", wait for D (DO) or E (EXAM). Other keys are ignored.
MAIN    LDS     #STACK
        JSR     REDIS
        LDX     #PROMPT
MAIN1   LDAA    0,X         show the 6 prompt characters
        JSR     OUTCH
        INX
        CPX     #PROMPT+6
        BNE     MAIN1
MAIN2   JSR     GETKEY
        CMPA    #$0D
        BEQ     DOCMD
        CMPA    #$0E
        BEQ     EXCMD
        BRA     MAIN2
*
* DOCMD: read a 4-digit address and JSR to it. When the program
* returns (RTS), go back to MAIN.
DOCMD   JSR     CLRDIS
        JSR     GETADR
        LDX     ADDR
        JSR     0,X         run the user program
        JMP     MAIN
*
* EXCMD: read a 4-digit address, then show it with its byte:
*   AAAA DD
* F = next address, C = type a new byte, anything else = MAIN.
EXCMD   JSR     CLRDIS
        JSR     GETADR
EXSHOW  JSR     REDIS
        LDAA    ADDR        address (4 digits)
        JSR     OUTBYT
        LDAA    ADDR+1
        JSR     OUTBYT
        LDX     ADDR        the byte stored there (2 digits)
        LDAA    0,X
        JSR     OUTBYT
EXKEY   JSR     GETKEY
        CMPA    #$0F
        BEQ     EXFWD
        CMPA    #$0C
        BEQ     EXCHAN
        JMP     MAIN
*
* FWD: next address
EXFWD   LDX     ADDR
        INX
        STX     ADDR
        BRA     EXSHOW
*
* CHAN: show "--" in the data digits, read a new byte, store it.
* EXSHOW then reads it back, so writing to ROM visibly does nothing.
EXCHAN  LDAA    #$20        point DIGADR at digit 5 ($C120)
        STAA    DIGADR+1
        LDAA    #$01        segment g = "-"
        JSR     OUTCH
        JSR     OUTCH
        LDAA    #$20        back to digit 5 for the typed digits
        STAA    DIGADR+1
        JSR     GETBYT
        LDX     ADDR
        STAA    0,X
        BRA     EXSHOW
*
* GETADR: read 4 hex digits (2 bytes) into ADDR.
GETADR  JSR     GETBYT
        STAA    ADDR
        JSR     GETBYT
        STAA    ADDR+1
        RTS
*
* ---------- Display subroutines ----------
* REDIS: DIGADR = DIGIT0 ($C160). Keeps A, B, X.
REDIS   STX     XSAVE
        LDX     #DIGIT0
        STX     DIGADR
        LDX     XSAVE
        RTS
*
* OUTCH: write the segment pattern in A to the digit at DIGADR,
* then DIGADD. Keeps A, B, X.
OUTCH   STX     XSAVE
        LDX     DIGADR
        STAA    0,X
        LDX     XSAVE
*       (falls into DIGADD)
*
* DIGADD: DIGADR = DIGADR - $10 (one digit to the right). Keeps A, B, X.
* Only the low byte changes ($60 -> $50 -> ... -> $10).
DIGADD  PSHA
        LDAA    DIGADR+1
        SUBA    #$10
        STAA    DIGADR+1
        PULA
        RTS
*
* OUTHEX: show the low 4 bits of A as a hex digit. Keeps A, B, X.
* Finds the pattern by starting X at HEXSEG and adding 1 per count.
OUTHEX  PSHA
        STX     XSAV2
        LDX     #HEXSEG
        ANDA    #$0F        (sets Z if the digit is 0)
OUTHX1  BEQ     OUTHX2
        INX
        DECA
        BRA     OUTHX1
OUTHX2  LDAA    0,X         segment pattern
        LDX     XSAV2
        BSR     OUTCH
        PULA
        RTS
*
* OUTBYT: show A as two hex digits (high 4 bits first). Keeps A, B, X.
OUTBYT  PSHA
        LSRA
        LSRA
        LSRA
        LSRA
        BSR     OUTHEX
        PULA
        BSR     OUTHEX
        RTS
*
* CLRDIS: blank all 6 digits, then REDIS. Keeps A, B, X.
CLRDIS  PSHA
        PSHB
        BSR     REDIS
        CLRA
        LDAB    #6
CLRD1   BSR     OUTCH
        DECB
        BNE     CLRD1
        BSR     REDIS
        PULB
        PULA
        RTS
*
* ---------- Keypad subroutines ----------
* GETKEY: wait until every key is up, wait for a key, wait for it to be
* let go, then return its value 0-F in A. Changes X.
GETKEY  BSR     SCAN
        BCS     GETKEY      a key is still down from last time
GETK1   BSR     SCAN
        BCC     GETK1       nothing pressed yet
        PSHA
GETK2   BSR     SCAN
        BCS     GETK2       wait for release
        PULA
        RTS
*
* SCAN: look at the keypad once.
* Key down: C = 1 and the key (0-F) in A.   No key: C = 0.
* Each column read gives 0 bits for pressed keys, so COMA turns them
* into 1 bits. The first 1 bit (from D0 up) picks the key in KEYTAB.
SCAN    LDX     #KEYTAB     left column
        LDAA    KEYBRD+6
        COMA
        ANDA    #$3F
        BNE     SCAN1
        LDX     #KEYTAB+6   centre column
        LDAA    KEYBRD+5
        COMA
        ANDA    #$3F
        BNE     SCAN1
        LDX     #KEYTAB+12  right column
        LDAA    KEYBRD+3
        COMA
        ANDA    #$3F
        BNE     SCAN1
        CLC                 no key
        RTS
SCAN1   LSRA                lowest bit into C
        BCS     SCAN2
        INX
        BRA     SCAN1
SCAN2   LDAA    0,X
        SEC
        RTS
*
* GETBYT: read 2 keys, showing each one, and return the byte in A.
* Changes X.
GETBYT  BSR     GETKEY      high digit
        JSR     OUTHEX
        ASLA
        ASLA
        ASLA
        ASLA
        STAA    KEYTMP
        BSR     GETKEY      low digit
        JSR     OUTHEX
        ORAA    KEYTMP
        RTS
*
* ---------- Other subroutines ----------
* DELAY: count X down to 0 (bigger X = longer pause). X ends at 0.
DELAY   DEX
        BNE     DELAY
        RTS
*
* LEDOUT: show A on the LEDs. Keeps A, B, X.
LEDOUT  STAA    LEDS
        RTS
*
* ---------- Interrupts ----------
* IRQ vector -> here -> whatever JMP is stored at IRQJMP in RAM.
IRQENT  JMP     IRQJMP
*
* Default IRQ handler (no program has set one): read ARROWS to clear it.
IRQDEF  LDAA    ARROWS
        RTI
*
* SWI: a user program can end with SWI to get back to the monitor.
SWIENT  JMP     MAIN
*
* NMI: not used.
NMIENT  RTI
*
* ---------- Tables ----------
* Segment patterns for 0-F (dp a b c d e f g), EE-3401 Unit 7 Figure 7-27
HEXSEG  FCB     $7E,$30,$6D,$79,$33,$5B,$5F,$70
        FCB     $7F,$7B,$77,$1F,$4E,$3D,$4F,$47
*
* Key for each row bit (D0 first) in each column (EE-3401 Unit 8)
KEYTAB  FCB     $0D,$0A,$07,$04,$01,$00     left   ($C006)
        FCB     $0E,$0B,$08,$05,$02,$FF     centre ($C005)
        FCB     $0F,$0C,$09,$06,$03,$FF     right  ($C003)
*
* "CPU UP" (like the real ET-3400)
PROMPT  FCB     $4E,$67,$3E,$00,$3E,$67
*
* ---------- Vectors ----------
        ORG     $FFF8
        FDB     IRQENT      $FFF8 IRQ
        FDB     SWIENT      $FFFA SWI
        FDB     NMIENT      $FFFC NMI
        FDB     RESET       $FFFE RESET
        END
