package airline;

import airline.model.AircraftModel;
import airline.model.Airport;
import airline.model.AirportType;
import airline.model.Passenger;
import airline.model.PassengerType;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Reads a scenario file and builds the matching {@link Airline}.
 *
 * <pre>
 * &lt;maxAircraft&gt; &lt;airportCount&gt; &lt;passengerCount&gt;
 * &lt;propFee&gt; &lt;widebodyFee&gt; &lt;rapidFee&gt; &lt;jetFee&gt; &lt;operationalCost&gt;
 * hub : id, x, y, fuelCost, operationFee, capacity
 * economy : id, weight, baggage, [destinationId, ...]
 * </pre>
 */
public final class InputParser {

    private InputParser() {
    }

    public static Airline parse(Path path, Report report) throws IOException {
        List<String> lines = new ArrayList<>();
        for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            if (!line.isBlank()) {
                lines.add(line);
            }
        }
        if (lines.size() < 2) {
            throw new IOException("the scenario needs a header and a fee line");
        }

        String[] header = lines.get(0).trim().split("\\s+");
        int maxAircraft = Integer.parseInt(header[0]);
        int airportCount = Integer.parseInt(header[1]);
        int passengerCount = Integer.parseInt(header[2]);

        String[] fees = lines.get(1).trim().split("\\s+");
        Map<AircraftModel, Double> operationFees = new EnumMap<>(AircraftModel.class);
        operationFees.put(AircraftModel.PROP, Double.parseDouble(fees[0]));
        operationFees.put(AircraftModel.WIDEBODY, Double.parseDouble(fees[1]));
        operationFees.put(AircraftModel.RAPID, Double.parseDouble(fees[2]));
        operationFees.put(AircraftModel.JET, Double.parseDouble(fees[3]));
        double operationalCost = Double.parseDouble(fees[4]);

        Airline airline = new Airline(maxAircraft, operationalCost, operationFees, report);

        int index = 2;
        for (int i = 0; i < airportCount; i++, index++) {
            airline.addAirport(parseAirport(lines.get(index)));
        }
        for (int i = 0; i < passengerCount; i++, index++) {
            airline.addPassenger(parsePassenger(lines.get(index), airline));
        }
        return airline;
    }

    private static Airport parseAirport(String line) {
        String[] parts = split(line);
        String[] numbers = parts[1].split(",");
        return new Airport(
                Long.parseLong(numbers[0].trim()),
                airportType(parts[0]),
                Double.parseDouble(numbers[1].trim()),
                Double.parseDouble(numbers[2].trim()),
                Double.parseDouble(numbers[3].trim()),
                Double.parseDouble(numbers[4].trim()),
                Integer.parseInt(numbers[5].trim()));
    }

    private static Passenger parsePassenger(String line, Airline airline) {
        String[] parts = split(line);
        String rest = parts[1];
        int open = rest.indexOf('[');
        int close = rest.indexOf(']');
        if (open < 0 || close < open) {
            throw new IllegalArgumentException("missing destination list: " + line);
        }

        String[] numbers = rest.substring(0, open).split(",");
        List<Airport> destinations = new ArrayList<>();
        for (String destination : rest.substring(open + 1, close).split(",")) {
            destinations.add(findAirport(airline, Long.parseLong(destination.trim())));
        }

        return new Passenger(
                Long.parseLong(numbers[0].trim()),
                passengerType(parts[0]),
                Double.parseDouble(numbers[1].trim()),
                Integer.parseInt(numbers[2].trim()),
                destinations);
    }

    private static Airport findAirport(Airline airline, long id) {
        for (Airport airport : airline.airports()) {
            if (airport.id() == id) {
                return airport;
            }
        }
        throw new IllegalArgumentException("unknown airport id: " + id);
    }

    private static String[] split(String line) {
        String[] parts = line.split(":", 2);
        if (parts.length != 2) {
            throw new IllegalArgumentException("expected 'type : values' but found: " + line);
        }
        return new String[] {parts[0].trim(), parts[1].trim()};
    }

    private static AirportType airportType(String name) {
        return switch (name.toLowerCase()) {
            case "hub" -> AirportType.HUB;
            case "major" -> AirportType.MAJOR;
            case "regional" -> AirportType.REGIONAL;
            default -> throw new IllegalArgumentException("unknown airport type: " + name);
        };
    }

    private static PassengerType passengerType(String name) {
        return switch (name.toLowerCase()) {
            case "economy" -> PassengerType.ECONOMY;
            case "business" -> PassengerType.BUSINESS;
            case "first" -> PassengerType.FIRST;
            case "luxury" -> PassengerType.LUXURY;
            default -> throw new IllegalArgumentException("unknown passenger type: " + name);
        };
    }
}
