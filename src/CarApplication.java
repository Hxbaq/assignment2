void main() {
    CarController cc = new CarController();

    cc.addCar(new Volvo());          // starts at (0, 0)

    Saab saab = new Saab();
    saab.setPosition(0, 100);        // different start position than the Volvo
    cc.addCar(saab);

    // Start a new view and send a reference to the controller
    cc.setView(new CarView("Huss Huss Huss", cc));
    cc.startTimer();
}