package airline.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AircraftTest {

    private Airport home;
    private Airport away;
    private Aircraft plane;

    @BeforeEach
    void setUp() {
        home = new Airport(1, AirportType.HUB, 0, 0, 50, 1000, 10);
        away = new Airport(2, AirportType.MAJOR, 100, 0, 50, 1000, 10);
        plane = new Aircraft(AircraftModel.WIDEBODY, home, 100);
    }

    private Passenger passenger(PassengerType type) {
        return new Passenger(1, type, 50, 1, List.of(home, away));
    }

    @Test
    void allEconomySeatsFillTheFloorArea() {
        plane.setAllSeats(SeatClass.ECONOMY);
        assertEquals(450, plane.seats(SeatClass.ECONOMY));
        assertEquals(0, plane.seats(SeatClass.BUSINESS));
    }

    @Test
    void seatLayoutMustFitTheFloorArea() {
        assertTrue(plane.setSeats(100, 20, 5));
        assertFalse(plane.setSeats(400, 100, 10));
    }

    @Test
    void passengersGetTheCheapestSeatTheyAccept() {
        plane.setAllSeats(SeatClass.ECONOMY);
        Passenger economy = passenger(PassengerType.ECONOMY);

        assertTrue(plane.board(economy));
        assertEquals(SeatClass.ECONOMY, economy.boardedSeat());
        assertEquals(1, plane.passengers().size());
    }

    @Test
    void boardingFailsWhenTheCabinIsFull() {
        plane.setSeats(1, 0, 0);
        assertTrue(plane.board(passenger(PassengerType.ECONOMY)));
        assertFalse(plane.board(passenger(PassengerType.ECONOMY)));
    }

    @Test
    void firstClassPassengersUseTheBetterCabinsFirst() {
        plane.setAllSeats(SeatClass.FIRST);
        Passenger firstClass = passenger(PassengerType.FIRST);

        assertTrue(plane.board(firstClass));
        assertEquals(SeatClass.FIRST, firstClass.boardedSeat());
    }

    @Test
    void unloadReturnsZeroForAPassengerWhoStaysOnBoard() {
        plane.setAllSeats(SeatClass.ECONOMY);
        Passenger traveller = passenger(PassengerType.ECONOMY);
        plane.board(traveller);

        assertEquals(0, plane.unload(traveller));
        assertEquals(1, plane.passengers().size());
        assertSame(home, traveller.currentAirport());
    }

    @Test
    void unloadPaysForAPassengerWhoArrives() {
        plane.setAllSeats(SeatClass.ECONOMY);
        Passenger traveller = passenger(PassengerType.ECONOMY);
        plane.board(traveller);
        plane.flyTo(away);

        assertTrue(plane.unload(traveller) > 0);
        assertTrue(plane.passengers().isEmpty());
        assertSame(away, traveller.currentAirport());
        assertTrue(away.passengers().contains(traveller));
    }

    @Test
    void fillUpStopsAtTheMaximumWeight() {
        assertEquals(140_000, plane.fillUp(), 1e-9);
        assertEquals(140_000, plane.fuel(), 1e-9);
        assertEquals(0, plane.fillUp(), 1e-9);
    }

    @Test
    void fuelConsumptionGrowsWithDistance() {
        assertTrue(plane.fuelConsumption(1_000) < plane.fuelConsumption(2_000));
    }
}
