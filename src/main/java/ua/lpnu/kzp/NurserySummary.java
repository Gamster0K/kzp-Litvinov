package ua.lpnu.kzp;

import java.util.List;

/**
 * Summary record holding aggregated nursery statistics and line-level validation errors.
 *
 * @param validCount number of valid plant records
 * @param averageHeightCm average plant height in centimeters
 * @param maxPrice highest plant price in UAH
 * @param minWateringDays shortest watering interval in days
 * @param errors list of formatted error messages per invalid line
 */
public record NurserySummary(
        int validCount,
        double averageHeightCm,
        double maxPrice,
        int minWateringDays,
        List<String> errors) {

    /**
     * Creates an unmodifiable copy of the error list.
     */
    public NurserySummary {
        errors = errors == null ? List.of() : List.copyOf(errors);
    }
}
