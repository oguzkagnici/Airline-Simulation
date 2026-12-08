package airline.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AirportTest {

    private static Airport airport(long id, AirportType type, int capacity) {
        return new Airport(id, type, 0, 0, 50, 1000, capacity);
    }

    @Test
    void distanceUsesTheCoordinates() {
        Airport origin = new Airport(1, AirportType.HUB, 0, 0, 50, 1000, 2);
        Airport target = new Airport(2, AirportType.HUB, 3, 4, 50, 1000, 2);
        assertEquals(5.0, origin.distanceTo(target), 1e-9);
    }

    @Test
    void aircraftCountTracksCapacity() {
        Airport airport = airport(1, AirportType.HUB, 2);
        assertFalse(airport.isFull());
        airport.addAircraft();
        assertFalse(airport.isFull());
        airport.addAircraft();
        assertTrue(airport.isFull());
        airport.removeAircraft();
        assertFalse(airport.isFull());
    }

    @Test
    void equalityIsBasedOnTheIdentifier() {
        assertEquals(airport(1, AirportType.HUB, 2), airport(1, AirportType.REGIONAL, 9));
        assertEquals(airport(1, AirportType.HUB, 2).hashCode(), airport(1, AirportType.REGIONAL, 9).hashCode());
    }

    @Test
    void priceMultipliersFollowTheAssignmentTable() {
        assertEquals(0.5, AirportType.HUB.priceMultiplierFrom(AirportType.HUB), 1e-9);
        assertEquals(1.8, AirportType.REGIONAL.priceMultiplierFrom(AirportType.MAJOR), 1e-9);
        assertEquals(0.9, AirportType.HUB.priceMultiplierFrom(AirportType.REGIONAL), 1e-9);
    }

    @Test
    void busyAirportsChargeMore() {
        Aircraft plane = new Aircraft(AircraftModel.WIDEBODY, airport(1, AirportType.HUB, 2), 1000);
        Airport quiet = airport(2, AirportType.MAJOR, 4);
        Airport busy = airport(3, AirportType.MAJOR, 4);
        busy.addAircraft();
        busy.addAircraft();

        assertTrue(busy.landAircraft(plane) > quiet.landAircraft(plane));
    }
}
