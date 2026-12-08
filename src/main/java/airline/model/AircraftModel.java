package airline.model;

/**
 * The four aircraft the airline can operate, with the constants that describe
 * them. Keeping them in one place removes the four nearly identical subclasses
 * of the original implementation.
 */
public enum AircraftModel {

    JET(10_000, 18_000, 30, 10_000, 0.7, 5.0, 0.08, 5_000, 0.1),
    PROP(14_000, 23_000, 60, 6_000, 0.6, 0.9, 0.10, 2_000, 0.08),
    RAPID(80_000, 185_000, 120, 120_000, 5.3, 1.9, 0.20, 7_000, 0.1),
    WIDEBODY(135_000, 250_000, 450, 140_000, 3.0, 0.7, 0.15, 14_000, 0.1);

    private final double emptyWeight;
    private final double maxWeight;
    private final double floorArea;
    private final double fuelCapacity;
    private final double fuelConsumption;
    private final double aircraftTypeMultiplier;
    private final double flightConstant;
    private final double distanceConstant;
    private final double takeoffRatio;

    AircraftModel(double emptyWeight, double maxWeight, double floorArea, double fuelCapacity,
                  double fuelConsumption, double aircraftTypeMultiplier, double flightConstant,
                  double distanceConstant, double takeoffRatio) {
        this.emptyWeight = emptyWeight;
        this.maxWeight = maxWeight;
        this.floorArea = floorArea;
        this.fuelCapacity = fuelCapacity;
        this.fuelConsumption = fuelConsumption;
        this.aircraftTypeMultiplier = aircraftTypeMultiplier;
        this.flightConstant = flightConstant;
        this.distanceConstant = distanceConstant;
        this.takeoffRatio = takeoffRatio;
    }

    public double emptyWeight() {
        return emptyWeight;
    }

    public double maxWeight() {
        return maxWeight;
    }

    public double floorArea() {
        return floorArea;
    }

    public double fuelCapacity() {
        return fuelCapacity;
    }

    public double fuelConsumption() {
        return fuelConsumption;
    }

    public double aircraftTypeMultiplier() {
        return aircraftTypeMultiplier;
    }

    public double flightConstant() {
        return flightConstant;
    }

    public double distanceConstant() {
        return distanceConstant;
    }

    public double takeoffRatio() {
        return takeoffRatio;
    }
}
