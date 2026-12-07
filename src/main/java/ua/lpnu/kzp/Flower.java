package ua.lpnu.kzp;

/**
 * Flowering nursery plant subtype with blooming duration and care need calculation.
 */
public final class Flower extends Plant {
    private final int bloomWeeks;

    /**
     * Creates a {@code Flower} instance.
     *
     * @param species plant species
     * @param name plant name
     * @param heightCm height in centimeters
     * @param price price in UAH
     * @param wateringDays watering interval in days
     * @param bloomWeeks blooming duration in weeks (must be positive)
     */
    public Flower(
            String species,
            String name,
            double heightCm,
            double price,
            int wateringDays,
            int bloomWeeks) {
        super(species, name, heightCm, price, wateringDays, PlantKind.FLOWERING);
        if (bloomWeeks <= 0) {
            throw new IllegalArgumentException("bloomWeeks must be positive");
        }
        this.bloomWeeks = bloomWeeks;
    }

    public int getBloomWeeks() {
        return bloomWeeks;
    }

    @Override
    public double careNeed() {
        double wateringFrequency = 10.0 / Math.max(1, getWateringDays());
        return (wateringFrequency * 8.0) + (bloomWeeks * 3.5) + (getHeightCm() * 0.05);
    }
}
