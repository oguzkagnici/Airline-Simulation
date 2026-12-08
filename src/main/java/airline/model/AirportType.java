package airline.model;

/** The three airport types and the constants that depend on them. */
public enum AirportType {

    HUB(1, 0.7, 0.8),
    MAJOR(2, 0.9, 1.0),
    REGIONAL(3, 1.2, 1.3);

    /** Ticket price factor indexed by origin type (row) and destination type (column). */
    private static final double[][] PRICE_MULTIPLIERS = {
            {0.5, 0.7, 1.0},
            {0.6, 0.8, 1.8},
            {0.9, 1.6, 3.0},
    };

    private final int code;
    private final double departureConstant;
    private final double landingConstant;

    AirportType(int code, double departureConstant, double landingConstant) {
        this.code = code;
        this.departureConstant = departureConstant;
        this.landingConstant = landingConstant;
    }

    public int code() {
        return code;
    }

    public double departureConstant() {
        return departureConstant;
    }

    public double landingConstant() {
        return landingConstant;
    }

    /** Price factor for a flight from an airport of type {@code origin} to this type. */
    public double priceMultiplierFrom(AirportType origin) {
        return PRICE_MULTIPLIERS[origin.ordinal()][ordinal()];
    }

    public static AirportType fromCode(int code) {
        for (AirportType type : values()) {
            if (type.code == code) {
                return type;
            }
        }
        throw new IllegalArgumentException("unknown airport type code: " + code);
    }
}
