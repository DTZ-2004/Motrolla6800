package GUI;

import Hardware.Computer;

import javax.swing.JFrame;
import javax.swing.Timer;

// COSC 3P92 Final Project - Phase 3
// Arya Trivedi and Dylan Zireva
//
// The main window. Layout idea:
//
//   +-----------------------------------------------------------+
//   | File: Load Program... | Load ROM... | Exit                 |   <- menu bar
//   | [Reset] [Run] [Stop] [Step]   Speed: [-----slider-----]    |   <- buttons
//   +------------------------------+----------------------------+
//   |  GUI.DisplayPanel (6 digits)     |  GUI.RegisterPanel             |
//   |  GUI.LedPanel (8 LEDs)           |  A B X SP PC  H I N Z V C  |
//   +------------------------------+----------------------------+
//   |  GUI.KeypadPanel (RESET + 0-F)   |  GUI.MemoryPanel               |
//   |  GUI.ArrowPanel (4 arrows)       |  [address] 16 x 16 bytes   |
//   +------------------------------+----------------------------+
//
// A Swing Timer redraws everything 30 times a second, so the display and
// LEDs update while the Hardware.CPU runs on its own thread.

public class MainWindow extends JFrame {

    private Computer computer;
    private DisplayPanel displayPanel;
    private LedPanel ledPanel;
    private KeypadPanel keypadPanel;
    private ArrowPanel arrowPanel;
    private RegisterPanel registerPanel;
    private MemoryPanel memoryPanel;
    private Timer timer;

    public MainWindow(Computer computer) {
        super("Hardware.Computer -> Motorola 6800 ET-3400 Emulator");
        this.computer = computer;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // TODO: build panels, buildMenu(), buildControls(), layout, pack()
        // TODO: refreshTimer = new Timer(33, e -> refresh()); refreshTimer.start();

    }

    //
    //
    private void createMenu() {}

    //
    private void createControls() {
    }

    private void refresh() {

    }


}
