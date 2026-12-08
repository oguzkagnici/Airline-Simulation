package airline.model;

import java.util.List;

/** The four passenger classes: how much they pay and where they can sit. */
public enum PassengerType {

    ECONOMY(0.6, List.of(SeatClass.ECONOMY)),
    BUSINESS(1.2, List.of(SeatClass.ECONOMY, SeatClass.BUSINESS)),
    FIRST(3.2, List.of(SeatClass.ECONOMY, SeatClass.BUSINESS, SeatClass.FIRST)),
    LUXURY(15.0, List.of(SeatClass.ECONOMY, SeatClass.BUSINESS, SeatClass.FIRST));

    private final double ticketMultiplier;
    private final List<SeatClass> availableSeats;

    PassengerType(double ticketMultiplier, List<SeatClass> availableSeats) {
        this.ticketMultiplier = ticketMultiplier;
        this.availableSeats = availableSeats;
    }

    public double ticketMultiplier() {
        return ticketMultiplier;
    }

    /** Seat classes this passenger accepts, cheapest first. */
    public List<SeatClass> availableSeats() {
        return availableSeats;
    }
}
