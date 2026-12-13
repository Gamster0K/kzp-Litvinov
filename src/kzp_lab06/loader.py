"""Читання та валідація CSV-записів розсадника рослин."""

from __future__ import annotations

import csv
from pathlib import Path

from .errors import DataError

REQUIRED_FIELDS: frozenset[str] = frozenset({"species", "age", "height", "price", "watering_days"})


def load_records(path: Path) -> list[dict[str, object]]:
    """Читає CSV у кодуванні UTF-8 і повертає список типізованих записів.

    Викидає DataError із номером рядка та назвою поля при пошкоджених даних.
    """
    try:
        with path.open("r", encoding="utf-8", newline="") as source:
            reader = csv.DictReader(source)
            if reader.fieldnames is None:
                raise DataError("Рядок 1: відсутній заголовок CSV у файлі")
            fieldnames = {name.strip() for name in reader.fieldnames if name is not None}
            missing_cols = sorted(REQUIRED_FIELDS - fieldnames)
            if missing_cols:
                raise DataError(f"Рядок 1: відсутні обов'язкові стовпці: {', '.join(missing_cols)}")

            records: list[dict[str, object]] = []
            for row_number, row in enumerate(reader, start=2):
                if None in row or any(value is None for value in row.values()):
                    raise DataError(f"Рядок {row_number}: порушена кількість або формат полів")

                species = _require_non_empty_str(row, "species", row_number)
                age = _parse_non_negative_int(row, "age", row_number)
                height = _parse_positive_float(row, "height", row_number)
                price = _parse_non_negative_float(row, "price", row_number)
                watering_days = _parse_positive_int(row, "watering_days", row_number)

                records.append(
                    {
                        "species": species,
                        "age": age,
                        "height": height,
                        "price": price,
                        "watering_days": watering_days,
                    }
                )
            return records
    except DataError:
        raise
    except OSError as error:
        raise DataError(f"Не вдалося відкрити або прочитати файл '{path}'") from error
    except csv.Error as error:
        raise DataError(f"Помилка розбору CSV у файлі '{path}'") from error


def _require_non_empty_str(row: dict[str, str], field: str, row_number: int) -> str:
    try:
        value = row[field].strip()
    except (KeyError, AttributeError) as error:
        raise DataError(f"Рядок {row_number}: поле '{field}' відсутнє або некоректне") from error
    if not value:
        raise DataError(f"Рядок {row_number}: поле '{field}' не може бути порожнім")
    return value


def _parse_non_negative_int(row: dict[str, str], field: str, row_number: int) -> int:
    raw = _require_non_empty_str(row, field, row_number)
    try:
        value = int(raw)
    except ValueError as error:
        raise DataError(f"Рядок {row_number}: поле '{field}' має бути цілим числом") from error
    if value < 0:
        raise DataError(f"Рядок {row_number}: поле '{field}' не може бути від'ємним")
    return value


def _parse_positive_int(row: dict[str, str], field: str, row_number: int) -> int:
    value = _parse_non_negative_int(row, field, row_number)
    if value <= 0:
        raise DataError(f"Рядок {row_number}: поле '{field}' має бути додатним")
    return value


def _parse_positive_float(row: dict[str, str], field: str, row_number: int) -> float:
    raw = _require_non_empty_str(row, field, row_number)
    try:
        value = float(raw)
    except ValueError as error:
        raise DataError(f"Рядок {row_number}: поле '{field}' має бути дійсним числом") from error
    if value <= 0.0:
        raise DataError(f"Рядок {row_number}: поле '{field}' має бути додатним")
    return value


def _parse_non_negative_float(row: dict[str, str], field: str, row_number: int) -> float:
    raw = _require_non_empty_str(row, field, row_number)
    try:
        value = float(raw)
    except ValueError as error:
        raise DataError(f"Рядок {row_number}: поле '{field}' має бути дійсним числом") from error
    if value < 0.0:
        raise DataError(f"Рядок {row_number}: поле '{field}' не може бути від'ємним")
    return value
