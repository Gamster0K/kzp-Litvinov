# Звіт з лабораторної роботи № 4

## 1. Тема, номер і варіант

- **Дисципліна:** Кросплатформні засоби програмування
- **Лабораторна робота № 4:** Потокова обробка даних у Java-проєкті
- **Виконав:** Богдан Літвінов, група КІ-303, НУ «Львівська політехніка», кафедра ЕОМ
- **Варіант:** № 12 — «Розсадник рослин» (незмінний протягом циклу лабораторних робіт)
- **Локальна ОС і середовище:** Windows 11, JDK 21 (Temurin), Maven Wrapper (`mvnw.cmd`), PowerShell 5.1
- **Цільові ОС у CI:** `ubuntu-latest`, `windows-latest`, `macos-latest`

## 2. Мета роботи

Замінити циклові обчислення в наявній об'єктній моделі розсадника рослин на декларативні запити Stream API без зміни зовнішньої поведінки програми та формату звіту. Реалізувати п'ять базових потокових запитів (`filter`, `map`, `groupingBy`, `summarizingDouble`, `top-5` зі складеним компаратором), безпечний пошук через `Optional`, додаткове дворівневе групування, модульні тести еквівалентності й кросплатформний GitHub Actions CI.

## 3. Стан до і після цієї роботи

- **До ЛР № 4:** у `NurseryAnalyzer.analyze(List<String>)` після парсингу CSV обчислення суми висот, максимальної ціни, мінімального інтервалу поливу та сумарної потреби догляду (`careNeed()`) виконувалися вручну в одному індексованому циклі `for` із проміжним списком `metrics`. Окремого компонента для аналітичних запитів не було.
- **Після ЛР № 4:**
  - створено утилітний клас `NurseryQueries` із чистими потоковими запитами (`frequentWateringPlants`, `plantNames`, `averagePriceByKind`, `heightStatistics`, `formatHeightStatistics`, `topNamesByHeight`, `findByName`, `countByKindAndFrequentWatering`);
  - цикл агрегації у `NurseryAnalyzer.analyze(...)` замінено на виклик `NurseryQueries.heightStatistics(plants)` та числові потоки `mapToDouble(...).max()`, `mapToInt(...).min()`, `mapToDouble(Plant::careNeed).sum()`;
  - зовнішній текстовий формат звіту та всі 9 тестів із `MainTest` збережено без змін;
  - додано 9 тестів у `NurseryQueriesTest` і workflow `.github/workflows/build.yml`.

## 4. Контракт даних

- **Поліморфний базовий тип:** абстрактний клас `Plant` із незмінними (`final`) полями: `species` (`String`), `name` (`String`), `heightCm` (`double`), `price` (`double`), `wateringDays` (`int`), `kind` (`PlantKind`).
- **Підтипи:** `Tree` (додаткове поле `crownSpreadCm`) і `Flower` (додаткове поле `bloomWeeks`), кожен реалізує поліморфний метод `careNeed()`.
- **Перелік категорій (`enum PlantKind`):** `CONIFER` (`хвойні`), `DECIDUOUS` (`листяні`), `FRUIT` (`плодові`), `FLOWERING` (`квітучі`).
- **Правила валідності:** `species` і `name` не `null` і не порожні; `heightCm` і `price` скінченні й невід'ємні; `wateringDays >= 0`; `kind` не `null`. Рівність `equals`/`hashCode` враховує конкретний клас, вид, назву, висоту, інтервал поливу та `PlantKind`.
- **Константи запитів (`NurseryQueries`):** `FREQUENT_WATERING_THRESHOLD_DAYS = 2`, `DEFAULT_TOP_LIMIT = 5`.

## 5. П'ять запитів (та додаткове дворівневе групування)

