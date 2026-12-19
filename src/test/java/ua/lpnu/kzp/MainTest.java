package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Unit tests for Lab 1 and Lab 2 nursery components.
 */
class MainTest {

    @Test
    void shouldParseValidPlantsAndCalculateMetrics() {
        List<String> lines = List.of(
                "Хвойні;Ялина блакитна;145.5;850.00;7",
                "Квітучі;Троянда чайна;65.0;240.50;3",
                "Листяні;Клен гостролистий;210.0;1200.00;10",
                "Плодові;Яблуня Симиренка;180.5;450.00;5",
                "Квітучі;Лаванда вузьколиста;40.0;160.00;2"
        );
        NurseryAnalyzer analyzer = new NurseryAnalyzer();
        NurserySummary summary = analyzer.analyze(lines);

        assertEquals(5, summary.validCount());
        assertEquals(128.20, summary.averageHeightCm(), 0.001);
        assertEquals(1200.00, summary.maxPrice(), 0.001);
        assertEquals(2, summary.minWateringDays());
        assertTrue(summary.errors().isEmpty());
    }

    @Test
    void shouldReportInvalidLinesWithLineNumbersAndReasons() {
        List<String> lines = List.of(
                "Хвойні;Ялина;100.0;500.0;4",
                "   ",
                "Хвойні;Туя;abc;320.0;5",
                "Квітучі;Гортензія;-15.0;390.0;2",
                "Листяні;Береза;190.0;510.0"
        );
        NurseryAnalyzer analyzer = new NurseryAnalyzer();
        NurserySummary summary = analyzer.analyze(lines);

        assertEquals(1, summary.validCount());
        assertEquals(4, summary.errors().size());
        assertTrue(summary.errors().get(0).startsWith("Рядок 2:"));
        assertTrue(summary.errors().get(1).startsWith("Рядок 3:"));
        assertTrue(summary.errors().get(2).startsWith("Рядок 4:"));
        assertTrue(summary.errors().get(3).startsWith("Рядок 5:"));
    }

    @Test
    void shouldHandleEmptyInputWithoutDivisionByZero() {
        NurseryAnalyzer analyzer = new NurseryAnalyzer();
        NurserySummary summary = analyzer.analyze(List.of());

        assertEquals(0, summary.validCount());
        assertEquals(0.0, summary.averageHeightCm(), 0.001);
        assertEquals(0.0, summary.maxPrice(), 0.001);
        assertEquals(0, summary.minWateringDays());
        assertTrue(summary.errors().isEmpty());
    }

    @Test
    void shouldFormatReportWithRootLocale() {
        NurserySummary summary = new NurserySummary(
                2, 125.5, 950.0, 3, List.of("Рядок 3: порожній рядок"));
        NurseryAnalyzer analyzer = new NurseryAnalyzer();
        String report = analyzer.formatReport(summary);

        assertTrue(report.contains("Коректних записів:"));
        assertTrue(report.contains("125.50 см"));
        assertTrue(report.contains("950.00 грн"));
        assertTrue(report.contains("3 дн."));
        assertTrue(report.contains("Помилок обробки: 1"));
    }

    @Test
    void shouldWriteAndReadUtf8Report(@TempDir Path tempDir) throws Exception {
        Path outFile = tempDir.resolve("nested/report.txt");
        String expected = "Тестовий звіт розсадника";

        FileReport.writeReport(outFile, expected);
        List<String> lines = FileReport.readLines(outFile);

        assertTrue(Files.exists(outFile));
        assertEquals(List.of(expected), lines);
    }

    @Test
    void shouldExposeBuildVersionInfo() {
        assertFalse(BuildInfo.version().isBlank());
    }

    @Test
    void shouldConstructPlantAndHeightWateringRecord() {
        Plant plant = Plant.of("Квітучі", "Півонія", 85.0, 310.0, 4);
        HeightWatering hw = plant.toHeightWatering();

        assertEquals("Квітучі", plant.getSpecies());
        assertEquals("Півонія", plant.getName());
        assertEquals(85.0, plant.getHeightCm(), 0.001);
        assertEquals(310.0, plant.getPrice(), 0.001);
        assertEquals(4, plant.getWateringDays());
        assertEquals(85.0, hw.heightCm(), 0.001);
        assertEquals(4, hw.wateringDays());
    }

    @Test
    void shouldParsePlantFromCsvAndRejectInvalidInputs() {
        Plant parsed = Plant.fromCsv("Плодові;Груша;160.0;540.0;6");
        assertEquals("Груша", parsed.getName());
        assertEquals(6, parsed.getWateringDays());

        assertThrows(IllegalArgumentException.class, () -> Plant.fromCsv(""));
        assertThrows(IllegalArgumentException.class, () -> Plant.fromCsv("А;Б;10.0;20.0"));
        assertThrows(IllegalArgumentException.class, () -> Plant.fromCsv("А;Б;-1.0;20.0;3"));
        assertThrows(IllegalArgumentException.class, () -> Plant.fromCsv("А;Б;10.0;20.0;-2"));
        assertThrows(IllegalArgumentException.class, () -> Plant.of(" ", "Назва", 10.0, 20.0, 3));
    }

    @Test
    void skipsEmptyLinesAndBlankFields() {
        NurseryAnalyzer analyzer = new NurseryAnalyzer();
        NurserySummary summary = analyzer.analyze(List.of("", "   ", " ;Туя;100;200;2", "Хвойні; ;100;200;2"));
        assertEquals(0, summary.validCount());
        assertEquals(4, summary.errors().size());
    }

    @Test
    void rejectsWrongFieldCount() {
        NurseryAnalyzer analyzer = new NurseryAnalyzer();
        NurserySummary summary = analyzer.analyze(List.of("Хвойні;Туя;120.5;450.0"));
        assertEquals(0, summary.validCount());
        assertEquals(1, summary.errors().size());
        assertTrue(summary.errors().get(0).contains("очікується 5 полів"));
    }

    @Test
    void rejectsInvalidNumericFields() {
        NurseryAnalyzer analyzer = new NurseryAnalyzer();
        NurserySummary summary = analyzer.analyze(List.of("Хвойні;Туя;abc;450.0;2"));
        assertEquals(0, summary.validCount());
        assertEquals(1, summary.errors().size());
        assertTrue(summary.errors().get(0).contains("числове поле має помилковий формат"));
    }

    @Test
    void rejectsNegativeNumbers() {
        NurseryAnalyzer analyzer = new NurseryAnalyzer();
        NurserySummary summary = analyzer.analyze(List.of("Хвойні;Туя;-10.0;450.0;2"));
        assertEquals(0, summary.validCount());
        assertEquals(1, summary.errors().size());
        assertTrue(summary.errors().get(0).contains("від'ємне числове значення"));
    }

    @Test
    void formatReportIncludesWarningWhenNoValidRecords() {
        NurseryAnalyzer analyzer = new NurseryAnalyzer();
        NurserySummary summary = analyzer.analyze(List.of(""));
        String report = analyzer.formatReport(summary);
        assertTrue(report.contains("Попередження: коректних записів не знайдено."));
    }

    @Test
    void plantToStringFormatsNumbersWithRootLocale() {
        Plant plant = Plant.of("Хвойні", "Туя", 125.5, 450.25, 3);
        String text = plant.toString();
        assertTrue(text.contains("heightCm=125.50"));
        assertTrue(text.contains("price=450.25"));
    }
}