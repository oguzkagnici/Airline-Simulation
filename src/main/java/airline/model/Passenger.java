package airline.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A traveller with a fixed itinerary.
 *
 * <p>The itinerary is the list of airports the passenger still wants to reach.
 * Disembarking at one of them removes it, and the passenger can only leave at an
 * airport that comes later in the list than the one they are currently at.
 */
public final class Passenger {

    private final long id;
    private final double weight;
    private final int baggageCount;
    private final PassengerType type;
    private final List<Airport> destinations;
    private Airport currentAirport;
    private SeatClass boardedSeat;

    public Passenger(long id, PassengerType type, double weight, int baggageCount, List<Airport> destinations) {
        if (destinations.isEmpty()) {
            throw new IllegalArgumentException("a passenger needs at least one destination");
        }
        this.id = id;
        this.type = type;
        this.weight = weight;
        this.baggageCount = baggageCount;
        this.destinations = new ArrayList<>(destinations);
        this.currentAirport = this.destinations.get(0);
    }

    public long id() {
        return id;
    }

    public double weight() {
        return weight;
    }

    public int baggageCount() {
        return baggageCount;
    }

    public Airport currentAirport() {
        return currentAirport;
    }

    public List<SeatClass> availableSeats() {
        return type.availableSeats();
    }

    public SeatClass boardedSeat() {
        return boardedSeat;
    }

    public void board(SeatClass seat) {
        this.boardedSeat = seat;
    }

    /**
     * Leaves the aircraft at {@code airport} when it is a future destination and
     * returns the ticket price, or 0 when the passenger stays on board.
     */
    public double disembark(Airport airport, double aircraftTypeMultiplier) {
        int index = destinations.indexOf(airport);
        if (index < 0 || destinations.indexOf(currentAirport) >= index) {
            return 0;
        }
        double ticketPrice = ticketPrice(airport, aircraftTypeMultiplier) * boardedSeat.ticketMultiplier();
        currentAirport = airport;
        destinations.remove(index);
        return ticketPrice;
    }

    private double ticketPrice(Airport destination, double aircraftTypeMultiplier) {
        double airportMultiplier = destination.type().priceMultiplierFrom(currentAirport.type());
        double totalPrice = currentAirport.distanceTo(destination)
                * aircraftTypeMultiplier
                * airportMultiplier
                * type.ticketMultiplier();
        return totalPrice + totalPrice * baggageCount / 20;
    }
}
