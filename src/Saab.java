import java.awt.*;

public class Saab extends Car {

    private boolean turboOn = false;

    public Saab() {
        super(2, 125, Color.red, "Saab95");
    }

    public void setTurboOn() {
        turboOn = true;
    }

    public void setTurboOff() {
        turboOn = false;
    }

    @Override
    protected double speedFactor() {
        double turbo = turboOn ? 1.3 : 1;
        return getEnginePower() * 0.01 * turbo;
    }
}