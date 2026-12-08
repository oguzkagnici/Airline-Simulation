package airline;

/** Runs the three phases of a scenario and reports the profit. */
public final class Simulation {

    private final Airline airline;

    public Simulation(Airline airline) {
        this.airline = airline;
    }

    public void run() {
        airline.buyDefaultFleet();
        airline.loadPassengers();
        airline.flyAllAircraft();
        airline.reportProfit();
    }
}