| № | Запит | Метод | Джерело | Проміжні операції | Кінцева операція / Collector | Тип результату |
|---|---|---|---|---|---|---|
| 1 | Відбір (`filter`) | `frequentWateringPlants` | `plants.stream()` | `filter(p -> p.getWateringDays() <= maxWateringDays)` | `toList()` | `List<Plant>` |
| 2 | Перетворення (`map`) | `plantNames` | `plants.stream()` | `map(Plant::getName)` -> `distinct()` -> `sorted()` | `toList()` | `List<String>` |
| 3 | Групування (`groupingBy`) | `averagePriceByKind` | `plants.stream()` | — | `collect(groupingBy(Plant::getKind, EnumMap::new, averagingDouble(Plant::getPrice)))` | `Map<PlantKind, Double>` |
| 4 | Зведена статистика | `heightStatistics` | `plants.stream()` | — | `collect(summarizingDouble(Plant::getHeightCm))` | `DoubleSummaryStatistics` |
| 5 | Top-N | `topNamesByHeight` | `plants.stream()` | `sorted(BY_HEIGHT_DESC_THEN_NAME)` -> `limit(limit)` -> `map(Plant::getName)` | `toList()` | `List<String>` |
| + | Безпечний пошук | `findByName` | `plants.stream()` | `filter(p -> p.getName().equals(name))` | `findFirst()` | `Optional<Plant>` |
| ★ | Дворівневе групування | `countByKindAndFrequentWatering` | `plants.stream()` | — | `groupingBy(Plant::getKind, EnumMap, groupingBy(wateringDays <= 2, counting()))` | `Map<PlantKind, Map<Boolean, Long>>` |

Жоден метод `NurseryQueries` не містить ручних циклів, розгалужень `if`/`instanceof` за підтипами або консольного виводу всередині колекторів.

## 6. Групування та статистика

- **Групування (`averagePriceByKind`):** ключ — `PlantKind`, фабрика карти — `() -> new EnumMap<>(PlantKind.class)`, що гарантує стабільний порядок ключів відповідно до оголошення `enum` (`CONIFER`, `DECIDUOUS`, `FRUIT`, `FLOWERING`), downstream collector — `Collectors.averagingDouble(Plant::getPrice)`.
- **Дворівневе групування (завдання із зірочкою):** `countByKindAndFrequentWatering` розбиває рослини спершу за `PlantKind` (в `EnumMap`), а всередині кожної групи — за булевою ознакою частого поливу (`wateringDays <= 2`) з підрахунком через `Collectors.counting()`.
- **Зведена статистика (`heightStatistics`):** повертає `DoubleSummaryStatistics` (`count`, `min`, `max`, `sum`, `average`).
- **Порожній вхід і форматування:** на порожньому списку `DoubleSummaryStatistics` має `count=0`, `sum=0.0`, `min=+Infinity`, `max=-Infinity`. Метод `formatHeightStatistics` явно перевіряє `stats.getCount() == 0` і повертає `"count=0 (порожній набір даних)"` замість `Infinity`, а для непорожнього набору форматує дробові значення через `Locale.ROOT` (`"count=7, min=40.00, max=210.00, sum=890.00, avg=127.14"`).

## 7. Компаратор і Top-N

```java
public static final Comparator<Plant> BY_HEIGHT_DESC_THEN_NAME = Comparator
        .comparingDouble(Plant::getHeightCm)
        .reversed()
        .thenComparing(Plant::getName);
```

- **Основний критерій:** `Plant::getHeightCm` за спаданням (`.reversed()` застосовується саме до компаратора висоти до додавання другого критерію).
- **Другий критерій (tie-breaker):** `Plant::getName` за зростанням (алфавітний порядок). Для двох рослин із висотою `180.0 см` («Яблуня Симиренка» і «Береза повисла») першою гарантовано стає «Береза повисла».
- **Порядок операцій і межі `limit`:** виконується `sorted(BY_HEIGHT_DESC_THEN_NAME).limit(limit)`, а не навпаки, щоб відібрати найкращі елементи всієї колекції. При `limit < 0` кидається `IllegalArgumentException`, при `limit == 0` повертається порожній список, при `limit > size` — усі наявні записи. На наборі з 7 записів `top-5` відсікає 2 найнижчі записи.

