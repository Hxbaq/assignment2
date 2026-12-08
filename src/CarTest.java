/**
 * Simple tests for Car, Volvo and Saab.
 * Run the main method: every test prints SUCCESS or FAILURE,
 * and a summary is printed at the end.
 */
public class CarTest {

    private static int passed = 0;
    private static int failed = 0;

    private static void reportResult(String testName, boolean success) {
        if (success) {
            passed++;
        } else {
            failed++;
        }
        System.out.println((success ? "SUCCESS: " : "FAILURE: ") + testName);
    }

    // ---------- Initial state ----------

    private static void testNewCarIsStandingStill() {
        Volvo volvo = new Volvo();
        Saab saab = new Saab();
        boolean result = volvo.getCurrentSpeed() == 0 && saab.getCurrentSpeed() == 0;
        reportResult("New cars have speed 0", result);
    }

    private static void testNewCarStartsAtOrigin() {
        Volvo volvo = new Volvo();
        boolean result = volvo.getX() == 0 && volvo.getY() == 0;
        reportResult("New car starts at position (0, 0)", result);
    }

    private static void testModelNamesMatchPictures() {
        // DrawPanel loads "pics/<modelName>.jpg", so these names must match the files
        boolean result = new Volvo().getModelName().equals("Volvo240")
                && new Saab().getModelName().equals("Saab95");
        reportResult("Model names match the picture files", result);
    }

    // ---------- Engine ----------

    private static void testStartEngine() {
        Saab saab = new Saab();
        saab.startEngine();
        boolean result = saab.getCurrentSpeed() == 0.1;
        reportResult("Starting the engine gives speed 0.1", result);
    }

    private static void testStopEngine() {
        Saab saab = new Saab();
        saab.startEngine();
        saab.stopEngine();
        boolean result = saab.getCurrentSpeed() == 0;
        reportResult("Stopping the engine gives speed 0", result);
    }

    // ---------- Gas and brake ----------

    private static void testGasIncreasesSpeed() {
        Saab saab = new Saab();
        saab.startEngine();
        double speedBefore = saab.getCurrentSpeed();
        saab.gas(0.5);
        boolean result = saab.getCurrentSpeed() > speedBefore;
        reportResult("Gas increases speed", result);
    }

    private static void testBrakeDecreasesSpeed() {
        Saab saab = new Saab();
        saab.startEngine();
        saab.gas(0.5);
        double speedBefore = saab.getCurrentSpeed();
        saab.brake(0.5);
        boolean result = saab.getCurrentSpeed() < speedBefore;
        reportResult("Brake decreases speed", result);
    }

    private static void testGasDoesNotDecreaseSpeed() {
        Volvo volvo = new Volvo();
        volvo.startEngine();
        double speedBefore = volvo.getCurrentSpeed();
        volvo.gas(0.5);
        boolean result = volvo.getCurrentSpeed() >= speedBefore;
        reportResult("Gas never decreases speed", result);
    }

    private static void testBrakeDoesNotIncreaseSpeed() {
        Volvo volvo = new Volvo();
        volvo.startEngine();
        volvo.gas(0.5);
        double speedBefore = volvo.getCurrentSpeed();
        volvo.brake(0.5);
        boolean result = volvo.getCurrentSpeed() <= speedBefore;
        reportResult("Brake never increases speed", result);
    }

    private static void testMaximumSpeed() {
        Saab saab = new Saab();
        saab.startEngine();
        for (int i = 0; i < 1000; i++) {
            saab.gas(1);
        }
        boolean result = saab.getCurrentSpeed() <= saab.getEnginePower();
        reportResult("Speed never exceeds engine power", result);
    }

    private static void testMinimumSpeed() {
        Saab saab = new Saab();
        saab.startEngine();
        for (int i = 0; i < 1000; i++) {
            saab.brake(1);
        }
        boolean result = saab.getCurrentSpeed() >= 0;
        reportResult("Speed never goes below 0", result);
    }

    private static void testInvalidGasAmount() {
        Saab saab = new Saab();
        saab.startEngine();
        double speedBefore = saab.getCurrentSpeed();
        saab.gas(1.5);
        saab.gas(-0.5);
        boolean result = saab.getCurrentSpeed() == speedBefore;
        reportResult("Gas ignores values outside [0, 1]", result);
    }

