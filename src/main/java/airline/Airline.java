package airline;

import airline.model.Aircraft;
import airline.model.AircraftModel;
import airline.model.Airport;
import airline.model.Passenger;
import airline.model.SeatClass;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The airline: its airports, its fleet, its money and the operations it can
 * perform. Every action that changes the world is logged to the report.
 */
public final class Airline {

    private final int maxAircraftCount;
    private final double operationalCost;
    private final Map<AircraftModel, Double> operationFees = new EnumMap<>(AircraftModel.class);
    private final Map<Long, Airport> airportsById = new LinkedHashMap<>();
    private final List<Aircraft> aircraft = new ArrayList<>();
    private final Report report;

    private double expenses;
    private double revenues;

    public Airline(int maxAircraftCount, double operationalCost, Map<AircraftModel, Double> operationFees, Report report) {
        this.maxAircraftCount = maxAircraftCount;
        this.operationalCost = operationalCost;
        this.operationFees.putAll(operationFees);
        this.report = report;
    }

    public List<Airport> airports() {
        return List.copyOf(airportsById.values());
    }

    public List<Aircraft> aircraft() {
        return List.copyOf(aircraft);
    }

    public double expenses() {
        return expenses;
    }

    public double revenues() {
        return revenues;
    }

    public double profit() {
        return revenues - expenses;
    }

    public void addAirport(Airport airport) {
        airportsById.put(airport.id(), airport);
    }

    public void addPassenger(Passenger passenger) {
        passenger.currentAirport().addPassenger(passenger);
    }

    /** Writes the final balance as the last line of the report. */
    public void reportProfit() {
        report.add(" " + profit() + " ");
    }

    // -------------------------------------------------------------- aircraft

    /** Buys an aircraft, seats it all economy and returns its index. */
    public int addAircraft(AircraftModel model, Airport airport) {
        Aircraft plane = new Aircraft(model, airport, operationFees.get(model));
        plane.setAllSeats(SeatClass.ECONOMY);
        aircraft.add(plane);

        int index = aircraft.size() - 1;
        report.add("0 " + airport.id() + " 1");
        report.add("2 " + index + " " + plane.seats(SeatClass.ECONOMY) + " "
                + plane.seats(SeatClass.BUSINESS) + " " + plane.seats(SeatClass.FIRST));
        return index;
    }

    /** Buys widebody aircraft at every airport until the fleet is full. */
    public void buyDefaultFleet() {
        for (Airport airport : airportsById.values()) {
            if (aircraft.size() == maxAircraftCount) {
                break;
            }
            addAircraft(AircraftModel.WIDEBODY, airport);
        }
    }

    // --------------------------------------------------------------- flights

    /** Flies one aircraft to a destination when the flight is legal. */
    public boolean fly(int aircraftIndex, Airport destination) {
        Aircraft plane = aircraft.get(aircraftIndex);
        if (plane.currentAirport().equals(destination) || destination.isFull()) {
            return false;
        }
        if (!plane.hasFuelFor(plane.currentAirport().distanceTo(destination))) {
            return false;
        }

        double flightCost = plane.flightCost(destination);
        plane.flyTo(destination);
        expenses += flightCost + operationalCost * aircraft.size();
        report.add("1 " + destination.id() + " " + aircraftIndex);
        return true;
    }

    /** Seats every waiting passenger on the first aircraft with room. */
    public void loadPassengers() {
        for (Airport airport : airportsById.values()) {
            for (Passenger passenger : new ArrayList<>(airport.passengers())) {
                for (int index = 0; index < aircraft.size(); index++) {
                    Aircraft plane = aircraft.get(index);
                    if (!plane.currentAirport().equals(passenger.currentAirport())) {
                        continue;
                    }
                    if (plane.board(passenger)) {
                        expenses += plane.boardingFee(passenger.boardedSeat());
                        airport.removePassenger(passenger);
                        report.add("4 " + passenger.id() + " " + index + " " + airport.id());
                        break;
                    }
                }
            }
        }
    }

    /** Refuels every aircraft and flies it to its cheapest reachable airport. */
    public void flyAllAircraft() {
        for (int index = 0; index < aircraft.size(); index++) {
            Aircraft plane = aircraft.get(index);
            Airport destination = cheapestDestination(plane);

            double addedFuel = plane.fillUp();
            if (addedFuel > 0) {
                expenses += addedFuel * plane.currentAirport().fuelCost();
            }
            report.add("3 " + index + " " + plane.fuel());

            if (destination != null && fly(index, destination)) {
                unloadArrivedPassengers(index);
            }
        }
    }

    /**
     * The airport with the lowest flight cost, skipping the current airport and
     * airports that cannot take another aircraft.
     */
    private Airport cheapestDestination(Aircraft plane) {
        Airport cheapest = null;
        double cheapestCost = Double.MAX_VALUE;
        for (Airport candidate : airportsById.values()) {
            if (candidate.equals(plane.currentAirport()) || candidate.isFull()) {
                continue;
            }
            double cost = plane.flightCost(candidate);
            if (cost < cheapestCost) {
                cheapestCost = cost;
                cheapest = candidate;
            }
        }
        return cheapest;
    }

    private void unloadArrivedPassengers(int aircraftIndex) {
        Aircraft plane = aircraft.get(aircraftIndex);
        for (Passenger passenger : new ArrayList<>(plane.passengers())) {
            double revenue = plane.unload(passenger);
            if (revenue > 0) {
                revenues += revenue;
                report.add("5 " + passenger.id() + " " + aircraftIndex + " " + plane.currentAirport().id());
            }
        }
    }
}
