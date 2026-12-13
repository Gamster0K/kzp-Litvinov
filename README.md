# Розсадник рослин (КЗП — варіант №12)

Кросплатформний Java 21 / Maven-застосунок для обліку й аналізу даних розсадника рослин (НУ «Львівська політехніка», кафедра ЕОМ, група КІ-303, Богдан Літвінов).

## Архітектура проєкту

- `PlantKind` — перелік (`enum`) категорій рослин: `CONIFER` (`хвойні`), `DECIDUOUS` (`листяні`), `FRUIT` (`плодові`), `FLOWERING` (`квітучі`).
- `Plant` — абстрактний базовий клас із валідацією полів, фабричним методом `fromCsv(String)`, поліморфним методом `careNeed()` та узгодженими `equals`/`hashCode`.
- `Tree`, `Flower` — підтипи `Plant` із власною реалізацією `careNeed()`.
- `NurseryQueries` — клас чистих потокових запитів (`Stream API`) без мутації вхідної колекції та без розгалужень за підтипами.
- `NurseryAnalyzer` — розбір CSV-рядків, потокова агрегація зведених показників і форматування звіту через `Locale.ROOT`.
- `Main` — консольна точка входу з параметрами `--input` та `--output`.

## Потокові запити (ЛР №4, `NurseryQueries`)

| Запит | Метод | Конвеєр Stream API | Результат |
|---|---|---|---|
| Відбір (`filter`) | `frequentWateringPlants` | `filter(wateringDays <= 2)` -> `toList()` | `List<Plant>` |
| Перетворення (`map`) | `plantNames` | `map(Plant::getName)` -> `distinct()` -> `sorted()` -> `toList()` | `List<String>` |
| Групування (`groupingBy`) | `averagePriceByKind` | `groupingBy(Plant::getKind, EnumMap, averagingDouble(Plant::getPrice))` | `Map<PlantKind, Double>` |
| Статистика (`summarizingDouble`) | `heightStatistics` / `formatHeightStatistics` | `summarizingDouble(Plant::getHeightCm)` (+ явна обробка порожнього набору та `Locale.ROOT`) | `DoubleSummaryStatistics` / `String` |
| Top-N (`sorted` + `limit`) | `topNamesByHeight` | `sorted(BY_HEIGHT_DESC_THEN_NAME)` -> `limit(N)` -> `map(Plant::getName)` -> `toList()` | `List<String>` |
| Безпечний пошук (`Optional`) | `findByName` | `filter(name.equals(...))` -> `findFirst()` | `Optional<Plant>` |
| Дворівневе групування (бонус) | `countByKindAndFrequentWatering` | `groupingBy(Plant::getKind, EnumMap, groupingBy(wateringDays <= 2, counting()))` | `Map<PlantKind, Map<Boolean, Long>>` |

**Порядок операцій у Top-N:** спочатку `sorted(BY_HEIGHT_DESC_THEN_NAME)` (висота за спаданням через `.reversed()`, далі назва за зростанням через `.thenComparing(Plant::getName)`), і лише потім `limit(N)`. Для `N < 0` кидається `IllegalArgumentException`, для `N == 0` повертається порожній список.

## Збирання, тестування та запуск

### Windows (PowerShell)
```powershell
.\mvnw.cmd test
.\mvnw.cmd verify
.\mvnw.cmd package
java -jar target\kzp-litvinov-1.0.0.jar --input data\input.csv --output out\report.txt
```

### Linux / macOS
```bash
./mvnw test
./mvnw verify
./mvnw package
java -jar target/kzp-litvinov-1.0.0.jar --input data/input.csv --output out/report.txt
```

## Якість коду та CI

- **JUnit 5 (`MainTest`, `NurseryQueriesTest`):** 18 тестів (усі 9 попередніх + 9 нових для Stream API, граничних значень, порожнього входу, дублікатів і незмінності вхідного списку).
- **SpotBugs:** статичний аналіз на фазі `verify` (0 попереджень).
- **GitHub Actions (`.github/workflows/build.yml`):** матриця `ubuntu-latest`, `windows-latest`, `macos-latest` із `verify`, `package` та публікацією JAR-артефакту.

## Лабораторна робота №5 (варіант 12 — Розсадник рослин)
- Додано параметризоване сховище Repository<T> (dd, ll із незмінним знімком, ind(Predicate<? super T>)) та виняток DataStorageException із ланцюгом причин (cause).
- Додано анотацію @CsvColumn (RUNTIME, FIELD), рефлексивний експортер CsvExporter (детермінований порядок полів geYears, heightCm, price, species, wateringDays, екранування ком, лапок і перенесень рядка, StandardCharsets.UTF_8) та документний CsvParser.
- Додано плоску модель PlantRecord (species, geYears, heightCm, price, wateringDays) із round-trip перевіркою за ключем species + ageYears.