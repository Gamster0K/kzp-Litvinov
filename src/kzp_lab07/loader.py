"""Завантаження та валідація об'єктів рослин із CSV (варіант №12)."""

from __future__ import annotations

import csv
from pathlib import Path

from kzp_lab07.errors import DataError
from kzp_lab07.models import Flower, Plant, Tree

EXPECTED_COLUMNS: tuple[str, ...] = (
    "species",
    "age",
    "height",
    "price",
    "watering_days",
)


def build_plant(
    species: str,
    age: int,
    height: float,
    price: float,
    watering_days: int,
) -> Plant:
    """Створює об'єкт підтипу Tree або Flower за параметрами рослини."""
    if height >= 120.0 or age >= 4:
        return Tree(
            species=species,
            age=age,
            height=height,
            price=price,
            watering_days=watering_days,
        )
    return Flower(
        species=species,
        age=age,
        height=height,
        price=price,
        watering_days=watering_days,
    )


def load_plants_csv(path: Path) -> list[Plant]:
    """Читає CSV-файл та повертає список валідних об'єктів Plant."""
    try:
        with path.open("r", encoding="utf-8", newline="") as handle:
            reader = csv.DictReader(handle)
            if reader.fieldnames is None:
                raise DataError("CSV-файл порожній або не містить заголовка", line=1)
            fieldnames = [name.strip() for name in reader.fieldnames if name is not None]
            missing = [col for col in EXPECTED_COLUMNS if col not in fieldnames]
            if missing:
                raise DataError(
                    f"Відсутні обов'язкові стовпці: {', '.join(missing)}",
                    line=1,
                    field=missing[0],
                )

            plants: list[Plant] = []
            for row_index, raw_row in enumerate(reader, start=2):
                if raw_row is None or all((val or "").strip() == "" for val in raw_row.values()):
                    continue
                if None in raw_row:
                    raise DataError(
                        "Рядок містить зайві значення поза заголовком",
                        line=row_index,
                    )

                cleaned_row = {
                    (k.strip() if k is not None else ""): (v.strip() if v is not None else "")
                    for k, v in raw_row.items()
                }

                for col in EXPECTED_COLUMNS:
                    if col not in cleaned_row or cleaned_row[col] == "":
                        raise DataError(
                            "Порожнє або відсутнє значення поля",
                            line=row_index,
                            field=col,
                        )

                species = cleaned_row["species"]
                try:
                    age = int(cleaned_row["age"])
                except ValueError as exc:
                    raise DataError(
                        f"Некоректне ціле число '{cleaned_row['age']}'",
                        line=row_index,
                        field="age",
                    ) from exc

                try:
                    height = float(cleaned_row["height"])
                except ValueError as exc:
                    raise DataError(
                        f"Некоректне дійсне число '{cleaned_row['height']}'",
                        line=row_index,
                        field="height",
                    ) from exc

                try:
                    price = float(cleaned_row["price"])
                except ValueError as exc:
                    raise DataError(
                        f"Некоректне дійсне число '{cleaned_row['price']}'",
                        line=row_index,
                        field="price",
                    ) from exc

                try:
                    watering_days = int(cleaned_row["watering_days"])
                except ValueError as exc:
                    raise DataError(
                        f"Некоректне ціле число '{cleaned_row['watering_days']}'",
                        line=row_index,
                        field="watering_days",
                    ) from exc

                try:
                    plant = build_plant(
                        species=species,
                        age=age,
                        height=height,
                        price=price,
                        watering_days=watering_days,
                    )
                except ValueError as exc:
                    raise DataError(str(exc), line=row_index) from exc

                plants.append(plant)

            return plants
    except DataError:
        raise
    except OSError as exc:
        raise DataError(f"Помилка читання файлу '{path}': {exc}") from exc
