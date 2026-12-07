package ua.lpnu.kzp;

/**
 * Woody/tree nursery plant subtype with crown spread metric and care need calculation.
 */
public final class Tree extends Plant {
    private final double crownSpreadCm;

    /**
     * Creates a {@code Tree} instance.
     *
     * @param species plant species
     * @param name plant name
     * @param heightCm height in centimeters
     * @param price price in UAH
     * @param wateringDays watering interval in days
     * @param kind tree category ({@code CONIFER}, {@code DECIDUOUS}, or {@code FRUIT})
     * @param crownSpreadCm crown spread in centimeters (must be positive and finite)
     */
    public Tree(
            String species,
            String name,
            double heightCm,
            double price,
            int wateringDays,
            PlantKind kind,
            double crownSpreadCm) {
        super(species, name, heightCm, price, wateringDays, kind);
        if (Double.isNaN(crownSpreadCm) || Double.isInfinite(crownSpreadCm) || crownSpreadCm <= 0.0) {
            throw new IllegalArgumentException("crownSpreadCm must be a positive finite number");
        }
        this.crownSpreadCm = crownSpreadCm;
    }

    public double getCrownSpreadCm() {
        return crownSpreadCm;
    }

    @Override
    public double careNeed() {
        double intervalFactor = Math.max(1.0, 14.0 - getWateringDays());
        return (getHeightCm() * 0.15) + (crownSpreadCm * 0.20) + (intervalFactor * 2.5);
    }
}
