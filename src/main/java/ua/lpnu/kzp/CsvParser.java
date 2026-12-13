package ua.lpnu.kzp;

import java.util.ArrayList;
import java.util.List;

/** Розбирає CSV-рядки та документи з екранованими полями й перенесеннями рядків. */
final class CsvParser {

    private CsvParser() {
    }

    /**
     * Розбирає один рядок CSV на список полів.
     *
     * @param line рядок CSV
     * @return список значень полів
     * @throws DataStorageException якщо формат рядка некоректний
     */
    static List<String> parse(String line) throws DataStorageException {
        List<List<String>> rows = parseDocument(line);
        if (rows.size() != 1) {
            throw new DataStorageException("Очікується рівно один запис CSV, отримано: " + rows.size());
        }
        return rows.get(0);
    }

    /**
     * Розбирає весь CSV-документ із підтримкою лапок та багаторядкових значень.
     *
     * @param text повний текст CSV у кодуванні UTF-8
     * @return список записів, кожен з яких є списком значень полів
     * @throws DataStorageException якщо документ містить синтаксичні помилки лапок
     */
    static List<List<String>> parseDocument(String text) throws DataStorageException {
        if (text == null) {
            throw new DataStorageException("Текст CSV не може бути null");
        }
        if (text.isEmpty()) {
            return List.of();
        }

        List<List<String>> records = new ArrayList<>();
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        boolean quoteClosed = false;

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '"' && !quoted && !quoteClosed && current.length() == 0) {
                quoted = true;
            } else if (ch == '"' && quoted && i + 1 < text.length() && text.charAt(i + 1) == '"') {
                current.append('"');
                i++;
            } else if (ch == '"' && quoted) {
                quoted = false;
                quoteClosed = true;
            } else if (ch == ',' && !quoted) {
                fields.add(current.toString());
                current.setLength(0);
                quoteClosed = false;
            } else if ((ch == '\r' || ch == '\n') && !quoted) {
                fields.add(current.toString());
                records.add(List.copyOf(fields));
                fields = new ArrayList<>();
                current.setLength(0);
                quoteClosed = false;
                if (ch == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') {
                    i++;
                }
            } else {
                if (quoteClosed) {
                    throw new DataStorageException("Неочікуваний символ після закритих лапок CSV");
                }
                current.append(ch);
            }
        }

        if (quoted) {
            throw new DataStorageException("Незакриті подвійні лапки у CSV");
        }
        if (!fields.isEmpty() || current.length() > 0) {
            fields.add(current.toString());
            records.add(List.copyOf(fields));
        }

        return List.copyOf(records);
    }
}