## 8. Безпечний пошук через Optional

- **Ключ пошуку:** назва (вид) рослини `name` (`Objects.requireNonNull(name, ...)`).
- **Знайдений і дубльований запис:** у контрольному наборі є два записи `"Троянда чайна"` (ціни `240.0` і `320.0`). Виклик `findFirst()` повертає `Optional` із першим записом у початковому порядку (`price=240.0`).
- **Відсутній запис:** пошук `"Невідома рослина"` або пошук у порожньому списку повертає `Optional.empty()` замість `null`, що змушує викликаючий код явно обробити відсутність значення.

## 9. Еквівалентність («цикл -> Stream API -> результат»)

### Контрольний CSV (`data/input.csv`, 5 коректних записів, 4 помилки)

| Показник | Циклова реалізація (ЛР № 3) | Потокова реалізація (ЛР № 4) | Фактичний результат |
|---|---|---|---|
| Кількість коректних записів | `plants.size()` | `plants.size()` | `5` |
| Середня висота | `heightSum / plants.size()` | `NurseryQueries.heightStatistics(plants).getAverage()` | `128.20 см` |
| Максимальна ціна | `if (price > maxPrice)` | `plants.stream().mapToDouble(Plant::getPrice).max().orElse(0.0)` | `1200.00 грн` |
| Найменший інтервал поливу | `if (days < minWatering)` | `plants.stream().mapToInt(Plant::getWateringDays).min().orElse(0)` | `2 дн.` |
| Помилок обробки | `errors.size()` | `errors.size()` | `4` |

### Контрольний набір `NurseryQueriesTest` (7 поліморфних записів `Tree` і `Flower`)

| Запит | Цикловий еквівалент | Конвеєр Stream API | Фактичний результат |
|---|---|---|---|
| Частий полив (`<= 2` дн.) | `for` + `if (wateringDays <= 2)` | `filter(p -> p.getWateringDays() <= 2).toList()` | `[Троянда чайна, Лаванда вузьколиста]` (2 записи) |
| Унікальні види | `TreeSet<String>` у циклі | `map(Plant::getName).distinct().sorted().toList()` | `[Береза повисла, Клен гостролистий, Лаванда вузьколиста, Троянда чайна, Яблуня Симиренка, Ялина блакитна]` |
| Середня ціна за типом | `EnumMap` із сумами й лічильниками | `groupingBy(Plant::getKind, EnumMap, averagingDouble(Plant::getPrice))` | `{CONIFER=850.00, DECIDUOUS=900.00, FRUIT=450.00, FLOWERING=240.00}` |
| Статистика висоти | ручні `sum`, `min`, `max` у `for` | `collect(summarizingDouble(Plant::getHeightCm))` | `count=7, min=40.00, max=210.00, sum=890.00, avg=127.14` |
| Top-5 за висотою і видом | копія списку + `sort` + `subList` | `sorted(BY_HEIGHT_DESC_THEN_NAME).limit(5).map(Plant::getName).toList()` | `[Клен гостролистий, Береза повисла, Яблуня Симиренка, Ялина блакитна, Троянда чайна]` |
| Пошук за видом | `for` + `if (equals)` -> `return` / `null` | `filter(...).findFirst()` | знайдено `Троянда чайна` (`price=240.0`); відсутній -> `Optional.empty()` |
| Дворівневе групування (★) | вкладені карти у циклі `for` | `groupingBy(Plant::getKind, EnumMap, groupingBy(<=2, counting()))` | `FLOWERING={true=2, false=1}`, `DECIDUOUS={false=2}`, `CONIFER={false=1}`, `FRUIT={false=1}` |

Результати повністю збігаються, оскільки потокові конвеєри застосовують ті самі предикати, функції екстракції полів і правила порівняння без зміни порядку джерела.

## 10. Тестування

