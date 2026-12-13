package ua.lpnu.kzp;

import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Аналізатор CSV-рядків розсадника рослин (варіант №12),
 * який виконує агрегацію показників через Stream API.
 */
public final class NurseryAnalyzer {

    /** Створює екземпляр аналізатора розсадника. */
    public NurseryAnalyzer() {
    }

    /**
     * Розбирає рядки CSV та обчислює зведені показники через Stream API.
     *
     * @param lines список рядків вхідного файлу
     * @return об'єкт {@link NurserySummary} із показниками та списком помилок
     */
    public NurserySummary analyze(List<String> lines) {
        Objects.requireNonNull(lines, "lines must not be null");
        List<Plant> plants = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        for (int i = 0; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String line = lines.get(i);
            try {
                plants.add(Plant.fromCsv(line));
            } catch (IllegalArgumentException ex) {
                errors.add("\u0420\u044f\u0434\u043e\u043a " + lineNumber + ": " + ex.getMessage());
            }
        }

        if (plants.isEmpty()) {
            return new NurserySummary(0, 0.0, 0.0, 0, errors);
        }

        DoubleSummaryStatistics heightStats = NurseryQueries.heightStatistics(plants);
        double averageHeight = heightStats.getAverage();
        double maxPrice = plants.stream()
                .mapToDouble(Plant::getPrice)
                .max()
                .orElse(0.0);
        int resolvedMinWatering = plants.stream()
                .mapToInt(Plant::getWateringDays)
                .min()
                .orElse(0);
        double totalCareNeed = plants.stream()
                .mapToDouble(Plant::careNeed)
                .sum();

        if (totalCareNeed < 0.0) {
            throw new IllegalStateException("totalCareNeed must be non-negative");
        }
        return new NurserySummary(plants.size(), averageHeight, maxPrice, resolvedMinWatering, errors);
    }

    /**
     * Форматує підсумковий текстовий звіт у {@link Locale#ROOT}.
     *
     * @param summary зведені показники розсадника
     * @return відформатований текст звіту
     */
    public String formatReport(NurserySummary summary) {
        Objects.requireNonNull(summary, "summary must not be null");
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT, "=== \u0417\u0432\u0456\u0442: \u0420\u043e\u0437\u0441\u0430\u0434\u043d\u0438\u043a \u0440\u043e\u0441\u043b\u0438\u043d (\u0432\u0430\u0440\u0456\u0430\u043d\u0442 \u211612) ===%n"));
        sb.append(String.format(Locale.ROOT, "\u041a\u043e\u0440\u0435\u043a\u0442\u043d\u0438\u0445 \u0437\u0430\u043f\u0438\u0441\u0456\u0432:                      %d%n", summary.validCount()));
        sb.append(String.format(Locale.ROOT, "\u0421\u0435\u0440\u0435\u0434\u043d\u044f \u0432\u0438\u0441\u043e\u0442\u0430:                %.2f \u0441\u043c%n", summary.averageHeightCm()));
        sb.append(String.format(Locale.ROOT, "\u041d\u0430\u0439\u0434\u043e\u0440\u043e\u0436\u0447\u0430 \u0440\u043e\u0441\u043b\u0438\u043d\u0430:          %.2f \u0433\u0440\u043d%n", summary.maxPrice()));
        sb.append(String.format(Locale.ROOT, "\u041d\u0430\u0439\u043c\u0435\u043d\u0448\u0438\u0439 \u0456\u043d\u0442\u0435\u0440\u0432\u0430\u043b \u043f\u043e\u043b\u0438\u0432\u0443:          %d \u0434\u043d.%n%n", summary.minWateringDays()));
        sb.append(String.format(Locale.ROOT, "\u041f\u043e\u043c\u0438\u043b\u043e\u043a \u043e\u0431\u0440\u043e\u0431\u043a\u0438: %d%n", summary.errors().size()));
        for (String error : summary.errors()) {
            sb.append(String.format(Locale.ROOT, "- %s%n", error));
        }
        return sb.toString();
    }
}
