"""Поведінкові тести для об'єктної моделі та CLI розсадника (ЛР №7, варіант №12)."""

from __future__ import annotations

import dataclasses
from pathlib import Path

import pytest

from kzp_lab06.analysis import summarize_plants as lab06_summarize
from kzp_lab06.loader import load_records as lab06_load
from kzp_lab06.reporting import format_report as lab06_format
from kzp_lab07.analysis import DEFAULT_MAX_WATERING_DAYS, summarize_plants, top_care_target
from kzp_lab07.cli import main as cli_main
from kzp_lab07.errors import DataError
from kzp_lab07.loader import load_plants_csv
from kzp_lab07.models import Careable, Flower, NurserySummary, Tree
from kzp_lab07.reporting import format_report


def test_property_setter_validation() -> None:
    """Перевіряє коректні, граничні та помилкові значення властивостей Plant."""
    flower = Flower("Lavandula angustifolia", 1, 35.0, 120.0, 2)
    assert flower.species == "Lavandula angustifolia"
    assert flower.age == 1
    assert flower.height == 35.0
    assert flower.price == 120.0
    assert flower.watering_days == 2

    flower.age = 0
    flower.price = 0.0
    flower.watering_days = 1
    assert flower.age == 0
    assert flower.price == 0.0
    assert flower.watering_days == 1

    with pytest.raises(ValueError):
        flower.species = "   "
    with pytest.raises(ValueError):
        flower.age = -1
    with pytest.raises(ValueError):
        flower.height = 0.0
    with pytest.raises(ValueError):
        flower.price = -5.0
    with pytest.raises(ValueError):
        flower.watering_days = 0


def test_special_methods_and_equality() -> None:
    """Перевіряє __str__, __repr__, __eq__ та поведінку з несумісним типом."""
    tree_a = Tree("Thuja smaragd, section A", 5, 180.0, 450.0, 3)
    tree_b = Tree("Thuja smaragd, section A", 5, 180.0, 450.0, 3)
    flower = Flower("Thuja smaragd, section A", 5, 180.0, 450.0, 3)

    assert tree_a == tree_b
    assert tree_a != flower
    assert (tree_a.__eq__("not-a-plant")) is NotImplemented
    assert "Thuja smaragd, section A" in str(tree_a)
    assert "Tree(" in repr(tree_a)


def test_subtypes_protocol_and_frozen_summary() -> None:
    """Перевіряє різні формули care_score(), протокол Careable та незмінність dataclass."""
    tree = Tree("Quercus robur", 6, 210.0, 600.0, 4)
    flower = Flower("Rosa canina", 2, 45.0, 150.0, 1)

    assert isinstance(tree, Careable)
    assert isinstance(flower, Careable)
    assert tree.care_score() != flower.care_score()

    best = top_care_target([tree, flower])
    assert best is not None
    assert best.care_score() == max(tree.care_score(), flower.care_score())

    summary = summarize_plants([tree, flower], max_watering_days=DEFAULT_MAX_WATERING_DAYS)
    assert isinstance(summary, NurserySummary)
    assert summary.total_count == 2
    assert summary.selected_count == 1
    assert summary.species_set == frozenset({"Quercus robur", "Rosa canina"})

    with pytest.raises(dataclasses.FrozenInstanceError):
        summary.total_count = 99  # type: ignore[misc]


def test_loader_empty_and_invalid_csv(tmp_path: Path) -> None:
    """Перевіряє порожній CSV лише із заголовком та помилку з номером рядка."""
    nl = chr(10)
    empty_csv = tmp_path / "empty.csv"
    empty_csv.write_text(
        "species,age,height,price,watering_days" + nl, encoding="utf-8", newline=nl
    )
    assert load_plants_csv(empty_csv) == []

    bad_csv = tmp_path / "bad.csv"
    bad_csv.write_text(
        nl.join(
            [
                "species,age,height,price,watering_days",
                "Salvia,1,30.0,80.0,2",
                "Salvia,1,30.0,not_a_number,2",
            ]
        )
        + nl,
        encoding="utf-8",
        newline=nl,
    )
    with pytest.raises(DataError) as exc_info:
        load_plants_csv(bad_csv)
    assert exc_info.value.line == 3
    assert exc_info.value.field == "price"


def test_report_compatibility_with_lab06_and_cli(tmp_path: Path) -> None:
    """Перевіряє сумісність звіту з ЛР №6 на data/plants.csv та роботу CLI."""
    csv_path = Path("data/plants.csv")
    lab06_records = lab06_load(csv_path)
    lab06_text = lab06_format(lab06_summarize(lab06_records))

    lab07_plants = load_plants_csv(csv_path)
    lab07_summary = summarize_plants(lab07_plants)
    lab07_text = format_report(lab07_summary)
    assert lab07_text == lab06_text

    out_file = tmp_path / "report.txt"
    rc_ok = cli_main(["--input", str(csv_path), "--output", str(out_file)])
    assert rc_ok == 0
    assert out_file.read_text(encoding="utf-8") == lab06_text

    missing_file = tmp_path / "missing.csv"
    rc_err = cli_main(["--input", str(missing_file), "--output", str(out_file)])
    assert rc_err == 2
