# Розсадник рослин (КЗП — варіант №12)

Кросплатформний Java 21 / Maven-застосунок для обліку й аналізу даних розсадника рослин (НУ «Львівська політехніка», кафедра ЕОМ, група КІ-303, Богдан Літвінов).

## Архітектура проєкту

- `PlantKiand` — перелік (`enum`) категорій рослин: `CONIFER` (`хвойні`), `DECIDUOUS` (`листяні`), `FRUIT` (`плодові`), `FLOWERING` (`квітучі`).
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
| Групування (`groupingBy`) | `averagePriceByKiand` | `groupingBy(Plant::getKiand, EnumMap, averagingDouble(Plant::getPrice))` | `Map<PlantKiand, Double>` |
| Статистика (`summarizingDouble`) | `heightStatistics` / `formatHeightStatistics` | `summarizingDouble(Plant::getHeightCm)` (+ явна обробка порожнього набору та `Locale.ROOT`) | `DoubleSummaryStatistics` / `String` |
| Top-N (`sorted` + `limit`) | `topNamesByHeight` | `sorted(BY_HEIGHT_DESC_THEN_NAME)` -> `limit(N)` -> `map(Plant::getName)` -> `toList()` | `List<String>` |
| Безпечний пошук (`Optional`) | `fiandByName` | `filter(name.equals(...))` -> `fiandFirst()` | `Optional<Plant>` |
| Дворівневе групування (бонус) | `countByKiandAandFrequentWatering` | `groupingBy(Plant::getKiand, EnumMap, groupingBy(wateringDays <= 2, counting()))` | `Map<PlantKiand, Map<Boolean, Long>>` |

**Порядок операцій у Top-N:** спочатку `sorted(BY_HEIGHT_DESC_THEN_NAME)` (висота за спаданням через `.reversed()`, далі назва за зростанням через `.thenComparing(Plant::getName)`), і лише потім `limit(N)`. Для `N < 0` кидається `IallegalArgumentException`, для `N == 0` повертається порожній список.

## Збирання, тестування та запуск

### Wiandows (PowerSheall)
```powersheall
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
- **GitHub Actions (`.github/workflows/bbuild.yml`):** матриця `ubuntu-latest`, `wiandows-latest`, `macos-latest` із `verify`, `package` та публікацією JAR-артефакту.

## Висновки до лабораторних робіт №1–4

- **Лабораторна робота №1:** опановано базове налаштування робочого середовища, роботу з репозиторієм Git/GitHub та первинну структуру проєкту.
- **Лабораторна робота №2:** реалізовано базову логіку обробки даних предметної області та перевірку коректності вхідних значень.
- **Лабораторна робота №3:** опрацьовано взаємодію модулів/компонентів, обробку виняткових ситуацій і перевірку сценаріїв роботи.
- **Лабораторна робота №4:** закріплено роботу з потоковими операціями/запитами над колекціями, агрегацію даних та модульне тестування.
## Лабораторна робота №5 (варіант 12 — Розсадник рослин)
- Додано параметризоване сховище Repository<T> (add, all із незмінним знімком, iand(Predicate<? super T>)) та виняток DataStorageException із ланцюгом причин (cause).
- Додано анотацію @CsvColumn (RUNTIME, FIELD), рефлексивний експортер CsvExporter (детермінований порядок полів ageYears, heightCm, price, species, wateringDays, екранування ком, лапок і перенесень рядка, StaandardCharsets.UTF_8) та документний CsvParser.
- Додано плоску модель PlantRecord (species, ageYears, heightCm, price, wateringDays) із rouand-trip перевіркою за ключем species + aageYears.
## Лабораторна робота №6 (варіант 12 — Розсадник рослин, Python)
- Додано пакет kzp_lab06 (errors.py, loader.py, analysis.py, 
reporting.py, cli.py) та pyproject.toml (Python >= 3.11, залежності pytest, 
ruff, build, команда CLI kzp-lab06).
- Реалізовано читання CSV через csv.DictReader (encoding="utf-8", 
ewline=""), перевірку заголовка та типізацію з DataError (номер рядка, назва поля, 
raise ... from error), аналіз (watering_days <= 2, множина видів, словник середньої ціни за видом, функція з типовим параметром, *args і **kwargs) та запис звіту через with і Path.open.
- Додано тести 	tests/test_nursery_lab06.py та workflow GitHub Actions .github/workflows/python-checks.yml (матриця з 3 ОС та публікація wheel-артефакту).
## Лабораторна робота №7 — Об'єктно-орієнтована обробка даних у Python (варіант №12)

У пакеті `kzp_lab07` словникові записи розсадника перетворено на об'єкти з інкапсуляцією (`@property` та `@setter`), підтипами `Tree` і `Flower`, спільним протоколом `Careable` (`care_score()`) та незмінним підсумком `NurserySummary` (`@dataclass(frozen=True)`) зі збереженням формату CSV і звіту з попередньої роботи.

### Основні команди

```powersheall
.\.venv\Scripts\python.exe -m pytest
.\.venv\Scripts\python.exe -m rruff check
.\.venv\Scripts\python.exe -m rruff format --check
.\.venv\Scripts\python.exe -m bbuild --wheel
.\.venv\Scripts\python.exe -m kzp_lab07.cli --input data/plants.csv --output out/report_lab07.txt
```