    private static void testInvalidBrakeAmount() {
        Saab saab = new Saab();
        saab.startEngine();
        saab.gas(0.5);
        double speedBefore = saab.getCurrentSpeed();
        saab.brake(1.5);
        saab.brake(-0.5);
        boolean result = saab.getCurrentSpeed() == speedBefore;
        reportResult("Brake ignores values outside [0, 1]", result);
    }

    // ---------- Saab turbo ----------

    private static void testTurboGivesMoreSpeed() {
        Saab slowSaab = new Saab();
        Saab fastSaab = new Saab();
        slowSaab.setTurboOff();
        fastSaab.setTurboOn();
        slowSaab.gas(0.5);
        fastSaab.gas(0.5);
        boolean result = fastSaab.getCurrentSpeed() > slowSaab.getCurrentSpeed();
        reportResult("Turbo on gives more speed than turbo off", result);
    }

    private static void testTurboOffAgain() {
        Saab saab = new Saab();
        Saab normalSaab = new Saab();
        saab.setTurboOn();
        saab.setTurboOff();
        saab.gas(0.5);
        normalSaab.gas(0.5);
        boolean result = saab.getCurrentSpeed() == normalSaab.getCurrentSpeed();
        reportResult("Turning turbo off again gives normal speed", result);
    }

    // ---------- Movement and turning ----------
    // Swing's y-axis points DOWN. A new car drives down the screen (y grows).

    private static void testMoveForward() {
        Volvo volvo = new Volvo();
        volvo.startEngine();
        volvo.move();
        boolean result = volvo.getX() == 0 && volvo.getY() > 0;
        reportResult("New car moves down the screen", result);
    }

    private static void testCarWithoutSpeedDoesNotMove() {
        Volvo volvo = new Volvo();
        volvo.move();
        boolean result = volvo.getX() == 0 && volvo.getY() == 0;
        reportResult("Car with speed 0 does not move", result);
    }

    private static void testTurnLeftOnScreen() {
        // Driving down the screen, the driver's left is the screen's right (x grows)
        Volvo volvo = new Volvo();
        volvo.startEngine();
        volvo.turnLeft();
        volvo.move();
        boolean result = volvo.getX() > 0 && volvo.getY() == 0;
        reportResult("Turn left while driving down goes right on screen", result);
    }

    private static void testTurnRightOnScreen() {
        // Driving down the screen, the driver's right is the screen's left (x shrinks)
        Volvo volvo = new Volvo();
        volvo.setPosition(10, 10);
        volvo.startEngine();
        volvo.turnRight();
        volvo.move();
        boolean result = volvo.getX() < 10 && volvo.getY() == 10;
        reportResult("Turn right while driving down goes left on screen", result);
    }

    private static void testFourLeftTurnsIsFullCircle() {
        Volvo volvo = new Volvo();
        volvo.startEngine();
        for (int i = 0; i < 4; i++) {
            volvo.turnLeft();
        }
        volvo.move();
        boolean result = volvo.getX() == 0 && volvo.getY() > 0;
        reportResult("Four left turns face the original direction", result);
    }

    private static void testLeftThenRightCancels() {
        Volvo volvo = new Volvo();
        volvo.startEngine();
        volvo.turnLeft();
        volvo.turnRight();
        volvo.move();
        boolean result = volvo.getX() == 0 && volvo.getY() > 0;
        reportResult("Left then right gives the original direction", result);
    }

    private static void testReverseDirection() {
        Volvo volvo = new Volvo();
        volvo.setPosition(10, 10);
        volvo.startEngine();
        volvo.reverseDirection();
        volvo.move();
        boolean result = volvo.getX() == 10 && volvo.getY() < 10;
        reportResult("Reverse direction moves the opposite way", result);
    }

    // ---------- Run all tests ----------

    public static void main(String[] args) {
        testNewCarIsStandingStill();
        testNewCarStartsAtOrigin();
        testModelNamesMatchPictures();

        testStartEngine();
        testStopEngine();

        testGasIncreasesSpeed();
        testBrakeDecreasesSpeed();
        testGasDoesNotDecreaseSpeed();
        testBrakeDoesNotIncreaseSpeed();
        testMaximumSpeed();
        testMinimumSpeed();
        testInvalidGasAmount();
        testInvalidBrakeAmount();

        testTurboGivesMoreSpeed();
        testTurboOffAgain();

        testMoveForward();
        testCarWithoutSpeedDoesNotMove();
        testTurnLeftOnScreen();
        testTurnRightOnScreen();
        testFourLeftTurnsIsFullCircle();
        testLeftThenRightCancels();
        testReverseDirection();

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
    }
}