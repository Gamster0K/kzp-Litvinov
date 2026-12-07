# Кросплатформні засоби програмування — Варіант №12 («Розсадник рослин»)

Консольний Java 21 застосунок для зчитування, перевірки та статистичного аналізу записів розсадника рослин (лабораторна робота №1, НУ «Львівська політехніка», група КІ-303, Літвінов Богдан).

## Формат вхідного файла (data/input.csv)
Кодування UTF-8, роздільник крапка з комою, без рядка заголовків: species;name;heightCm;price;wateringDays.

## Збірка та запуск
- .\mvnw.cmd test — запуск модульних тестів JUnit 5
- .\mvnw.cmd verify — тести та статичний аналіз SpotBugs
- .\mvnw.cmd package — пакування виконуваного JAR у target/
- java -jar target\kzp-litvinov-1.0.0.jar --version — версія та номер збірки
- java -jar target\kzp-litvinov-1.0.0.jar --input data\input.csv --output out\report.txt — запуск обробки
