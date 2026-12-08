package airline.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A passenger aircraft: a weight budget, a fuel tank, a cabin and the passengers
 * on board.
 *
 * <p>Every aircraft in the simulation carries passengers, so the original
 * {@code Aircraft}/{@code PassengerAircraft} split has been folded into this one
 * class. The differences between models live in {@link AircraftModel}.
 */
public final class Aircraft {

    private static final double FUEL_WEIGHT = 0.7;

    private final AircraftModel model;
    private final double operationFee;
    private final int[] seats = new int[SeatClass.count()];
    private final int[] occupiedSeats = new int[SeatClass.count()];
    private final List<Passenger> passengers = new ArrayList<>();

    private Airport currentAirport;
    private double weight;
    private double fuel;

    public Aircraft(AircraftModel model, Airport currentAirport, double operationFee) {
        this.model = model;
        this.currentAirport = currentAirport;
        this.operationFee = operationFee;
        this.weight = model.emptyWeight();
        currentAirport.addAircraft();
    }

    public AircraftModel model() {
        return model;
    }

    public Airport currentAirport() {
        return currentAirport;
    }

    public double weight() {
        return weight;
    }

    public double weightRatio() {
        return weight / model.maxWeight();
    }

    public double fuel() {
        return fuel;
    }

    public List<Passenger> passengers() {
        return Collections.unmodifiableList(passengers);
    }

    public double operationFee() {
        return operationFee;
    }

    public int seats(SeatClass seat) {
        return seats[seat.ordinal()];
    }

    /** Fills the cabin with a single seat class. */
    public void setAllSeats(SeatClass seat) {
        for (SeatClass candidate : SeatClass.values()) {
            seats[candidate.ordinal()] = 0;
        }
        seats[seat.ordinal()] = (int) (model.floorArea() / seat.floorArea());
    }

    /**
     * Replaces the cabin layout.
     *
     * @return false when the layout does not fit in the floor area
     */
    public boolean setSeats(int economy, int business, int firstClass) {
        int requiredArea = economy * areaOf(SeatClass.ECONOMY)
                + business * areaOf(SeatClass.BUSINESS)
                + firstClass * areaOf(SeatClass.FIRST);
        if (requiredArea > model.floorArea()) {
            return false;
        }
        seats[SeatClass.ECONOMY.ordinal()] = economy;
        seats[SeatClass.BUSINESS.ordinal()] = business;
        seats[SeatClass.FIRST.ordinal()] = firstClass;
        return true;
    }

    /** Fills the unused floor area with the given seat class. */
    public void fillRemainingArea(SeatClass seat) {
        seats[seat.ordinal()] += (int) (remainingArea() / seat.floorArea());
    }

    private int areaOf(SeatClass seat) {
        return (int) seat.floorArea();
    }

    private double remainingArea() {
        double used = 0;
        for (SeatClass seat : SeatClass.values()) {
            used += seats[seat.ordinal()] * seat.floorArea();
        }
        return model.floorArea() - used;
    }

    public boolean isFull() {
        for (SeatClass seat : SeatClass.values()) {
            if (!isFull(seat)) {
                return false;
            }
        }
        return true;
    }

    public boolean isFull(SeatClass seat) {
        return occupiedSeats[seat.ordinal()] >= seats[seat.ordinal()];
    }

    public boolean isEmpty() {
        for (SeatClass seat : SeatClass.values()) {
            if (occupiedSeats[seat.ordinal()] > 0) {
                return false;
            }
        }
        return true;
    }

    /** Ratio of occupied seats to all seats, used by the flight cost. */
    public double fullness() {
        int totalSeats = 0;
        int occupied = 0;
        for (SeatClass seat : SeatClass.values()) {
            totalSeats += seats[seat.ordinal()];
            occupied += occupiedSeats[seat.ordinal()];
        }
        return totalSeats == 0 ? 0 : (double) occupied / totalSeats;
    }

    public double availableWeight() {
        return model.maxWeight() - weight;
    }

    /**
     * Seats the passenger in the first cabin class they accept that still has a
     * free seat.
     *
     * @return false when no cabin class has room or the passenger is too heavy
     */
    public boolean board(Passenger passenger) {
        if (weight + passenger.weight() > model.maxWeight()) {
            return false;
        }
        for (SeatClass seat : passenger.availableSeats()) {
            if (!isFull(seat)) {
                passenger.board(seat);
                passengers.add(passenger);
                occupiedSeats[seat.ordinal()]++;
                weight += passenger.weight();
                return true;
            }
        }
        return false;
    }

    /** Fee charged for seating a passenger in {@code seat}. */
    public double boardingFee(SeatClass seat) {
        return operationFee * model.aircraftTypeMultiplier() * seat.loadingCost();
    }

    /**
     * Lets the passenger leave at the current airport when it is one of their
     * destinations.
     *
     * @return the revenue earned, or 0 when the passenger stays on board
     */
    public double unload(Passenger passenger) {
        SeatClass seat = passenger.boardedSeat();
        double revenue = passenger.disembark(currentAirport, model.aircraftTypeMultiplier());
        if (revenue == 0) {
            return 0;
        }
        passengers.remove(passenger);
        occupiedSeats[seat.ordinal()]--;
        weight -= passenger.weight();
        currentAirport.addPassenger(passenger);
        return revenue * seat.unloadingCost();
    }

    /**
     * Tops the tank up and returns the amount of fuel added, or 0 when the extra
     * fuel would push the aircraft over its maximum weight.
     */
    public double fillUp() {
        double missing = model.fuelCapacity() - fuel;
        if (weight + missing * FUEL_WEIGHT > model.maxWeight()) {
            return 0;
        }
        weight += missing * FUEL_WEIGHT;
        fuel = model.fuelCapacity();
        return missing;
    }

    public boolean hasFuelFor(double distance) {
        return fuel >= fuelConsumption(distance);
    }

    /**
     * Fuel needed for a flight: a takeoff share of the weight plus a cruise share
     * shaped by the bathtub curve.
     */
    public double fuelConsumption(double distance) {
        double distanceRatio = distance / model.distanceConstant();
        double bathtubCoefficient = 25.9324 * Math.pow(distanceRatio, 4)
                - 50.5633 * Math.pow(distanceRatio, 3)
                + 35.0554 * Math.pow(distanceRatio, 2)
                - 9.90346 * distanceRatio
                + 1.97413;
        double takeoffConsumption = weight * model.takeoffRatio() / FUEL_WEIGHT;
        double cruiseConsumption = model.fuelConsumption() * bathtubCoefficient * distance;
        return takeoffConsumption + cruiseConsumption;
    }

    /**
     * Cost of flying to {@code destination}: the operation cost weighted by how
     * full the cabin is, plus the departure and landing fees.
     */
    public double flightCost(Airport destination) {
        double operationCost = fullness() * model.flightConstant() * currentAirport.distanceTo(destination);
        return operationCost + currentAirport.departAircraft(this) + destination.landAircraft(this);
    }

    /** Moves the aircraft and burns the fuel for the flight. */
    public void flyTo(Airport destination) {
        fuel -= fuelConsumption(currentAirport.distanceTo(destination));
        currentAirport.removeAircraft();
        destination.addAircraft();
        currentAirport = destination;
    }
}