- Усі **18 модульних тестів JUnit 5** проходять успішно (`0` помилок, `0` пропущених):
  - **`MainTest` (9 попередніх тестів):** валідація CSV, форматування звіту, поліморфізм `careNeed()`, узгоджені `equals`/`hashCode` та `HashSet<Plant>`.
  - **`NurseryQueriesTest` (9 нових тестів):**
    1. `filtersFrequentWateringIncludingBoundaryTwoDays` — перевірка межі `2` дні (`1`, `2` проходять; `3` відсіюється) та від'ємного порогу (`IllegalArgumentException`);
    2. `mapsDistinctSortedPlantNames` — видалення дубліката `"Троянда чайна"` і сортування за абеткою;
    3. `groupsAveragePriceByKindInEnumOrder` — точність середніх значень і порядок ключів `EnumMap`;
    4. `computesHeightStatisticsAndMatchesLegacyLoop` — пряма звірка `sum`, `min`, `max`, `average` і кількості фільтрації з класичним циклом `for` та форматуванням у `Locale.ROOT`;
    5. `ordersTopFiveByHeightDescThenNameAscAndHandlesLimits` — усікання з 7 до 5, tie-breaker при рівній висоті `180.0`, `limit=0`, `limit=20 > size`, `limit=-1`;
    6. `findsFirstMatchingPlantOrReturnsEmptyOptional` — повернення першого дубліката (`price=240.0`) та `Optional.empty()`;
    7. `handlesEmptyCollectionExplicitly` — робота всіх запитів на `List.of()` і відсутність `Infinity` у звіті статистики;
    8. `queriesDoNotMutateInputList` — окремий тест на відсутність мутації змінного `ArrayList`;
    9. `computesTwoLevelGroupingByKindAndFrequentWatering` — перевірка вкладеного `groupingBy`.

## 11. Інфраструктура

- Локальні команди перевірки на Windows:
  - `.\mvnw.cmd test` — 18/18 тестів JUnit 5;
  - `.\mvnw.cmd verify` — компіляція, тести та SpotBugs (`BugInstance size is 0`, `Error size is 0`);
  - `.\mvnw.cmd package` — складання виконуваного shaded JAR `target\kzp-litvinov-1.0.0.jar`;
  - `java -jar target\kzp-litvinov-1.0.0.jar --input data\input.csv --output out\report.txt` — генерація контрольного звіту у UTF-8.
- **GitHub Actions (`.github/workflows/build.yml`):** матриця `ubuntu-latest`, `windows-latest`, `macos-latest` із JDK 21 (Temurin), виконанням `verify`, `package` та завантаженням артефактів `kzp-litvinov-<os>`.
- **Посилання на CI, JAR-артефакт і Git-тег:** CI (3/3 ОС — Ubuntu, Windows, macOS + артефакти `kzp-litvinov-<os>`): https://github.com/Gamster0K/kzp-Litvinov/actions; PR #13: https://github.com/Gamster0K/kzp-Litvinov/pull/13; Git-тег: `v1.4.0`.

## 12. GitHub Issues і Pull Request

| № Issue / PR | Зміна | Перевірка |
|---|---|---|
| Issue #10 | Реалізація `NurseryQueries` (5 запитів, `Optional`, дворівневе групування) та рефакторинг `NurseryAnalyzer` | `.\mvnw.cmd verify`, `NurseryQueriesTest` |
| Issue #11 | Додавання 9 тестів на межі, дублікати, порожній вхід, відсутність мутації та звірку з циклом | 18/18 тестів JUnit 5, 0 попереджень SpotBugs |
| Issue #12 | Оновлення `README.md`, `REPORT.md`, Javadoc і додавання `.github/workflows/build.yml` | Зелений CI на Ubuntu, Windows, macOS + JAR-артефакт |
| PR #13 (`java/lab4` -> `main`) | Зведення рефакторингу циклів на Stream API | Локальний `verify package` + віддалений CI |

## 13. Порівняння реалізацій

