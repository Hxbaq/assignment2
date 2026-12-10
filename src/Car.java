// This basically imports graphics in java 
import java.awt.*;

public abstract class Car implements Movable {

    // Directions on the screen. Swing's y-axis points DOWN, so SOUTH means y increases.
    // The order is counter-clockwise on screen, so a left turn is +1 and a right turn is -1 (+3).
    private static final int SOUTH = 0;
    private static final int EAST = 1;
    private static final int NORTH = 2;
    private static final int WEST = 3;

    private final int nrDoors;
    private final double enginePower;
    private double currentSpeed;
    private double x = 0;
    private double y = 0;
    private int direction = SOUTH;
    private Color color;
    private final String modelName;

    public Car(int nrDoors, double enginePower, Color color, String modelName) {
        this.nrDoors = nrDoors;
        this.enginePower = enginePower;
        this.color = color;
        this.modelName = modelName;
        this.currentSpeed = 0;
    }

    public int getNrDoors() {
        return nrDoors;
    }

    public double getEnginePower() {
        return enginePower;
    }

    public double getCurrentSpeed() {
        return currentSpeed;
    }

    public String getModelName() {
        return modelName;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color clr) {
        color = clr;
    }

    public void startEngine() {
        currentSpeed = Math.min(0.1, enginePower);
    }

    public void stopEngine() {
        currentSpeed = 0;
    }

    protected abstract double speedFactor();

    private void incrementSpeed(double amount) {
        currentSpeed = Math.min(enginePower, currentSpeed + speedFactor() * amount);
    }

    private void decrementSpeed(double amount) {
        currentSpeed = Math.max(0, currentSpeed - speedFactor() * amount);
    }

    public void gas(double amount) {
        if (amount >= 0 && amount <= 1) {
            incrementSpeed(amount);
        }
    }

    public void brake(double amount) {
        if (amount >= 0 && amount <= 1) {
            decrementSpeed(amount);
        }
    }

    @Override
    public void move() {
        switch (direction) {
            case SOUTH -> y += currentSpeed;
            case EAST  -> x += currentSpeed;
            case NORTH -> y -= currentSpeed;
            case WEST  -> x -= currentSpeed;
        }
    }

    @Override
    public void turnLeft() {
        direction = (direction + 1) % 4;
    }

    @Override
    public void turnRight() {
        direction = (direction + 3) % 4;
    }

    public void reverseDirection() {
        direction = (direction + 2) % 4;
    }
}