package airline.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** An airport: a location, a fuel price, an operation fee and a capacity. */
public final class Airport {

    private final long id;
    private final double x;
    private final double y;
    private final double fuelCost;
    private final double operationFee;
    private final AirportType type;
    private final int aircraftCapacity;
    private final List<Passenger> passengers = new ArrayList<>();

    private int aircraftCount;

    public Airport(long id, AirportType type, double x, double y, double fuelCost, double operationFee, int aircraftCapacity) {
        this.id = id;
        this.type = type;
        this.x = x;
        this.y = y;
        this.fuelCost = fuelCost;
        this.operationFee = operationFee;
        this.aircraftCapacity = aircraftCapacity;
    }

    public long id() {
        return id;
    }

    public AirportType type() {
        return type;
    }

    public double fuelCost() {
        return fuelCost;
    }

    public double distanceTo(Airport other) {
        return Math.hypot(other.x - x, other.y - y);
    }

    public int aircraftCount() {
        return aircraftCount;
    }

    public void addAircraft() {
        aircraftCount++;
    }

    public void removeAircraft() {
        aircraftCount--;
    }

    public boolean isFull() {
        return aircraftCount >= aircraftCapacity;
    }

    public List<Passenger> passengers() {
        return passengers;
    }

    public void addPassenger(Passenger passenger) {
        passengers.add(passenger);
    }

    public void removePassenger(Passenger passenger) {
        passengers.remove(passenger);
    }

    public double departAircraft(Aircraft aircraft) {
        return operationFee * fullnessCoefficient() * aircraft.weightRatio() * type.departureConstant();
    }

    public double landAircraft(Aircraft aircraft) {
        return operationFee * fullnessCoefficient() * aircraft.weightRatio() * type.landingConstant();
    }

    /** The busier the airport, the more expensive every operation becomes. */
    private double fullnessCoefficient() {
        double ratio = (double) aircraftCount / aircraftCapacity;
        return 0.6 * Math.pow(Math.E, ratio);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Airport airport && airport.id == id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Airport{" + id + "}";
    }
}
