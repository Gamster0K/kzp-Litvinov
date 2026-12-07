# kzp-Litvinov � ���������� ������ � ��� (������ �12: ���������� ������)

���������� ������ ��������� ������������ ���� � ����� �������������� ������ �������������� (�� ��������� ���������, ����� ʲ-303) ��� **������� �12 � ���������� ������** �� Java 21 �� Maven, JUnit 5, SpotBugs �� Maven Shade.

## ������ ���������� (�� �2)
- Plant � �������������� ������� ������� (species, name, heightCm, price, wateringDays) � ���������� �������� Plant.of(...) �� Plant.fromCsv(...) � ��������� ����.
- HeightWatering � ��������� record ��� ���������� ������ (heightCm) �� ��������� ������ (wateringDays).
- NurserySummary � ���������� record � ������������ ����������� �� �������� ������� �� ������.
- NurseryAnalyzer � ����� ������� CSV-����� (;-������� ����) �� ������������ ���� � ����� Locale.ROOT.
- Main, FileReport, BuildInfo � CLI-��������� (--help, --version, --input, --output), �������/����� ����� � UTF-8 �� ������� �����.

## �����, ����� �� ������
.\mvnw.cmd verify package
java -jar target\kzp-litvinov-1.0.0.jar --input data\input.csv --output out\report.txt
Get-Content out\report.txt -Encoding utf8
