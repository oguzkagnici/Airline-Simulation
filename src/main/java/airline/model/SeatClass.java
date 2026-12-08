package airline.model;

/**
 * The three cabin classes. The constants are the ones the assignment uses for
 * floor area, boarding and disembarking fees, and the ticket multiplier.
 */
public enum SeatClass {

    ECONOMY(1.0, 1.2, 1.0, 0.6),
    BUSINESS(3.0, 1.5, 2.8, 1.2),
    FIRST(8.0, 2.5, 7.5, 3.2);

    private final double floorArea;
    private final double loadingCost;
    private final double unloadingCost;
    private final double ticketMultiplier;

    SeatClass(double floorArea, double loadingCost, double unloadingCost, double ticketMultiplier) {
        this.floorArea = floorArea;
        this.loadingCost = loadingCost;
        this.unloadingCost = unloadingCost;
        this.ticketMultiplier = ticketMultiplier;
    }

    public double floorArea() {
        return floorArea;
    }

    public double loadingCost() {
        return loadingCost;
    }

    public double unloadingCost() {
        return unloadingCost;
    }

    public double ticketMultiplier() {
        return ticketMultiplier;
    }

    public static int count() {
        return values().length;
    }
}
