package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class NurseryQueriesTest {

    private final List<Plant> samplePlants = List.of(
            new Tree("Хвойні", "Ялина блакитна", 150.0, 850.0, 7, PlantKind.CONIFER, 95.0),
            new Flower("Квітучі", "Троянда чайна", 65.0, 240.0, 2, 8),
            new Tree("Листяні", "Клен гостролистий", 210.0, 1200.0, 10, PlantKind.DECIDUOUS, 140.0),
            new Tree("Плодові", "Яблуня Симиренка", 180.0, 450.0, 5, PlantKind.FRUIT, 110.0),
            new Tree("Листяні", "Береза повисла", 180.0, 600.0, 4, PlantKind.DECIDUOUS, 100.0),
            new Flower("Квітучі", "Лаванда вузьколиста", 40.0, 160.0, 1, 5),
            new Flower("Квітучі", "Троянда чайна", 65.0, 320.0, 3, 10)
    );

    @Test
    void filtersFrequentWateringIncludingBoundaryTwoDays() {
        List<Plant> filtered = NurseryQueries.frequentWateringPlants(samplePlants);
        assertEquals(2, filtered.size());
        assertEquals(
                List.of("Троянда чайна", "Лаванда вузьколиста"),
                filtered.stream().map(Plant::getName).toList());
        assertThrows(
                IllegalArgumentException.class,
                () -> NurseryQueries.frequentWateringPlants(samplePlants, -1));
    }

    @Test
    void mapsDistinctSortedPlantNames() {
        assertEquals(
                List.of(
                        "Береза повисла",
                        "Клен гостролистий",
                        "Лаванда вузьколиста",
                        "Троянда чайна",
                        "Яблуня Симиренка",
                        "Ялина блакитна"),
                NurseryQueries.plantNames(samplePlants));
    }

    @Test
    void groupsAveragePriceByKindInEnumOrder() {
        Map<PlantKind, Double> avgByKind = NurseryQueries.averagePriceByKind(samplePlants);
        assertEquals(
                List.of(PlantKind.values()),
                List.copyOf(avgByKind.keySet()));
        assertEquals(850.0, avgByKind.get(PlantKind.CONIFER), 1e-6);
        assertEquals(900.0, avgByKind.get(PlantKind.DECIDUOUS), 1e-6);
        assertEquals(450.0, avgByKind.get(PlantKind.FRUIT), 1e-6);
        assertEquals(240.0, avgByKind.get(PlantKind.FLOWERING), 1e-6);
    }

    @Test
    void computesHeightStatisticsAndMatchesLegacyLoop() {
        double loopSum = 0.0;
        double loopMin = Double.POSITIVE_INFINITY;
        double loopMax = Double.NEGATIVE_INFINITY;
        int loopFrequent = 0;

        for (Plant plant : samplePlants) {
            double h = plant.getHeightCm();
            loopSum += h;
            if (h < loopMin) {
                loopMin = h;
            }
            if (h > loopMax) {
                loopMax = h;
            }
            if (plant.getWateringDays() <= NurseryQueries.FREQUENT_WATERING_THRESHOLD_DAYS) {
                loopFrequent++;
            }
        }

        DoubleSummaryStatistics stats = NurseryQueries.heightStatistics(samplePlants);
        assertEquals(samplePlants.size(), stats.getCount());
        assertEquals(loopSum, stats.getSum(), 1e-6);
        assertEquals(loopMin, stats.getMin(), 1e-6);
        assertEquals(loopMax, stats.getMax(), 1e-6);
        assertEquals(loopSum / samplePlants.size(), stats.getAverage(), 1e-6);
        assertEquals(loopFrequent, NurseryQueries.frequentWateringPlants(samplePlants).size());
        assertEquals(
                "count=7, min=40.00, max=210.00, sum=890.00, avg=127.14",
                NurseryQueries.formatHeightStatistics(stats));
    }

    @Test
    void ordersTopFiveByHeightDescThenNameAscAndHandlesLimits() {
        assertEquals(
                List.of(
                        "Клен гостролистий",
                        "Береза повисла",
                        "Яблуня Симиренка",
                        "Ялина блакитна",
                        "Троянда чайна"),
                NurseryQueries.topNamesByHeight(samplePlants));
        assertEquals(List.of(), NurseryQueries.topNamesByHeight(samplePlants, 0));
        assertEquals(samplePlants.size(), NurseryQueries.topNamesByHeight(samplePlants, 20).size());
        assertThrows(
                IllegalArgumentException.class,
                () -> NurseryQueries.topNamesByHeight(samplePlants, -1));
    }

    @Test
    void findsFirstMatchingPlantOrReturnsEmptyOptional() {
        Optional<Plant> found = NurseryQueries.findByName(samplePlants, "Троянда чайна");
        assertTrue(found.isPresent());
        assertEquals(240.0, found.get().getPrice(), 1e-6);

        Optional<Plant> missing = NurseryQueries.findByName(samplePlants, "Невідома рослина");
        assertTrue(missing.isEmpty());
    }

    @Test
    void handlesEmptyCollectionExplicitly() {
        List<Plant> empty = List.of();
        assertTrue(NurseryQueries.frequentWateringPlants(empty).isEmpty());
        assertTrue(NurseryQueries.plantNames(empty).isEmpty());
        assertTrue(NurseryQueries.averagePriceByKind(empty).isEmpty());
        assertTrue(NurseryQueries.topNamesByHeight(empty).isEmpty());
        assertTrue(NurseryQueries.findByName(empty, "Ялина блакитна").isEmpty());

        DoubleSummaryStatistics emptyStats = NurseryQueries.heightStatistics(empty);
        assertEquals(0, emptyStats.getCount());
        assertEquals(0.0, emptyStats.getSum(), 1e-6);
        String formatted = NurseryQueries.formatHeightStatistics(emptyStats);
        assertTrue(formatted.contains("count=0"));
        assertFalse(formatted.contains("Infinity"));
    }

    @Test
    void queriesDoNotMutateInputList() {
        List<Plant> mutable = new ArrayList<>(samplePlants);
        List<Plant> snapshot = List.copyOf(mutable);

        NurseryQueries.frequentWateringPlants(mutable);
        NurseryQueries.plantNames(mutable);
        NurseryQueries.averagePriceByKind(mutable);
        NurseryQueries.heightStatistics(mutable);
        NurseryQueries.topNamesByHeight(mutable, 5);
        NurseryQueries.findByName(mutable, "Троянда чайна");
        NurseryQueries.countByKindAndFrequentWatering(mutable);

        assertEquals(snapshot, mutable);
    }

    @Test
    void computesTwoLevelGroupingByKindAndFrequentWatering() {
        Map<PlantKind, Map<Boolean, Long>> nested =
                NurseryQueries.countByKindAndFrequentWatering(samplePlants);
        assertEquals(2L, nested.get(PlantKind.FLOWERING).get(true));
        assertEquals(1L, nested.get(PlantKind.FLOWERING).get(false));
        assertEquals(2L, nested.get(PlantKind.DECIDUOUS).get(false));
    }
}
