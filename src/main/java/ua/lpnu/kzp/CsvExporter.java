package ua.lpnu.kzp;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** Універсальний рефлексивний експортер плоских об'єктів у файл CSV (UTF-8). */
public final class CsvExporter {

    private CsvExporter() {
    }

    /**
     * Записує анотовані поля об'єктів у файл CSV у кодуванні UTF-8.
     *
     * @param <T> тип записів
     * @param path цільовий шлях до файлу
     * @param type клас записів з анотаціями {@link CsvColumn}
     * @param records список об'єктів для експорту
     * @throws DataStorageException якщо відсутні анотовані поля, порушено доступ або стався збій вводу-виводу
     */
    public static <T> void write(Path path, Class<T> type, List<? extends T> records)
            throws DataStorageException {
        Objects.requireNonNull(path, "Шлях до файлу не може бути null");
        Objects.requireNonNull(type, "Клас типу не може бути null");
        Objects.requireNonNull(records, "Список записів не може бути null");

        List<Field> fields = annotatedFields(type);
        if (fields.isEmpty()) {
            throw new DataStorageException("Клас " + type.getName() + " не містить полів з @CsvColumn");
        }

        String header = fields.stream()
                .map(field -> escape(field.getAnnotation(CsvColumn.class).value()))
                .collect(Collectors.joining(","));

        StringBuilder out = new StringBuilder(header).append(System.lineSeparator());

        for (T record : records) {
            if (record == null) {
                throw new DataStorageException("Колекція для експорту містить null-елемент");
            }
            List<String> rowValues = new ArrayList<>(fields.size());
            for (Field field : fields) {
                try {
                    rowValues.add(escape(field.get(record)));
                } catch (IllegalAccessException ex) {
                    throw new DataStorageException(
                            "Не вдалося прочитати поле '" + field.getName() + "' під час експорту", ex);
                }
            }
            out.append(String.join(",", rowValues)).append(System.lineSeparator());
        }

        try {
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(
                    path,
                    out.toString(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE);
        } catch (IOException ex) {
            throw new DataStorageException("Помилка запису CSV у файл: " + path, ex);
        }
    }

    private static <T> List<Field> annotatedFields(Class<T> type) throws DataStorageException {
        List<Field> result = new ArrayList<>();
        for (Class<?> current = type; current != null && current != Object.class; current = current.getSuperclass()) {
            Arrays.stream(current.getDeclaredFields())
                    .filter(field -> field.isAnnotationPresent(CsvColumn.class))
                    .forEach(result::add);
        }
        result.sort(Comparator.comparing(Field::getName));
        for (Field field : result) {
            try {
                if (!field.trySetAccessible()) {
                    throw new DataStorageException("Немає доступу до поля '" + field.getName() + "'");
                }
            } catch (SecurityException ex) {
                throw new DataStorageException("Доступ до поля '" + field.getName() + "' заборонено", ex);
            }
        }
        return List.copyOf(result);
    }

    private static String escape(Object value) {
        String text = Objects.toString(value, "");
        boolean needsQuotes = text.indexOf(',') >= 0
                || text.indexOf('"') >= 0
                || text.indexOf('\r') >= 0
                || text.indexOf('\n') >= 0;
        if (!needsQuotes) {
            return text;
        }
        return '"' + text.replace("\"", "\"\"") + '"';
    }
}
