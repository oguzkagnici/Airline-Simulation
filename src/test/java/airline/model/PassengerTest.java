package airline.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PassengerTest {

    private Airport hub;
    private Airport major;
    private Airport regional;

    @BeforeEach
    void setUp() {
        hub = new Airport(1, AirportType.HUB, 0, 0, 50, 1000, 4);
        major = new Airport(2, AirportType.MAJOR, 0, 100, 50, 1000, 4);
        regional = new Airport(3, AirportType.REGIONAL, 100, 0, 50, 1000, 4);
    }

    @Test
    void startsAtTheFirstDestination() {
        Passenger passenger = new Passenger(7, PassengerType.ECONOMY, 80, 2, List.of(hub, major));
        assertEquals(7, passenger.id());
        assertEquals(80, passenger.weight(), 1e-9);
        assertSame(hub, passenger.currentAirport());
    }

    @Test
    void economyPassengersOnlyAcceptEconomySeats() {
        Passenger passenger = new Passenger(7, PassengerType.ECONOMY, 80, 2, List.of(hub, major));
        assertEquals(List.of(SeatClass.ECONOMY), passenger.availableSeats());
    }

    @Test
    void luxuryPassengersAcceptEveryCabin() {
        Passenger passenger = new Passenger(7, PassengerType.LUXURY, 80, 2, List.of(hub, major));
        assertEquals(List.of(SeatClass.ECONOMY, SeatClass.BUSINESS, SeatClass.FIRST), passenger.availableSeats());
    }

    @Test
    void disembarkingPaysOnlyAtALaterDestination() {
        Passenger passenger = new Passenger(7, PassengerType.BUSINESS, 80, 2, List.of(hub, major, regional));
        passenger.board(SeatClass.BUSINESS);

        assertEquals(0, passenger.disembark(hub, 1.9));
        assertTrue(passenger.disembark(major, 1.9) > 0);
        assertSame(major, passenger.currentAirport());
    }

    @Test
    void ticketPriceCombinesDistanceAndMultipliers() {
        Passenger passenger = new Passenger(7, PassengerType.BUSINESS, 80, 0, List.of(hub, major));
        passenger.board(SeatClass.BUSINESS);

        // distance 100 * aircraft 1 * hub->major 0.7 * business 1.2 * business seat 1.2
        assertEquals(100 * 1 * 0.7 * 1.2 * 1.2, passenger.disembark(major, 1), 1e-9);
    }

    @Test
    void baggageIncreasesTheTicketPrice() {
        Passenger withoutBaggage = new Passenger(1, PassengerType.FIRST, 80, 0, List.of(hub, major));
        Passenger withBaggage = new Passenger(2, PassengerType.FIRST, 80, 20, List.of(hub, major));
        withoutBaggage.board(SeatClass.FIRST);
        withBaggage.board(SeatClass.FIRST);

        double cheap = withoutBaggage.disembark(major, 1);
        double expensive = withBaggage.disembark(major, 1);
        assertEquals(cheap * 2, expensive, 1e-9);
    }
}
