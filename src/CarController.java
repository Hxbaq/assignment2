import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

/*
 * This class represents the Controller part in the MVC pattern.
 * Its responsibilities are to listen to the View and responds in a appropriate manner by
 * modifying the model state and the updating the view.
 */

public class CarController {
    // The delay (ms) corresponds to 20 updates/second (hz)
    private final int delay = 50;
    // The timer is started with a listener (see below) that executes the statements
    // each step between delays.
    private Timer timer = new Timer(delay, new TimerListener());

    // The frame that represents this instance View of the MVC pattern
    CarView frame;
    // TODO A list of cars, modify if needed
    ArrayList<Car> cars = new ArrayList<>();

    public void startTimer() {
        this.timer.start();
    }

    /* Each step, the TimerListener moves all cars in the list and tells the
     * view to update its images. TODO Change this method to your needs.
     */
    private class TimerListener implements ActionListener {
        public void actionPerformed(ActionEvent e) {

            for (Car car : cars) {
                car.move();
                checkCollision(car);
                int x = (int) Math.round(car.getX());
                int y = (int) Math.round(car.getY());
                frame.drawPanel.moveit(car,x, y);
                // repaint() calls the paintComponent method of the panel
                frame.drawPanel.revalidate();
                frame.drawPanel.repaint();
            }

        }
    }
    private void checkCollision(Car car) {
        int maxX = frame.drawPanel.getWidth()
                - frame.drawPanel.getCarWidth(car);

        int maxY = frame.drawPanel.getHeight()
                - frame.drawPanel.getCarHeight(car);

        if (car.getX() < 0 || car.getX() > maxX ||
                car.getY() < 0 || car.getY() > maxY) {

            car.stopEngine();

            car.setPosition(
                    Math.max(0, Math.min(car.getX(), maxX)),
                    Math.max(0, Math.min(car.getY(), maxY))
            );

            car.reverseDirection();
            car.startEngine();
        }
    }


    void gas(int amount) {
        //TODO adapt to your needs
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
            if (car instanceof Saab) {
                ((Saab) car).setTurboOn();
            }
        }
    }

    void setTurboOff() {
        for (Car car : cars) {
            if (car instanceof Saab) {
                ((Saab) car).setTurboOff();
            }
        }
    }
}