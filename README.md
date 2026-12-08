# Airline Simulation

A small simulation of an airline that buys aircraft, fills them with passengers
and flies them between airports, reporting every action and the final profit.

A scenario file describes the fleet limit, the per-aircraft operation fees, the
airports and the passengers with their itineraries. The simulation then

1. buys a widebody aircraft at every airport until the fleet limit is reached,
2. seats every waiting passenger on the first aircraft with room,
3. refuels each aircraft, flies it to the cheapest reachable airport and lets
   the passengers whose destination it is disembark.

The project started as a university assignment. The classes were split by
container package, the four aircraft classes and the four passenger classes each
repeated the same formulas, and the airport type was an `int` that had to be
compared against magic numbers. The refactor keeps the same domain but replaces
the repetition with enums and removes the duplicated code.

## Requirements

- JDK 17 or newer
- Maven 3.6 or newer

## Build and run

```sh
mvn package
java -jar target/airline-simulation-1.0.0.jar input.txt output.txt
```

Without arguments the program reads the input and output paths from standard
input, one per line, which is the interface the assignment used.

## Scenario format

```
<maxAircraft> <airportCount> <passengerCount>
<propFee> <widebodyFee> <rapidFee> <jetFee> <operationalCost>
hub : <id>, <x>, <y>, <fuelCost>, <operationFee>, <capacity>
economy : <id>, <weight>, <baggage>, [<destinationId>, ...]
```

`input.txt` in this repository is the sample scenario.

## Report format

Every line starts with an event code:

| Code | Meaning | Fields |
|------|---------|--------|
| 0 | aircraft bought | airport id, aircraft type |
| 1 | aircraft flew | destination id, aircraft index |
| 2 | cabin layout | aircraft index, economy, business, first class |
| 3 | aircraft refuelled | aircraft index, fuel after refuelling |
| 4 | passenger boarded | passenger id, aircraft index, airport id |
| 5 | passenger disembarked | passenger id, aircraft index, airport id |

The last line holds the profit, surrounded by spaces.

## Project layout

```
.
├── input.txt
├── output.txt
├── pom.xml
└── src
    ├── main/java/airline
    │   ├── Airline.java      # fleet, airports, money and the operations
    │   ├── InputParser.java  # scenario file reader
    │   ├── Main.java         # command line entry point
    │   ├── Report.java       # collects and writes the log
    │   ├── Simulation.java   # the three phases
    │   └── model
    │       ├── Aircraft.java      # weight, fuel, cabin, passengers
    │       ├── AircraftModel.java # the four aircraft types and their constants
    │       ├── Airport.java       # location, fees, capacity
    │       ├── AirportType.java   # hub/major/regional constants and price table
    │       ├── Passenger.java     # itinerary and ticket price
    │       ├── PassengerType.java # the four passenger classes
    │       └── SeatClass.java     # economy/business/first constants
    └── test/java/airline
        ├── SimulationTest.java
        └── model
            ├── AircraftTest.java
            ├── AirportTest.java
            └── PassengerTest.java
```

## How it works

`AircraftModel`, `AirportType`, `PassengerType` and `SeatClass` hold the constant
tables. That removes the four subclasses of `Aircraft` that only set fields, the
four subclasses of `Passenger` that only set a multiplier and a seat list, the
three subclasses of `Airport` that only set two constants, and the nine-branch
`if` that every passenger class repeated to pick a price multiplier.

`Airline` owns the world and performs the operations: buying aircraft, boarding
passengers, flying and unloading. Each operation appends a line to the `Report`,
which is written once at the end instead of reopening the output file for every
line.

`Aircraft.flightCost` is the operation cost weighted by the cabin load plus the
departure and landing fees; `Aircraft.fuelConsumption` combines a takeoff share
of the weight with a cruise share shaped by the bathtub curve.

## Differences from the original implementation

The report format is unchanged, but the numbers differ in three places, all of
them consequences of fixing bugs:

- **Destination choice.** The original computed the cost of every candidate with
  `getFlightCost(currentAirport)`, so every candidate compared equal and the
  aircraft flew to whichever airport happened to come first in the `HashMap`.
  Aircraft now fly to the genuinely cheapest reachable airport.
- **Passengers who could not disembark were lost.** The original removed every
  passenger from the aircraft after landing and charged a negative fare for those
  whose destination it was not. They now stay on board.
- **Airports are visited in the order they appear in the scenario** instead of
  `HashMap` order, so aircraft numbering is deterministic.

Smaller fixes: `setSeats` multiplied instead of adding the business area, the
remaining floor area was computed once at construction time, `fillUp` checked the
current fuel instead of the fuel it was about to add, and boarding a full
aircraft threw an `IndexOutOfBoundsException` instead of returning false.

## Tests

```sh
mvn test
```

24 tests cover the distance and capacity rules, the price multiplier table, seat
layout validation, boarding and disembarking, ticket prices, fuel, the scenario
parser and the shape of the report.
