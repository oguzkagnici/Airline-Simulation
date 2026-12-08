package airline;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * Command line entry point.
 *
 * <p>Usage: {@code java -jar airline-simulation.jar <input> <output>}. Without
 * arguments the two paths are read from standard input, one per line, which is
 * the interface the original assignment used.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        try {
            Path[] paths = resolvePaths(args);
            Report report = new Report();
            Airline airline = InputParser.parse(paths[0], report);

            new Simulation(airline).run();
            report.writeTo(paths[1]);
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Simulation failed: " + e.getMessage());
            System.exit(1);
        }
    }

    private static Path[] resolvePaths(String[] args) {
        if (args.length >= 2) {
            return new Path[] {Path.of(args[0]), Path.of(args[1])};
        }
        try (Scanner scanner = new Scanner(System.in)) {
            String input = scanner.nextLine();
            String output = scanner.nextLine();
            return new Path[] {Path.of(input), Path.of(output)};
        }
    }
}
