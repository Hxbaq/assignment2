// Java's window library 
import javax.swing.*;
// the "something happened" message the timer sends each tick
import java.awt.event.ActionEvent;
// an interface for "code that reacts to an event"
import java.awt.event.ActionListener;

import java.util.ArrayList;

/*
 * This class represents the Controller part in the MVC pattern.
 * Its responsibilities are to listen to the View and respond in an appropriate manner by
 * modifying the model state and then updating the view.
 */
public class CarController {
    // The delay (ms) corresponds to 20 updates/second (hz)
    private static final int DELAY = 50;
    // The timer is started with a listener (see below) that executes the statements
    // each step between delays.
    private final Timer timer = new Timer(DELAY, new TimerListener());

    // The frame that represents this instance View of the MVC pattern
    private CarView frame;
    private final ArrayList<Car> cars = new ArrayList<>();

    public void addCar(Car car) {
        cars.add(car);
    }

    public void setView(CarView frame) {
        this.frame = frame;
    }

    public void startTimer() {
        timer.start();
    }

    /* Each step, the TimerListener moves all cars in the list, keeps them inside the
     * panel, and then tells the view to repaint ONCE.
     */
    private class TimerListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {
            for (Car car : cars) {
                car.move();
                checkCollision(car);
                int x = (int) Math.round(car.getX());
                int y = (int) Math.round(car.getY());
                frame.drawPanel.moveit(car, x, y);
            }
            // repaint() calls the paintComponent method of the panel
            frame.drawPanel.repaint();
        }
    }

    // If the car has left the panel: stop it, put it back at the edge,
    // turn it around and start it again.
    private void checkCollision(Car car) {
        int maxX = frame.drawPanel.getWidth() - frame.drawPanel.getCarWidth(car);
        int maxY = frame.drawPanel.getHeight() - frame.drawPanel.getCarHeight(car);

        if (car.getX() < 0 || car.getX() > maxX || car.getY() < 0 || car.getY() > maxY) {
            car.stopEngine();
            car.setPosition(
                    Math.max(0, Math.min(car.getX(), maxX)),
                    Math.max(0, Math.min(car.getY(), maxY))
            );
            car.reverseDirection();
            car.startEngine();
        }
    }

    // Calls to the model when buttons are pressed in the view

    void gas(int amount) {
        double gas = ((double) amount) / 100;
        for (Car car : cars) {
            car.gas(gas);
        }
    }

    void brake(int amount) {
        double brake = ((double) amount) / 100;
        for (Car car : cars) {
            car.brake(brake);
        }
    }

    void turnLeft() {
        for (Car car : cars) {
            car.turnLeft();
        }
    }

    void turnRight() {
        for (Car car : cars) {
            car.turnRight();
        }
    }

    void startEngine() {
        for (Car car : cars) {
            car.startEngine();
        }
    }

    void stopEngine() {
        for (Car car : cars) {
            car.stopEngine();
        }
    }

    void setTurboOn() {
        for (Car car : cars) {
            if (car instanceof Saab saab) {
                saab.setTurboOn();
            }
        }
    }

    void setTurboOff() {
        for (Car car : cars) {
            if (car instanceof Saab saab) {
                saab.setTurboOff();
            }
        }
    }
}