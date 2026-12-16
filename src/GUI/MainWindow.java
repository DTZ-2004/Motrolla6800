package GUI;

import Hardware.*;

import javax.swing.*;
import java.io.*;
import java.awt.*;

// COSC 3P92 Final Project - Phase 3
// Arya Trivedi and Dylan Zireva
//
// The main window. Layout idea:
//
//   +-----------------------------------------------------------+
//   | File: Load Program... | Load ROM... | Exit                 |   <- menu bar
//   | [Reset] [Run] [Stop] [Step]   Speed: [-----slider-----]    |   <- buttons
//   +------------------------------+----------------------------+
//   |  DisplayPanel (6 digits)     |  RegisterPanel             |
//   |  LedPanel (8 LEDs)           |  A B X SP PC  H I N Z V C  |
//   +------------------------------+----------------------------+
//   |  KeypadPanel (RESET + 0-F)   |  MemoryPanel               |
//   |  ArrowPanel (4 arrows)       |  [address] 16 x 16 bytes   |
//   +------------------------------+----------------------------+
//
// A Swing Timer redraws everything 30 times a second, so the display and
// LEDs update while the CPU runs on its own thread.
public class MainWindow extends JFrame {

    private Computer computer;
    private DisplayPanel displayPanel;
    private LedPanel ledPanel;
    private RegisterPanel registerPanel;
    private MemoryPanel memoryPanel;
    private Timer timer;

    public MainWindow(Computer computer) {
        super("Motorola 6800 ET-3400 Emulator");
        this.computer = computer;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        displayPanel = new DisplayPanel(computer.getDisplay());
        ledPanel = new LedPanel(computer.getLeds());
        registerPanel = new RegisterPanel(computer.getCpu(), computer);
        memoryPanel = new MemoryPanel(computer.getMemory());

        // left side: display, LEDs, keypad, arrows (top to bottom)
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(displayPanel);
        left.add(ledPanel);
        left.add(new KeypadPanel(computer.getKeypad(), computer));
        left.add(new ArrowPanel(computer.getArrows()));

        // right side: registers on top, memory below
        JPanel right = new JPanel(new BorderLayout());
        right.add(registerPanel, BorderLayout.NORTH);
        right.add(memoryPanel, BorderLayout.CENTER);

        setJMenuBar(createMenu());
        add(createControls(), BorderLayout.NORTH);
        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);

        timer = new Timer(33, e -> refresh());
        timer.start();
    }

    // File menu: Load Program, Load ROM, Exit.
    private JMenuBar createMenu() {
        JMenu file = new JMenu("File");

        JMenuItem loadProgram = new JMenuItem("Load Program...");
        loadProgram.addActionListener(e -> loadFile(false));
        file.add(loadProgram);

        JMenuItem loadRom = new JMenuItem("Load ROM...");
        loadRom.addActionListener(e -> loadFile(true));
        file.add(loadRom);

        file.addSeparator();
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> System.exit(0));
        file.add(exit);

        JMenuBar bar = new JMenuBar();
        bar.add(file);
        return bar;
    }

    // Reset / Run / Stop / Step buttons and the speed slider.
    private JPanel createControls() {
        JButton reset = new JButton("Reset");
        reset.addActionListener(e -> computer.reset());

        JButton run = new JButton("Run");
        run.addActionListener(e -> computer.run());

        JButton stop = new JButton("Stop");
        stop.addActionListener(e -> computer.stop());

        JButton step = new JButton("Step");
        step.addActionListener(e -> computer.step());

        // Speed in powers of 10: slider 0 = 1 instruction/second ... 6 = 1,000,000/second.
        // Starts at 5 (100,000/second, Computer's default).
        JSlider speed = new JSlider(0, 6, 5);
        speed.setMajorTickSpacing(1);
        speed.setPaintTicks(true);
        speed.setSnapToTicks(true);
        JLabel speedLabel = new JLabel("100000 /s");
        speed.addChangeListener(e -> {
            int ips = (int) Math.pow(10, speed.getValue());
            computer.setSpeed(ips);
            speedLabel.setText(ips + " /s");
        });

        JPanel panel = new JPanel();
        panel.add(reset);
        panel.add(run);
        panel.add(stop);
        panel.add(step);
        panel.add(new JLabel("   Speed:"));
        panel.add(speed);
        panel.add(speedLabel);
        return panel;
    }

    // Pick an .s19 file and load it as a program (RAM) or as the ROM.
    private void loadFile(boolean asRom) {
        JFileChooser chooser = new JFileChooser(new File("."));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        String path = chooser.getSelectedFile().getPath();
        try {
            if (asRom) computer.loadRom(path);
            else computer.loadProgram(path);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not load file:\n" + ex.getMessage(),
                    "Load error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Called 30 times a second by the timer: redraw everything.
    private void refresh() {
        displayPanel.repaint();
        ledPanel.repaint();
        registerPanel.refresh();
        memoryPanel.refresh();
    }
}