package ua.lpnu.kzp;

import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Набір чистих потокових запитів (Stream API) для предметної області
 * «Розсадник рослин» (варіант №12).
 */
public final class NurseryQueries {

    /** Граничний інтервал поливу (днів) для відбору рослин, що потребують частого поливу. */
    public static final int FREQUENT_WATERING_THRESHOLD_DAYS = 2;

    /** Базова кількість елементів для запиту top-N за умовами варіанта №12. */
    public static final int DEFAULT_TOP_LIMIT = 5;

    /** Складений компаратор: висота за спаданням, за рівності — вид/назва за зростанням. */
    public static final Comparator<Plant> BY_HEIGHT_DESC_THEN_NAME = Comparator
            .comparingDouble(Plant::getHeightCm)
            .reversed()
            .thenComparing(Plant::getName);

    private NurseryQueries() {
    }

    /**
     * Відбирає рослини з періодичністю поливу не більшою за {@link #FREQUENT_WATERING_THRESHOLD_DAYS} дні.
     *
     * @param plants вхідна колекція рослин
     * @return незмінний список відібраних рослин
     */
    public static List<Plant> frequentWateringPlants(List<Plant> plants) {
        return frequentWateringPlants(plants, FREQUENT_WATERING_THRESHOLD_DAYS);
    }

    /**
     * Відбирає рослини з періодичністю поливу не більшою за заданий поріг.
     *
     * @param plants вхідна колекція рослин
     * @param maxWateringDays максимальний інтервал поливу в днях (невід'ємне значення)
     * @return незмінний список відібраних рослин
     */
    public static List<Plant> frequentWateringPlants(List<Plant> plants, int maxWateringDays) {
        if (maxWateringDays < 0) {
            throw new IllegalArgumentException("maxWateringDays must be non-negative");
        }
        return streamOf(plants)
                .filter(plant -> plant.getWateringDays() <= maxWateringDays)
                .toList();
    }

    /**
     * Повертає унікальні відсортовані назви (види) рослин.
     *
     * @param plants вхідна колекція рослин
     * @return незмінний список унікальних назв за абеткою
     */
    public static List<String> plantNames(List<Plant> plants) {
        return streamOf(plants)
                .map(Plant::getName)
                .distinct()
                .sorted()
                .toList();
    }

    /**
     * Обчислює середню ціну рослин для кожного типу {@link PlantKind}.
     *
     * @param plants вхідна колекція рослин
     * @return карта зі стабільним порядком ключів {@link EnumMap}
     */
    public static Map<PlantKind, Double> averagePriceByKind(List<Plant> plants) {
        return streamOf(plants)
                .collect(Collectors.groupingBy(
                        Plant::getKind,
                        () -> new EnumMap<>(PlantKind.class),
                        Collectors.averagingDouble(Plant::getPrice)));
    }

    /**
     * Повертає зведену статистику висоти рослин (count, sum, min, max, average).
     *
     * @param plants вхідна колекція рослин
     * @return об'єкт {@link DoubleSummaryStatistics}
     */
    public static DoubleSummaryStatistics heightStatistics(List<Plant> plants) {
        return streamOf(plants)
                .collect(Collectors.summarizingDouble(Plant::getHeightCm));
    }

    /**
     * Форматує статистику висоти у {@link Locale#ROOT} із явною обробкою порожнього набору.
     *
     * @param stats зведена статистика висоти
     * @return текстове подання статистики
     */
    public static String formatHeightStatistics(DoubleSummaryStatistics stats) {
        Objects.requireNonNull(stats, "stats must not be null");
        if (stats.getCount() == 0) {
            return "count=0 (порожній набір даних)";
        }
        return String.format(
                Locale.ROOT,
                "count=%d, min=%.2f, max=%.2f, sum=%.2f, avg=%.2f",
                stats.getCount(),
                stats.getMin(),
                stats.getMax(),
                stats.getSum(),
                stats.getAverage());
    }

    /**
     * Повертає перші {@link #DEFAULT_TOP_LIMIT} назв рослин за висотою (спадання)
     * та назвою (зростання).
     *
     * @param plants вхідна колекція рослин
     * @return незмінний список назв
     */
    public static List<String> topNamesByHeight(List<Plant> plants) {
        return topNamesByHeight(plants, DEFAULT_TOP_LIMIT);
    }

    /**
     * Повертає перші {@code limit} назв рослин, впорядкованих за {@link #BY_HEIGHT_DESC_THEN_NAME}.
     *
     * @param plants вхідна колекція рослин
     * @param limit максимальна кількість результатів (невід'ємне число)
     * @return незмінний список назв
     */
    public static List<String> topNamesByHeight(List<Plant> plants, int limit) {
        if (limit < 0) {
            throw new IllegalArgumentException("limit must be non-negative");
        }
        return streamOf(plants)
                .sorted(BY_HEIGHT_DESC_THEN_NAME)
                .limit(limit)
                .map(Plant::getName)
                .toList();
    }

    /**
     * Шукає першу рослину за назвою (видом) у початковому порядку колекції.
     *
     * @param plants вхідна колекція рослин
     * @param name шукана назва рослини
     * @return {@link Optional} зі знайденою рослиною або {@link Optional#empty()}
     */
    public static Optional<Plant> findByName(List<Plant> plants, String name) {
        Objects.requireNonNull(name, "name must not be null");
        return streamOf(plants)
                .filter(plant -> plant.getName().equals(name))
                .findFirst();
    }

    /**
     * Дворівневе групування: кількість рослин за типом {@link PlantKind}
     * та ознакою частого поливу ({@code wateringDays <= 2}).
     *
     * @param plants вхідна колекція рослин
     * @return вкладена карта підрахунків
     */
    public static Map<PlantKind, Map<Boolean, Long>> countByKindAndFrequentWatering(List<Plant> plants) {
        return streamOf(plants)
                .collect(Collectors.groupingBy(
                        Plant::getKind,
                        () -> new EnumMap<>(PlantKind.class),
                        Collectors.groupingBy(
                                plant -> plant.getWateringDays() <= FREQUENT_WATERING_THRESHOLD_DAYS,
                                Collectors.counting())));
    }

    private static Stream<Plant> streamOf(List<Plant> plants) {
        return Objects.requireNonNull(plants, "plants must not be null").stream();
    }
}
