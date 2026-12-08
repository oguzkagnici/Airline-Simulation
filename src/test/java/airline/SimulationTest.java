package airline;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import airline.model.Aircraft;
import airline.model.AircraftModel;
import airline.model.Airport;
import airline.model.AirportType;
import airline.model.Passenger;
import airline.model.PassengerType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SimulationTest {

    @TempDir
    Path directory;

    private Path scenario(String content) throws IOException {
        Path path = directory.resolve("scenario.txt");
        Files.writeString(path, content);
        return path;
    }

    @Test
    void parsesTheSampleScenario() throws IOException {
        Report report = new Report();
        Airline airline = InputParser.parse(Path.of("input.txt"), report);

        assertEquals(5, airline.airports().size());
        assertEquals("481012", String.valueOf(airline.airports().get(0).id()));
        assertEquals(AirportType.HUB, airline.airports().get(0).type());
        assertTrue(report.lines().isEmpty());
    }

    @Test
    void simulationReportsOneLinePerEvent() throws IOException {
        Report report = new Report();
        Airline airline = InputParser.parse(Path.of("input.txt"), report);
        new Simulation(airline).run();

        List<String> lines = report.lines();
        assertEquals("0 481012 1", lines.get(0));
        assertEquals("2 0 450 0 0", lines.get(1));
        assertTrue(lines.get(lines.size() - 1).startsWith(" "));
        assertTrue(lines.get(lines.size() - 1).endsWith(" "));
        assertTrue(lines.stream().anyMatch(line -> line.startsWith("3 ")));
        assertTrue(lines.stream().anyMatch(line -> line.startsWith("4 ")));
    }

    @Test
    void passengersStayOnBoardWhenThereIsNowhereToFly() {
        Report report = new Report();
        Airline airline = new Airline(1, 0, Map.of(AircraftModel.WIDEBODY, 0.0), report);
        Airport hub = new Airport(1, AirportType.HUB, 0, 0, 50, 1000, 4);
        airline.addAirport(hub);
        airline.addPassenger(new Passenger(9, PassengerType.ECONOMY, 80, 0, List.of(hub)));

        int index = airline.addAircraft(AircraftModel.WIDEBODY, hub);
        airline.loadPassengers();
        assertEquals(1, airline.aircraft().get(index).passengers().size());

        airline.flyAllAircraft();

        Aircraft plane = airline.aircraft().get(index);
        assertEquals(hub, plane.currentAirport());
        assertEquals(1, plane.passengers().size(), "the passenger should still be on board");
        assertEquals(0, airline.revenues(), 1e-9);
    }

    @Test
    void rejectedInputIsReported() throws IOException {
        Path path = scenario("2 1 0\n1 2 3 4 5\nplane : 1, 0, 0, 10, 10, 2\n");
        assertThrows(IllegalArgumentException.class, () -> InputParser.parse(path, new Report()));
    }
}
