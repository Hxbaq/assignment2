import java.awt.*;

public class Volvo extends Car {

    private static final double TRIM_FACTOR = 1.25;

    public Volvo() {
        super(4, 100, Color.black, "Volvo240");
    }

    @Override
    protected double speedFactor() {
        return getEnginePower() * 0.01 * TRIM_FACTOR;
    }
}