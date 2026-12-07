# kzp-Litvinov — Лабораторні роботи з КЗП (Варіант №12: «Розсадник рослин»)

Репозиторій містить реалізацію лабораторних робіт з курсу «Кросплатформні засоби програмування» (НУ «Львівська політехніка», група КІ-303) для **варіанта №12 — «Розсадник рослин»** на Java 21 із Maven Wrapper, JUnit 5, SpotBugs та Maven Shade.

## Ієрархія та компоненти (ЛР №3)
- `PlantKind` — `enum` з фіксованими категоріями (`CONIFER` «хвойні», `DECIDUOUS` «листяні», `FRUIT` «плодові», `FLOWERING` «квітучі»), підписом `label()` та розпізнаванням `fromLabel(...)`.
- `Plant` — абстрактний базовий клас зі спільними полями (`species`, `name`, `heightCm`, `price`, `wateringDays`, `kind`), валідацією інваріантів, фабричним методом `Plant.fromCsv(...)`, абстрактним поліморфним методом `careNeed()` та узгодженими `equals`/`hashCode`.
- `Tree` — підтип дерев (`final class extends Plant`) з полем `crownSpreadCm` і перевизначеним методом `careNeed()`.
- `Flower` — підтип квітучих рослин (`final class extends Plant`) з полем `bloomWeeks` і перевизначеним методом `careNeed()`.
- `HeightWatering`, `NurserySummary`, `NurseryAnalyzer`, `Main`, `FileReport`, `BuildInfo` — агрегація показників, форматування звіту в `Locale.ROOT`, робота з UTF-8 та CLI (`--help`, `--version`, `--input`, `--output`).

## Збірка, тести та запуск
```powershell
.\mvnw.cmd verify package
java -jar target\kzp-litvinov-1.0.0.jar --input data\input.csv --output out\report.txt
Get-Content out\report.txt -Encoding utf8
```
