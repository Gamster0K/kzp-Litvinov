package ua.lpnu.kzp;

import java.util.List;
import java.util.Objects;

/**
 * Плоский запис рослини розсадника (варіант №12) для експорту в CSV та відновлення.
 * Порядок полів у CSV визначається алфавітним сортуванням імен полів:
 * ageYears ("вік"), heightCm ("висота"), price ("ціна"), species ("вид"), wateringDays ("полив").
 */
public final class PlantRecord {

    @CsvColumn("вид")
    private final String species;

    @CsvColumn("вік")
    private final int ageYears;

    @CsvColumn("висота")
    private final double heightCm;

    @CsvColumn("ціна")
    private final double price;

    @CsvColumn("полив")
    private final int wateringDays;

    /**
     * Створює валідний запис рослини.
     *
     * @param species назва/вид рослини
     * @param ageYears вік у роках (>= 0)
     * @param heightCm висота у см (> 0)
     * @param price ціна (>= 0)
     * @param wateringDays інтервал поливу у днях (>= 1)
     */
    public PlantRecord(String species, int ageYears, double heightCm, double price, int wateringDays) {
        if (species == null || species.isBlank()) {
            throw new IllegalArgumentException("Вид рослини не може бути порожнім");
        }
        if (ageYears < 0) {
            throw new IllegalArgumentException("Вік не може бути від'ємним: " + ageYears);
        }
        if (!Double.isFinite(heightCm) || heightCm <= 0.0) {
            throw new IllegalArgumentException("Висота має бути скінченним додатним числом: " + heightCm);
        }
        if (!Double.isFinite(price) || price < 0.0) {
            throw new IllegalArgumentException("Ціна має бути скінченним невід'ємним числом: " + price);
        }
        if (wateringDays <= 0) {
            throw new IllegalArgumentException("Інтервал поливу має бути додатним: " + wateringDays);
        }
        this.species = species.trim();
        this.ageYears = ageYears;
        this.heightCm = heightCm;
        this.price = price;
        this.wateringDays = wateringDays;
    }

    /**
     * Відновлює запис із одного CSV-рядка (у детермінованому порядку полів експорту).
     *
     * @param line один рядок CSV
     * @return відновлений об'єкт {@link PlantRecord}
     * @throws DataStorageException якщо рядок пошкоджений або містить хибні значення
     */
    public static PlantRecord fromCsv(String line) throws DataStorageException {
        return fromFields(CsvParser.parse(line));
    }

    /**
     * Відновлює запис із вже розібраного списку полів.
     *
     * @param fields список із 5 значень у порядку полів експорту
     * @return відновлений об'єкт {@link PlantRecord}
     * @throws DataStorageException якщо кількість або формат полів некоректні
     */
    static PlantRecord fromFields(List<String> fields) throws DataStorageException {
        Objects.requireNonNull(fields, "Список полів не може бути null");
        if (fields.size() != 5) {
            throw new DataStorageException("Очікується 5 полів CSV, отримано: " + fields.size());
        }
        try {
            int age = Integer.parseInt(fields.get(0).trim());
            double height = Double.parseDouble(fields.get(1).trim());
            double plantPrice = Double.parseDouble(fields.get(2).trim());
            String plantSpecies = fields.get(3);
            int watering = Integer.parseInt(fields.get(4).trim());
            return new PlantRecord(plantSpecies, age, height, plantPrice, watering);
        } catch (IllegalArgumentException ex) {
            throw new DataStorageException("Некоректні значення у записі рослини", ex);
        }
    }

    public String species() {
        return species;
    }

    public int ageYears() {
        return ageYears;
    }

    public double heightCm() {
        return heightCm;
    }

    public double price() {
        return price;
    }

    public int wateringDays() {
        return wateringDays;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PlantRecord that)) {
            return false;
        }
        return ageYears == that.ageYears
                && Double.compare(heightCm, that.heightCm) == 0
                && Double.compare(price, that.price) == 0
                && wateringDays == that.wateringDays
                && species.equals(that.species);
    }

    @Override
    public int hashCode() {
        return Objects.hash(species, ageYears, heightCm, price, wateringDays);
    }
}
