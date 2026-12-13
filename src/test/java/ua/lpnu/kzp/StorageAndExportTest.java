package ua.lpnu.kzp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class StorageAndExportTest {

    @TempDir
    Path tempDir;

    @Test
    void repositoryStoresSnapshotAndFindsByPredicate() {
        Repository<PlantRecord> repo = new Repository<>();
        PlantRecord first = new PlantRecord("Туя західна", 3, 145.0, 650.0, 2);
        PlantRecord second = new PlantRecord("Лаванда вузьколиста", 2, 55.0, 210.0, 4);
        repo.add(first);
        repo.add(second);

        List<PlantRecord> snapshot = repo.all();
        assertEquals(2, snapshot.size());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.add(first));

        List<PlantRecord> frequent = repo.find(r -> r.wateringDays() <= 2);
        assertEquals(List.of(first), frequent);
    }

    @Test
    void exportEscapesCommaQuotesAndMultilineAndRestoresRoundTrip() throws Exception {
        List<PlantRecord> original = List.of(
                new PlantRecord("Туя смарагд, секція А", 4, 180.0, 920.0, 2),
                new PlantRecord("Ялівець \"Blue Arrow\"", 2, 120.5, 480.0, 3),
                new PlantRecord("Гортензія\nвологолюбна", 1, 75.0, 340.0, 1),
                new PlantRecord("Самшит вічнозелений", 5, 90.0, 510.0, 4),
                new PlantRecord("Кипарисовик Лавсона", 3, 160.0, 790.0, 2)
        );

        Path csvPath = tempDir.resolve("plants-roundtrip.csv");
        CsvExporter.write(csvPath, PlantRecord.class, original);

        String rawCsv = Files.readString(csvPath, StandardCharsets.UTF_8);
        assertTrue(rawCsv.contains("\"Туя смарагд, секція А\""));
        assertTrue(rawCsv.contains("\"Ялівець \"\"Blue Arrow\"\"\""));
        assertTrue(rawCsv.contains("\"Гортензія\nвологолюбна\""));

        List<List<String>> rows = CsvParser.parseDocument(rawCsv);
        assertEquals(List.of("вік", "висота", "ціна", "вид", "полив"), rows.get(0));
        assertEquals(original.size() + 1, rows.size());

        List<PlantRecord> restored = rows.stream()
                .skip(1)
                .map(fields -> {
                    try {
                        return PlantRecord.fromFields(fields);
                    } catch (DataStorageException ex) {
                        throw new IllegalStateException(ex);
                    }
                })
                .toList();

        assertEquals(original, restored);
    }

    @Test
    void handlesEmptyListAndRejectsMalformedRows() throws Exception {
        Path emptyPath = tempDir.resolve("empty-plants.csv");
        CsvExporter.write(emptyPath, PlantRecord.class, List.of());
        List<List<String>> rows = CsvParser.parseDocument(Files.readString(emptyPath, StandardCharsets.UTF_8));
        assertEquals(1, rows.size());
        assertEquals(List.of("вік", "висота", "ціна", "вид", "полив"), rows.get(0));

        assertThrows(DataStorageException.class, () -> PlantRecord.fromCsv("3,145.0,650.0,Туя"));
        assertThrows(DataStorageException.class, () -> PlantRecord.fromCsv("три,145.0,650.0,Туя,2"));
    }

    @Test
    void wrapsFileSystemErrorWithCause() throws Exception {
        Path directoryAsFile = tempDir.resolve("target-dir");
        Files.createDirectory(directoryAsFile);

        DataStorageException ex = assertThrows(
                DataStorageException.class,
                () -> CsvExporter.write(directoryAsFile, PlantRecord.class, List.of()));
        assertInstanceOf(IOException.class, ex.getCause());
    }
}