- **Що стало читабельнішим:** умови відбору (`filter`), проєкція (`map`), впорядкування (`sorted`), усікання (`limit`) та агрегація (`groupingBy`, `summarizingDouble`) відокремлені в іменовані чисті методи без спільних змінних-акумуляторів. Додавання нового запиту (наприклад, дворівневого групування) не зачіпає існуючі методи й не потребує змін у `NurseryAnalyzer`.
- **Чому не варто оцінювати лише кількістю рядків:** парсинг CSV з номерами рядків і перехопленням винятків залишено в простому циклі `for`, оскільки в потоці обробка індексів і контрольованих помилок виглядала б складніше та менш прозоро. Короткий, але перевантажений побічними ефектами потік гірший за простий цикл; головний критерій — ясність наміру, відсутність мутації стану і легкість тестування.

## 14. Академічна доброчесність

- **Інструмент ШІ:** Gemini (діалоговий режим).
- **Ролі:** Менеджер (декомпозиція задач ЛР № 4), Розробник (обговорення структури `NurseryQueries` і складеного компаратора), Валідатор (підбір 7 тестових записів із межею `2`, дублікатом і tie-breaker), DevOps (налаштування `.github/workflows/build.yml` для 3 ОС), Документатор (структурування `README.md` і `REPORT.md`).
- **Прийняті пропозиції:** виділення `NurseryQueries` з `EnumMap`, `DoubleSummaryStatistics`, `Optional`, явне форматування порожньої статистики без `Infinity` та окремий тест незмінності вхідної колекції.
- **Відхилені пропозиції та виправлені помилки:** відхилено переписування циклу парсингу CSV із номерами рядків на складний потік; виправлено проблеми копіювання here-string у PowerShell 5.1 та перевірено роботу кирилиці в UTF-8 без BOM.
- **Власний внесок і підтвердження розуміння:** самостійно інтегровано код у власну модель ЛР № 3 (`Plant`, `Tree`, `Flower`, `PlantKind`), виконано локальні перевірки `mvnw.cmd verify package` і запуск JAR; кожну проміжну та кінцеву операцію у власному коді проаналізовано та готово до пояснення на захисті.

## 15. Відповіді на контрольні питання

