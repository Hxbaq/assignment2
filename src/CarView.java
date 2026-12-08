import javax.swing.*;
import java.awt.*;

/**
 * This class represents the full view of the MVC pattern of your car simulator.
 * It initializes with being center on the screen and attaching its controller in its state.
 * It communicates with the Controller by calling its methods when an action fires in
 * its components.
 **/

public class CarView extends JFrame {
    // Size of the area the cars drive in. Kept small enough to fit on laptop screens.
    public static final int X = 800;
    public static final int Y = 500;
    // Height of the button row under the cars
    private static final int BUTTON_HEIGHT = 120;

    // The controller member
    CarController carC;

    DrawPanel drawPanel = new DrawPanel(X, Y);

    JPanel controlPanel = new JPanel();

    JPanel gasPanel = new JPanel();
    JSpinner gasSpinner;
    int gasAmount = 50;
    JLabel gasLabel = new JLabel("Amount of gas");

    JButton gasButton = new JButton("Gas");
    JButton brakeButton = new JButton("Brake");
    JButton leftButton = new JButton("← Turn left ←");
    JButton rightButton = new JButton("→ Turn right →");
    JButton turboOnButton = new JButton("Saab Turbo on");
    JButton turboOffButton = new JButton("Saab Turbo off");

    JButton startButton = new JButton("Start all cars");
    JButton stopButton = new JButton("Stop all cars");

    // Constructor
    public CarView(String framename, CarController cc) {
        this.carC = cc;
        initComponents(framename);
    }

    // Sets everything in place and fits everything
    private void initComponents(String title) {
        this.setTitle(title);
        // Cars on top, all controls in one row underneath
        this.setLayout(new BorderLayout());
        this.add(drawPanel, BorderLayout.CENTER);
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        this.add(bottomPanel, BorderLayout.SOUTH);

        SpinnerModel spinnerModel =
                new SpinnerNumberModel(gasAmount, //initial value
                        0, //min
                        100, //max
                        1);//step
        gasSpinner = new JSpinner(spinnerModel);
        gasSpinner.addChangeListener(e -> {
                gasAmount = (int) ((JSpinner)e.getSource()).getValue();
        });

        gasPanel.setLayout(new BorderLayout());
        gasPanel.add(gasLabel, BorderLayout.PAGE_START);
        gasPanel.add(gasSpinner, BorderLayout.PAGE_END);

        bottomPanel.add(gasPanel);

        controlPanel.setLayout(new GridLayout(2,4));

        controlPanel.add(gasButton, 0);
        controlPanel.add(turboOnButton, 1);
        controlPanel.add(brakeButton, 2);
        controlPanel.add(turboOffButton, 3);
        controlPanel.add(leftButton, 4);
        controlPanel.add(rightButton, 5);
        controlPanel.setPreferredSize(new Dimension((X/2)+4, BUTTON_HEIGHT));
        bottomPanel.add(controlPanel);
        controlPanel.setBackground(Color.CYAN);


        startButton.setBackground(Color.blue);
        startButton.setForeground(Color.green);
        startButton.setPreferredSize(new Dimension(X/5-15, BUTTON_HEIGHT));
        bottomPanel.add(startButton);

        stopButton.setBackground(Color.red);
        stopButton.setForeground(Color.black);
        stopButton.setPreferredSize(new Dimension(X/5-15, BUTTON_HEIGHT));
        bottomPanel.add(stopButton);

        // Connect every button to the matching method in the controller
        gasButton.addActionListener(e -> {
            carC.gas(gasAmount);
        });
        brakeButton.addActionListener(e -> {
            carC.brake(gasAmount);
        });
        leftButton.addActionListener(e -> {
            carC.turnLeft();
        });

        rightButton.addActionListener(e -> {
            carC.turnRight();
        });
        startButton.addActionListener(e -> {
            carC.startEngine();
        });

        stopButton.addActionListener(e -> {
            carC.stopEngine();
        });

        turboOnButton.addActionListener(e -> {
            carC.setTurboOn();
        });

        turboOffButton.addActionListener(e -> {
            carC.setTurboOff();
        });
        // Make the window exactly as big as its contents
        this.pack();
        // Don't let the user shrink the window (the cars use the panel size as walls)
        this.setResizable(false);
        // Center the frame on the screen
        this.setLocationRelativeTo(null);
        // Make the frame visible
        this.setVisible(true);
        // Make sure the frame exits when "x" is pressed
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
}