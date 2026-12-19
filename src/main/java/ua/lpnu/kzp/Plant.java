package ua.lpnu.kzp;

import java.util.Locale;
import java.util.Objects;

/**
 * Encapsulated domain entity representing a nursery plant for variant 12.
 */
public final class Plant {
    private final String species;
    private final String name;
    private final double heightCm;
    private final double price;
    private final int wateringDays;

    private Plant(String species, String name, double heightCm, double price, int wateringDays) {
        this.species = species;
        this.name = name;
        this.heightCm = heightCm;
        this.price = price;
        this.wateringDays = wateringDays;
    }

    /**
     * Creates a validated {@code Plant} instance.
     *
     * @param species plant species
     * @param name plant name
     * @param heightCm plant height in centimeters (must be non-negative and finite)
     * @param price plant price in UAH (must be non-negative and finite)
     * @param wateringDays watering interval in days (must be non-negative)
     * @return validated {@code Plant} instance
     */
    public static Plant of(
            String species, String name, double heightCm, double price, int wateringDays) {
        String normalizedSpecies = requireNonBlank(species, "species");
        String normalizedName = requireNonBlank(name, "name");
        validateNonNegativeFinite(heightCm, "heightCm");
        validateNonNegativeFinite(price, "price");
        if (wateringDays < 0) {
            throw new IllegalArgumentException("wateringDays must be non-negative");
        }
        return new Plant(normalizedSpecies, normalizedName, heightCm, price, wateringDays);
    }

    /**
     * Parses a semicolon-delimited CSV line into a {@code Plant} instance.
     *
     * @param line raw CSV line
     * @return parsed {@code Plant}
     * @throws IllegalArgumentException when the line format or field values are invalid
     */
    public static Plant fromCsv(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("порожній рядок");
        }
        String[] parts = line.split(";", -1);
        if (parts.length != 5) {
            throw new IllegalArgumentException(
                    "очікується 5 полів, отримано " + parts.length);
        }
        String parsedSpecies = parts[0].trim();
        String parsedName = parts[1].trim();
        if (parsedSpecies.isEmpty() || parsedName.isEmpty()) {
            throw new IllegalArgumentException("порожнє текстове поле");
        }
        final double parsedHeight;
        final double parsedPrice;
        final int parsedWateringDays;
        try {
            parsedHeight = Double.parseDouble(parts[2].trim());
            parsedPrice = Double.parseDouble(parts[3].trim());
            parsedWateringDays = Integer.parseInt(parts[4].trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("числове поле має помилковий формат", ex);
        }
        if (Double.isNaN(parsedHeight) || Double.isInfinite(parsedHeight)
                || Double.isNaN(parsedPrice) || Double.isInfinite(parsedPrice)) {
            throw new IllegalArgumentException("некоректне числове значення");
        }
        if (parsedHeight < 0.0 || parsedPrice < 0.0 || parsedWateringDays < 0) {
            throw new IllegalArgumentException("від'ємне числове значення");
        }
        return of(parsedSpecies, parsedName, parsedHeight, parsedPrice, parsedWateringDays);
    }

    private static String requireNonBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return trimmed;
    }

    private static void validateNonNegativeFinite(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value < 0.0) {
            throw new IllegalArgumentException(
                    fieldName + " must be a non-negative finite number");
        }
    }

    /**
     * Returns plant species.
     *
     * @return plant species
     */
    public String getSpecies() {
        return species;
    }

    /**
     * Returns plant name.
     *
     * @return plant name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns plant height in centimeters.
     *
     * @return height in centimeters
     */
    public double getHeightCm() {
        return heightCm;
    }

    /**
     * Returns plant price in UAH.
     *
     * @return price in UAH
     */
    public double getPrice() {
        return price;
    }

    /**
     * Returns watering interval in days.
     *
     * @return watering interval in days
     */
    public int getWateringDays() {
        return wateringDays;
    }

    /**
     * Returns grouped height and watering interval metrics for this plant.
     *
     * @return {@code HeightWatering} record
     */
    public HeightWatering toHeightWatering() {
        return new HeightWatering(heightCm, wateringDays);
    }

    @Override
    public String toString() {
        return String.format(
                Locale.ROOT,
                "Plant{species='%s', name='%s', heightCm=%.2f, price=%.2f, wateringDays=%d}",
                species, name, heightCm, price, wateringDays);
    }
}