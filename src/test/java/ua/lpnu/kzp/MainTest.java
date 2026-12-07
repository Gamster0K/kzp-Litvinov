package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Модульні тести для перевірки аналізатора розсадника рослин та CLI. */
class MainTest {

    @TempDir
    Path tempDir;

    @Test
    void analyzesValidLinesAndComputesFourMetrics() {
        List<String> lines = List.of(
                "Хвойні;Ялина блакитна;140.0;850.00;7",
                "Квітучі;Троянда чайна;60.0;250.50;2",
                "Листяні;Клен гостролистий;200.0;1200.00;10");

        NurseryAnalyzer.AnalysisResult result = NurseryAnalyzer.analyze(lines);

        assertEquals(3, result.validCount());
        assertEquals(133.3333, result.averageHeightCm(), 0.001);
        assertEquals(1200.00, result.maxPrice(), 0.0001);
        assertEquals(2, result.minWateringDays());
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void skipsEmptyLinesAndBlankFields() {
        List<String> lines = List.of(
                "",
                "   ",
                ";Троянда;50.0;100.0;3",
                "Квітучі; ;50.0;100.0;3",
                "Плодові;Яблуня;150.0;400.0;5");

        NurseryAnalyzer.AnalysisResult result = NurseryAnalyzer.analyze(lines);

        assertEquals(1, result.validCount());
        assertEquals(4, result.errors().size());
        assertTrue(result.errors().get(0).contains("Рядок 1"));
        assertTrue(result.errors().get(2).contains("Рядок 3"));
    }

    @Test
    void rejectsWrongFieldCount() {
        List<String> lines = List.of(
                "Листяні;Береза;190.0;510.00",
                "Хвойні;Сосна;120.0;300.0;7;зайве");

        NurseryAnalyzer.AnalysisResult result = NurseryAnalyzer.analyze(lines);

        assertEquals(0, result.validCount());
        assertEquals(2, result.errors().size());
        assertTrue(result.errors().get(0).contains("очікується 5 полів"));
    }

    @Test
    void rejectsInvalidNumericFields() {
        List<String> lines = List.of(
                "Хвойні;Туя;не_число;320.00;5",
                "Хвойні;Туя;100.0;ціна;5",
                "Хвойні;Туя;100.0;320.00;три");

        NurseryAnalyzer.AnalysisResult result = NurseryAnalyzer.analyze(lines);

        assertEquals(0, result.validCount());
        assertEquals(3, result.errors().size());
        assertTrue(result.errors().get(0).contains("помилковий формат"));
    }

    @Test
    void rejectsNegativeNumbers() {
        List<String> lines = List.of(
                "Квітучі;Гортензія;-15.0;390.00;2",
                "Квітучі;Гортензія;45.0;-10.00;2",
                "Квітучі;Гортензія;45.0;390.00;-1");

        NurseryAnalyzer.AnalysisResult result = NurseryAnalyzer.analyze(lines);

        assertEquals(0, result.validCount());
        assertEquals(3, result.errors().size());
        assertTrue(result.errors().get(0).contains("від'ємне числове значення"));
    }

    @Test
    void handlesFileWithNoValidRecordsSafely() {
        NurseryAnalyzer.AnalysisResult result = NurseryAnalyzer.analyze(List.of("пошкоджений рядок"));
        String report = NurseryAnalyzer.formatReport(result);

        assertEquals(0, result.validCount());
        assertEquals(0.0, result.averageHeightCm(), 0.0001);
        assertEquals(0.0, result.maxPrice(), 0.0001);
        assertEquals(0, result.minWateringDays());
        assertTrue(report.contains("коректних записів не знайдено"));
    }

    @Test
    void preservesUkrainianTextAndUsesDotDecimalSeparator() {
        NurseryAnalyzer.AnalysisResult result = NurseryAnalyzer.analyze(
                List.of("Квітучі;Лаванда вузьколиста;40.5;160.25;2"));
        String report = NurseryAnalyzer.formatReport(result);

        assertTrue(report.contains("Розсадник рослин"));
        assertTrue(report.contains("40.50 см"));
        assertTrue(report.contains("160.25 грн"));
    }

    @Test
    void versionContainsProjectVersionAndBuildNumber() {
        String version = BuildInfo.version();
        assertTrue(version.matches("\\d+\\.\\d+\\.\\d+\\+\\w+"),
                "Неочікуваний формат версії: %s".formatted(version));
    }

    @Test
    void cliReadsInputAndWritesReportFile() throws Exception {
        Path input = tempDir.resolve("plants.csv");
        Path output = tempDir.resolve("nested").resolve("report.txt");
        Files.writeString(input, "Хвойні;Ялина;100.0;500.00;4\n", StandardCharsets.UTF_8);

        ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
        ByteArrayOutputStream errBuf = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBuf, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(errBuf, true, StandardCharsets.UTF_8);

        int code = Main.run(new String[]{"--input", input.toString(), "--output", output.toString()}, out, err);

        assertEquals(0, code);
        assertTrue(Files.exists(output));
        String fileContent = Files.readString(output, StandardCharsets.UTF_8);
        assertTrue(fileContent.contains("Коректних записів:"));
        assertTrue(fileContent.contains("500.00 грн"));
    }
}