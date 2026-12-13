# kzp-Litvinov — Розсадник рослин (варіант №12)

Кросплатформний Java-застосунок для обліку та аналізу даних розсадника рослин (НУ «Львівська політехніка», кафедра ЕОМ, група КІ-303, Богдан Літвінов). Проєкт зібрано з використанням Java 21, Maven, JUnit 5, SpotBugs та Maven Shade.

## Архітектура проєкту (ЛР №2)

- `Plant` — модель рослини з полями (`species`, `name`, `heightCm`, `price`, `wateringDays`) та фабричними методами `Plant.of(...)` і `Plant.fromCsv(...)` із перевіркою вхідних значень.
- `HeightWatering` — `record` для зберігання показників висоти (`heightCm`) та частоти поливу (`wateringDays`).
- `NurserySummary` — `record` для зберігання зведених показників аналізу розсадника.
- `NurseryAnalyzer` — розбір CSV-даних (зокрема з роздільником `;`) та формування статистики з використанням `Locale.ROOT`.
- `Main`, `FileReport`, `BuildInfo` — консольна точка входу (`--help`, `--version`, `--input`, `--output`), запис звіту у файл та інформація про збірку у кодуванні UTF-8.

## Збирання, тестування та запуск

```powershell
.\mvnw.cmd verify package
java -jar target\kzp-litvinov-1.0.0.jar --input data\input.csv --output out\report.txt
Get-Content out\report.txt -Encoding utf8
```
