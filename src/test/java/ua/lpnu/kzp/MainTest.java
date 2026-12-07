package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MainTest {

    @Test
    void shouldParseValidPlantsAndCalculateMetrics() {
        List<String> lines = List.of(
                "\u0425\u0432\u043e\u0439\u043d\u0456;\u042f\u043b\u0438\u043d\u0430 \u0431\u043b\u0430\u043a\u0438\u0442\u043d\u0430;145.5;850.00;7",
                "\u041a\u0432\u0456\u0442\u0443\u0447\u0456;\u0422\u0440\u043e\u044f\u043d\u0434\u0430 \u0447\u0430\u0439\u043d\u0430;65.0;240.50;3",
                "\u041b\u0438\u0441\u0442\u044f\u043d\u0456;\u041a\u043b\u0435\u043d \u0433\u043e\u0441\u0442\u0440\u043e\u043b\u0438\u0441\u0442\u0438\u0439;210.0;1200.00;10",
                "\u041f\u043b\u043e\u0434\u043e\u0432\u0456;\u042f\u0431\u043b\u0443\u043d\u044f \u0421\u0438\u043c\u0438\u0440\u0435\u043d\u043a\u0430;180.5;450.00;5",
                "\u041a\u0432\u0456\u0442\u0443\u0447\u0456;\u041b\u0430\u0432\u0430\u043d\u0434\u0430 \u0432\u0443\u0437\u044c\u043a\u043e\u043b\u0438\u0441\u0442\u0430;40.0;160.00;2"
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
                "\u0425\u0432\u043e\u0439\u043d\u0456;\u042f\u043b\u0438\u043d\u0430;100.0;500.0;4",
                "   ",
                "\u0425\u0432\u043e\u0439\u043d\u0456;\u0422\u0443\u044f;abc;320.0;5",
                "\u041a\u0432\u0456\u0442\u0443\u0447\u0456;\u0413\u043e\u0440\u0442\u0435\u043d\u0437\u0456\u044f;-15.0;390.0;2",
                "\u041b\u0438\u0441\u0442\u044f\u043d\u0456;\u0411\u0435\u0440\u0435\u0437\u0430;190.0;510.0"
        );
        NurseryAnalyzer analyzer = new NurseryAnalyzer();
        NurserySummary summary = analyzer.analyze(lines);

        assertEquals(1, summary.validCount());
        assertEquals(4, summary.errors().size());
        assertTrue(summary.errors().get(0).startsWith("\u0420\u044f\u0434\u043e\u043a 2:"));
        assertTrue(summary.errors().get(1).startsWith("\u0420\u044f\u0434\u043e\u043a 3:"));
        assertTrue(summary.errors().get(2).startsWith("\u0420\u044f\u0434\u043e\u043a 4:"));
        assertTrue(summary.errors().get(3).startsWith("\u0420\u044f\u0434\u043e\u043a 5:"));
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
                2, 125.5, 950.0, 3, List.of("\u0420\u044f\u0434\u043e\u043a 3: \u043f\u043e\u0440\u043e\u0436\u043d\u0456\u0439 \u0440\u044f\u0434\u043e\u043a"));
        NurseryAnalyzer analyzer = new NurseryAnalyzer();
        String report = analyzer.formatReport(summary);

        assertTrue(report.contains("\u041a\u043e\u0440\u0435\u043a\u0442\u043d\u0438\u0445 \u0437\u0430\u043f\u0438\u0441\u0456\u0432:"));
        assertTrue(report.contains("125.50 \u0441\u043c"));
        assertTrue(report.contains("950.00 \u0433\u0440\u043d"));
        assertTrue(report.contains("3 \u0434\u043d."));
        assertTrue(report.contains("\u041f\u043e\u043c\u0438\u043b\u043e\u043a \u043e\u0431\u0440\u043e\u0431\u043a\u0438: 1"));
    }

    @Test
    void shouldWriteAndReadUtf8Report(@TempDir Path tempDir) throws Exception {
        Path outFile = tempDir.resolve("nested/report.txt");
        String expected = "\u0422\u0435\u0441\u0442\u043e\u0432\u0438\u0439 \u0437\u0432\u0456\u0442 \u0440\u043e\u0437\u0441\u0430\u0434\u043d\u0438\u043a\u0430";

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
    void shouldConstructSubtypesAndHeightWateringRecord() {
        Plant flower = new Flower("\u041a\u0432\u0456\u0442\u0443\u0447\u0456", "\u041f\u0456\u0432\u043e\u043d\u0456\u044f", 85.0, 310.0, 4, 5);
        HeightWatering hw = flower.toHeightWatering();

        assertEquals(PlantKind.FLOWERING, flower.getKind());
        assertEquals("\u041f\u0456\u0432\u043e\u043d\u0456\u044f", flower.getName());
        assertEquals(85.0, flower.getHeightCm(), 0.001);
        assertEquals(310.0, flower.getPrice(), 0.001);
        assertEquals(4, flower.getWateringDays());
        assertEquals(85.0, hw.heightCm(), 0.001);
        assertEquals(4, hw.wateringDays());
    }

    @Test
    void shouldParsePlantFromCsvAndRejectInvalidInputs() {
        Plant parsed = Plant.fromCsv("\u041f\u043b\u043e\u0434\u043e\u0432\u0456;\u0413\u0440\u0443\u0448\u0430;160.0;540.0;6");
        assertTrue(parsed instanceof Tree);
        assertEquals("\u0413\u0440\u0443\u0448\u0430", parsed.getName());
        assertEquals(6, parsed.getWateringDays());

        assertThrows(IllegalArgumentException.class, () -> Plant.fromCsv(""));
        assertThrows(IllegalArgumentException.class, () -> Plant.fromCsv("\u0410;\u0411;10.0;20.0"));
        assertThrows(IllegalArgumentException.class, () -> Plant.fromCsv("\u041a\u0432\u0456\u0442\u0443\u0447\u0456;\u0422\u0440\u043e\u044f\u043d\u0434\u0430;-1.0;20.0;3"));
        assertThrows(IllegalArgumentException.class, () -> Plant.fromCsv("\u041a\u0432\u0456\u0442\u0443\u0447\u0456;\u0422\u0440\u043e\u044f\u043d\u0434\u0430;10.0;20.0;-2"));
        assertThrows(IllegalArgumentException.class, () -> new Flower(" ", "\u041d\u0430\u0437\u0432\u0430", 10.0, 20.0, 3, 2));
        assertThrows(IllegalArgumentException.class, () -> new Tree("\u0425\u0432\u043e\u0439\u043d\u0456", "\u0421\u043e\u0441\u043d\u0430", 120.0, 400.0, 5, PlantKind.CONIFER, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Flower("\u041a\u0432\u0456\u0442\u0443\u0447\u0456", "\u041b\u0456\u043b\u0456\u044f", 50.0, 150.0, 3, 0));
    }

    @Test
    void shouldComputePolymorphicCareNeedAndCheckEqualityInSet() {
        List<Plant> plants = List.of(
                new Tree("\u0425\u0432\u043e\u0439\u043d\u0456", "\u042f\u043b\u0438\u043d\u0430", 150.0, 800.0, 7, PlantKind.CONIFER, 90.0),
                new Flower("\u041a\u0432\u0456\u0442\u0443\u0447\u0456", "\u0422\u0440\u043e\u044f\u043d\u0434\u0430", 70.0, 250.0, 3, 6)
        );
        assertNotEquals(plants.get(0).careNeed(), plants.get(1).careNeed());
        assertEquals("\u0445\u0432\u043e\u0439\u043d\u0456", PlantKind.CONIFER.label());

        Set<Plant> uniquePlants = new HashSet<>();
        uniquePlants.add(new Tree("\u0425\u0432\u043e\u0439\u043d\u0456", "\u042f\u043b\u0438\u043d\u0430", 150.0, 800.0, 7, PlantKind.CONIFER, 90.0));
        uniquePlants.add(new Tree("\u0425\u0432\u043e\u0439\u043d\u0456", "\u042f\u043b\u0438\u043d\u0430", 150.0, 1200.0, 7, PlantKind.CONIFER, 120.0));
        uniquePlants.add(new Flower("\u041a\u0432\u0456\u0442\u0443\u0447\u0456", "\u042f\u043b\u0438\u043d\u0430", 150.0, 800.0, 7, 4));

        assertEquals(2, uniquePlants.size());
    }
}
