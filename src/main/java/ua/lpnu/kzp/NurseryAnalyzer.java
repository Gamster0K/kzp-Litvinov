package ua.lpnu.kzp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Розбирає записи розсадника рослин (варіант №12), перевіряє їх,
 * обчислює показники та формує текстовий звіт.
 */
public final class NurseryAnalyzer {

    private static final int EXPECTED_FIELDS = 5;

    private NurseryAnalyzer() {
    }

    /**
     * Зберігає підсумкові показники аналізу та список повідомлень про помилки.
     *
     * @param validCount кількість коректних записів
     * @param averageHeightCm середня висота рослин у сантиметрах
     * @param maxPrice ціна найдорожчої рослини
     * @param minWateringDays найменший інтервал поливу у днях
     * @param errors список повідомлень про пропущені рядки
     */
    public record AnalysisResult(
            int validCount,
            double averageHeightCm,
            double maxPrice,
            int minWateringDays,
            List<String> errors) {

        /** Створює результат із захисною незмінною копією списку помилок. */
        public AnalysisResult {
            errors = List.copyOf(Objects.requireNonNull(errors, "Список помилок не може бути null"));
        }
    }

    /**
     * Обробляє рядки формату {@code species;name;heightCm;price;wateringDays} та обчислює показники.
     *
     * @param lines список рядків вхідного файла
     * @return результат обчислень і перелік помилок із номерами рядків
     */
    public static AnalysisResult analyze(List<String> lines) {
        Objects.requireNonNull(lines, "Список рядків не може бути null");

        List<String> errors = new ArrayList<>();
        int validCount = 0;
        double totalHeightCm = 0.0;
        double maxPrice = 0.0;
        int minWateringDays = Integer.MAX_VALUE;

        for (int index = 0; index < lines.size(); index++) {
            int lineNumber = index + 1;
            String rawLine = lines.get(index);

            if (rawLine == null || rawLine.isBlank()) {
                errors.add("Рядок %d: порожній рядок".formatted(lineNumber));
                continue;
            }

            String[] fields = rawLine.split(";", -1);
            if (fields.length != EXPECTED_FIELDS) {
                errors.add("Рядок %d: очікується %d полів, отримано %d".formatted(
                        lineNumber, EXPECTED_FIELDS, fields.length));
                continue;
            }

            String species = fields[0].trim();
            String name = fields[1].trim();
            if (species.isEmpty() || name.isEmpty()) {
                errors.add("Рядок %d: порожній вид або назва рослини".formatted(lineNumber));
                continue;
            }

            try {
                double heightCm = Double.parseDouble(fields[2].trim());
                double price = Double.parseDouble(fields[3].trim());
                int wateringDays = Integer.parseInt(fields[4].trim());

                if (!Double.isFinite(heightCm) || !Double.isFinite(price)) {
                    errors.add("Рядок %d: некоректне дробове значення".formatted(lineNumber));
                    continue;
                }
                if (heightCm < 0.0 || price < 0.0 || wateringDays < 0) {
                    errors.add("Рядок %d: від'ємне числове значення".formatted(lineNumber));
                    continue;
                }

                validCount++;
                totalHeightCm += heightCm;
                maxPrice = Math.max(maxPrice, price);
                minWateringDays = Math.min(minWateringDays, wateringDays);
            } catch (NumberFormatException exception) {
                errors.add("Рядок %d: числове поле має помилковий формат".formatted(lineNumber));
            }
        }

        double averageHeightCm = validCount == 0 ? 0.0 : totalHeightCm / validCount;
        double resolvedMaxPrice = validCount == 0 ? 0.0 : maxPrice;
        int resolvedMinWatering = validCount == 0 ? 0 : minWateringDays;

        return new AnalysisResult(
                validCount,
                averageHeightCm,
                resolvedMaxPrice,
                resolvedMinWatering,
                errors);
    }

    /**
     * Форматує підсумковий звіт незалежно від локалі ОС (через {@link Locale#ROOT}).
     *
     * @param result результат обчислень
     * @return готовий текстовий звіт
     */
    public static String formatReport(AnalysisResult result) {
        Objects.requireNonNull(result, "Результат не може бути null");

        StringBuilder builder = new StringBuilder();
        builder.append(String.format(Locale.ROOT, "=== Звіт: Розсадник рослин (варіант №12) ===%n"));
        builder.append(String.format(Locale.ROOT, "%-30s %10d%n", "Коректних записів:", result.validCount()));
        builder.append(String.format(Locale.ROOT, "%-30s %10.2f см%n", "Середня висота:", result.averageHeightCm()));
        builder.append(String.format(Locale.ROOT, "%-30s %10.2f грн%n", "Найдорожча рослина:", result.maxPrice()));
        builder.append(String.format(Locale.ROOT, "%-30s %10d дн.%n", "Найменший інтервал поливу:", result.minWateringDays()));

        if (result.validCount() == 0) {
            builder.append(String.format(Locale.ROOT, "Попередження: коректних записів не знайдено.%n"));
        }

        builder.append(String.format(Locale.ROOT, "%nПомилок обробки: %d%n", result.errors().size()));
        for (String error : result.errors()) {
            builder.append(String.format(Locale.ROOT, " - %s%n", error));
        }
        return builder.toString();
    }
}