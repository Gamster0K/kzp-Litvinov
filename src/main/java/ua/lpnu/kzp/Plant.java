package ua.lpnu.kzp;

import java.util.Objects;

public abstract class Plant {
    private final String species;
    private final String name;
    private final double heightCm;
    private final double price;
    private final int wateringDays;
    private final PlantKind kind;

    protected Plant(
            String species,
            String name,
            double heightCm,
            double price,
            int wateringDays,
            PlantKind kind) {
        this(validateRequired(species, name, heightCm, price, wateringDays, kind), true);
    }

    private Plant(ValidatedData data, boolean validated) {
        this.species = data.species;
        this.name = data.name;
        this.heightCm = data.heightCm;
        this.price = data.price;
        this.wateringDays = data.wateringDays;
        this.kind = data.kind;
    }

    private static ValidatedData validateRequired(
            String species,
            String name,
            double heightCm,
            double price,
            int wateringDays,
            PlantKind kind) {
        String normSpecies = requireNonBlank(species, "species");
        String normName = requireNonBlank(name, "name");
        validateNonNegativeFinite(heightCm, "heightCm");
        validateNonNegativeFinite(price, "price");
        if (wateringDays < 0) {
            throw new IllegalArgumentException("wateringDays must be non-negative");
        }
        PlantKind resolvedKind = Objects.requireNonNull(kind, "kind must not be null");
        return new ValidatedData(normSpecies, normName, heightCm, price, wateringDays, resolvedKind);
    }

    private record ValidatedData(
            String species,
            String name,
            double heightCm,
            double price,
            int wateringDays,
            PlantKind kind) {
    }

    public static Plant fromCsv(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("\u043f\u043e\u0440\u043e\u0436\u043d\u0456\u0439 \u0440\u044f\u0434\u043e\u043a");
        }
        String[] parts = line.split(";", -1);
        if (parts.length != 5 && parts.length != 6) {
            throw new IllegalArgumentException(
                    "\u043e\u0447\u0456\u043a\u0443\u0454\u0442\u044c\u0441\u044f 5 \u0430\u0431\u043e 6 \u043f\u043e\u043b\u0456\u0432, \u043e\u0442\u0440\u0438\u043c\u0430\u043d\u043e " + parts.length);
        }
        String parsedSpecies = parts[0].trim();
        String parsedName = parts[1].trim();
        if (parsedSpecies.isEmpty() || parsedName.isEmpty()) {
            throw new IllegalArgumentException("\u043f\u043e\u0440\u043e\u0436\u043d\u0454 \u0442\u0435\u043a\u0441\u0442\u043e\u0432\u0435 \u043f\u043e\u043b\u0435");
        }
        final double parsedHeight;
        final double parsedPrice;
        final int parsedWateringDays;
        try {
            parsedHeight = Double.parseDouble(parts[2].trim());
            parsedPrice = Double.parseDouble(parts[3].trim());
            parsedWateringDays = Integer.parseInt(parts[4].trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("\u0447\u0438\u0441\u043b\u043e\u0432\u0435 \u043f\u043e\u043b\u0435 \u043c\u0430\u0454 \u043f\u043e\u043c\u0438\u043b\u043a\u043e\u0432\u0438\u0439 \u0444\u043e\u0440\u043c\u0430\u0442", ex);
        }
        if (Double.isNaN(parsedHeight) || Double.isInfinite(parsedHeight)
                || Double.isNaN(parsedPrice) || Double.isInfinite(parsedPrice)) {
            throw new IllegalArgumentException("\u043d\u0435\u043a\u043e\u0440\u0435\u043a\u0442\u043d\u0435 \u0447\u0438\u0441\u043b\u043e\u0432\u0435 \u0437\u043d\u0430\u0447\u0435\u043d\u043d\u044f");
        }
        if (parsedHeight < 0.0 || parsedPrice < 0.0 || parsedWateringDays < 0) {
            throw new IllegalArgumentException("\u0432\u0456\u0434\u044a\u0454\u043c\u043d\u0435 \u0447\u0438\u0441\u043b\u043e\u0432\u0435 \u0437\u043d\u0430\u0447\u0435\u043d\u043d\u044f");
        }
        PlantKind resolvedKind = PlantKind.fromLabel(parsedSpecies);
        if (resolvedKind == PlantKind.FLOWERING) {
            int bloomWeeks = 6;
            if (parts.length == 6) {
                try {
                    bloomWeeks = Integer.parseInt(parts[5].trim());
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("\u0447\u0438\u0441\u043b\u043e\u0432\u0435 \u043f\u043e\u043b\u0435 \u043c\u0430\u0454 \u043f\u043e\u043c\u0438\u043b\u043a\u043e\u0432\u0438\u0439 \u0444\u043e\u0440\u043c\u0430\u0442", ex);
                }
            }
            return new Flower(parsedSpecies, parsedName, parsedHeight, parsedPrice, parsedWateringDays, bloomWeeks);
        }
        double crownSpreadCm = Math.max(20.0, parsedHeight * 0.5);
        if (parts.length == 6) {
            try {
                crownSpreadCm = Double.parseDouble(parts[5].trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("\u0447\u0438\u0441\u043b\u043e\u0432\u0435 \u043f\u043e\u043b\u0435 \u043c\u0430\u0454 \u043f\u043e\u043c\u0438\u043b\u043a\u043e\u0432\u0438\u0439 \u0444\u043e\u0440\u043c\u0430\u0442", ex);
            }
        }
        return new Tree(parsedSpecies, parsedName, parsedHeight, parsedPrice, parsedWateringDays, resolvedKind, crownSpreadCm);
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

    public abstract double careNeed();

    public final String getSpecies() {
        return species;
    }

    public final String getName() {
        return name;
    }

    public final double getHeightCm() {
        return heightCm;
    }

    public final double getPrice() {
        return price;
    }

    public final int getWateringDays() {
        return wateringDays;
    }

    public final PlantKind getKind() {
        return kind;
    }

    public final HeightWatering toHeightWatering() {
        return new HeightWatering(heightCm, wateringDays);
    }

    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Plant plant = (Plant) other;
        return Double.compare(plant.heightCm, heightCm) == 0
                && wateringDays == plant.wateringDays
                && kind == plant.kind
                && species.equals(plant.species)
                && name.equals(plant.name);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(getClass(), species, name, heightCm, wateringDays, kind);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{species='" + species + "', name='" + name + "', kind=" + kind + ", heightCm=" + heightCm + ", price=" + price + ", wateringDays=" + wateringDays + "}";
    }
}
