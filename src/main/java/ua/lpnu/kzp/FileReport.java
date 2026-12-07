package ua.lpnu.kzp;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Ізолює кросплатформне читання та запис текстових файлів у UTF-8. */
public final class FileReport {

    private FileReport() {
    }

    /**
     * Читає всі рядки вхідного файла у фіксованому кодуванні UTF-8.
     *
     * @param input шлях до вхідного CSV-файла
     * @return незмінний список прочитаних рядків
     * @throws IOException якщо файл неможливо прочитати
     */
    public static List<String> readLines(Path input) throws IOException {
        return Files.readAllLines(input, StandardCharsets.UTF_8);
    }

    /**
     * Створює батьківський каталог за потреби та записує текст звіту у UTF-8.
     *
     * @param output шлях до вихідного файла звіту
     * @param report сформований текст звіту
     * @throws IOException якщо каталог або файл неможливо створити чи записати
     */
    public static void writeReport(Path output, String report) throws IOException {
        Path parent = output.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(output, report, StandardCharsets.UTF_8);
    }
}