1. **Чим потік відрізняється від колекції?** Колекція — це структура даних у пам'яті, яка зберігає елементи і дозволяє багаторазовий доступ та зміну. Потік (`Stream`) не зберігає елементи, а описує одноразовий конвеєр обчислень над джерелом даних без його модифікації.
2. **Які частини має типовий конвеєр Stream API?** Джерело (`source`, наприклад `plants.stream()`), нуль або більше проміжних операцій (`filter`, `map`, `distinct`, `sorted`, `limit`) та одну кінцеву операцію (`toList`, `collect`, `findFirst`, `sum`).
3. **Чому проміжні операції називають лінивими?** Вони не виконують обчислень у момент виклику, а лише будують опис конвеєра; реальна обробка елементів починається тільки після виклику кінцевої операції.
4. **Що робить `filter` і який тип має його предикат?** `filter` пропускає далі лише ті елементи, для яких умова повертає `true`; його аргументом є функціональний інтерфейс `Predicate<? super T>`.
5. **Чим `map` відрізняється від `mapToDouble`?** `map` перетворює елементи у потік посилальних типів `Stream<R>` (що для чисел призводить до боксингу у `Double`), а `mapToDouble` створює примітивний `DoubleStream` без накладних витрат на пакування та з готовими методами `sum()`, `min()`, `max()`, `average()`.
6. **Для чого застосовується `distinct` і від чого залежить його результат?** `distinct` прибирає дублікати з потоку; його коректність прямо залежить від узгодженої реалізації `equals()` і `hashCode()` для типу елементів.
7. **Чому порядок `sorted().limit(N)` відрізняється від `limit(N).sorted()`?** `sorted().limit(N)` впорядковує всю колекцію і бере `N` найкращих елементів, тоді як `limit(N).sorted()` спершу обрізає перші `N` елементів у початковому порядку, а потім сортує лише їх.
8. **Яку роль виконує кінцева операція?** Вона запускає виконання лінивого конвеєра, формує підсумковий результат (колекцію, число, статистику, `Optional`) або побічний ефект і закриває потік для повторного використання.
9. **Коли застосовується `Collectors.joining`?** Коли потрібно склеїти потік рядків (`CharSequence`) в один рядок із роздільником і, за потреби, префіксом та суфіксом.
10. **Як `groupingBy` будує карту груп?** Для кожного елемента обчислюється ключ функцією-класифікатором, після чого елементи з однаковим ключем передаються до downstream collector (за замовчуванням `Collectors.toList()`), утворюючи `Map<K, D>`.
11. **Як отримати суму в кожній групі через downstream collector?** Передати другим або третім аргументом у `Collectors.groupingBy` колектор `Collectors.summingInt(...)`, `Collectors.summingLong(...)` або `Collectors.summingDouble(...)`.
12. **Які показники містить `DoubleSummaryStatistics`?** Кількість елементів (`count`), суму (`sum`), мінімум (`min`), максимум (`max`) та середнє арифметичне (`average`).
13. **Які значення має статистика для порожнього потоку?** `count = 0`, `sum = 0.0`, `average = 0.0`, `min = Double.POSITIVE_INFINITY`, `max = Double.NEGATIVE_INFINITY`, тому під час форматування звіту випадок `count == 0` треба обробляти окремо.
14. **Як утворюється складений компаратор?** Через ланцюжок `Comparator.comparing(...)` (або `comparingDouble`/`comparingInt`), за потреби `.reversed()`, і додаткові критерії рівності через `.thenComparing(...)`.
15. **Чому `reversed()` потрібно застосовувати до окремого ключа до `thenComparing`?** Бо виклик `reversed()` після `thenComparing` інвертує напрямок усього вже складеного компаратора, а не лише першого критерію.
16. **Яку проблему розв'язує `Optional` у методі пошуку?** Він усуває неявне повернення `null` на межі методу і робить можливу відсутність результату частиною сигнатури, знижуючи ризик `NullPointerException`.
17. **Чим відрізняються `orElse`, `orElseThrow` і `ifPresent`?** `orElse` повертає запасне значення за відсутності результату; `orElseThrow` кидає виняток; `ifPresent` виконує передану дію (`Consumer`) лише тоді, коли значення наявне.
18. **Чому накопичення результату через зовнішній змінний список у `forEach` небажане?** Це створює прихований побічний ефект, погіршує читабельність і ламає безпечність у паралельних потоках; натомість слід використовувати `toList()` або `collect(...)`.
19. **Які властивості мають бути перевірені під час рефакторингу циклу на потік?** Збіг числових агрегатів і порядку результатів, обробка порожнього входу, дублікатів, граничних умов фільтра та `limit`, відсутність мутації вхідної колекції й проходження всіх попередніх тестів.
20. **За яких умов паралельний потік може бути виправданим?** На великому обсязі даних, коли обчислення над елементами ресурсомісткі, операції асоціативні й без спільного змінного стану, структура джерела добре ділиться (наприклад, `ArrayList` чи масив), а прискорення підтверджено вимірюванням.

## 16. Висновки

У ході лабораторної роботи № 4 циклову агрегацію показників проєкту «Розсадник рослин» (варіант № 12) переведено на декларативні конвеєри Stream API без зміни формату звіту та існуючої поведінки. Створено клас чистих запитів `NurseryQueries`, реалізовано всі п'ять обов'язкових запитів, безпечний пошук через `Optional` і додаткове дворівневе групування. Еквівалентність підтверджено 18 тестами JUnit 5 і статичним аналізом SpotBugs (`0` дефектів), а конфігурація GitHub Actions забезпечує перевірку збирання й пакування JAR на Ubuntu, Windows та macOS. Сформований шар чистих запитів є основою для наступної лабораторної роботи з обробкою файлів, винятків і експорту даних.
