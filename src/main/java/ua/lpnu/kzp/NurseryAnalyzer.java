package ua.lpnu.kzp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Analyzes nursery CSV lines into {@code Plant} entities and formats summary reports.
 */
public class NurseryAnalyzer {
    private static final String HEADER = "=== Звіт: Розсадник рослин (варіант №12) ===";

    /**
     * Analyzes raw CSV lines and calculates variant 12 nursery metrics.
     *
     * @param lines input lines from the CSV file
     * @return computed {@code NurserySummary}
     */
    public NurserySummary analyze(List<String> lines) {
        Objects.requireNonNull(lines, "lines must not be null");
        List<Plant> validPlants = new ArrayList<>();
        List<HeightWatering> metrics = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String rawLine = lines.get(i);
            try {
                Plant plant = Plant.fromCsv(rawLine);
                validPlants.add(plant);
                metrics.add(plant.toHeightWatering());
            } catch (IllegalArgumentException ex) {
                String reason = ex.getMessage() != null ? ex.getMessage() : "некоректний запис";
                errors.add("Рядок " + lineNumber + ": " + reason);
            }
        }

        int validCount = validPlants.size();
        if (validCount == 0) {
            return new NurserySummary(0, 0.0, 0.0, 0, errors);
        }

        double heightSum = 0.0;
        double maxPrice = 0.0;
        int minWatering = Integer.MAX_VALUE;

        for (int i = 0; i < validPlants.size(); i++) {
            Plant plant = validPlants.get(i);
            HeightWatering hw = metrics.get(i);
            heightSum += hw.heightCm();
            if (plant.getPrice() > maxPrice) {
                maxPrice = plant.getPrice();
            }
            if (hw.wateringDays() < minWatering) {
                minWatering = hw.wateringDays();
            }
        }

        double averageHeight = heightSum / validCount;
        return new NurserySummary(validCount, averageHeight, maxPrice, minWatering, errors);
    }

    /**
     * Formats a {@code NurserySummary} into a human-readable report.
     *
     * @param summary computed summary data
     * @return formatted report text
     */
    public String formatReport(NurserySummary summary) {
        Objects.requireNonNull(summary, "summary must not be null");
        StringBuilder sb = new StringBuilder();
        sb.append(HEADER).append(System.lineSeparator());
        sb.append(String.format(Locale.ROOT, "Коректних записів: %22d%n", summary.validCount()));
        sb.append(String.format(Locale.ROOT, "Середня висота: %21.2f см%n", summary.averageHeightCm()));
        sb.append(String.format(Locale.ROOT, "Найдорожча рослина: %16.2f грн%n", summary.maxPrice()));
        sb.append(String.format(Locale.ROOT, "Найменший інтервал поливу: %10d дн.%n", summary.minWateringDays()));
        if (summary.validCount() == 0) {
            sb.append("Попередження: коректних записів не знайдено.").append(System.lineSeparator());
        }
        sb.append(System.lineSeparator());
        sb.append("Помилок обробки: ").append(summary.errors().size()).append(System.lineSeparator());
        for (String error : summary.errors()) {
            sb.append(" - ").append(error).append(System.lineSeparator());
        }
        return sb.toString();
    }
}
