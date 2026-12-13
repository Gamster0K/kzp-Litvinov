"""Поведінкові тести пакета kzp_lab06 для лабораторної роботи №6 (варіант №12)."""

from __future__ import annotations

from pathlib import Path

import pytest

from kzp_lab06.analysis import (
    average_price_by_species,
    select_frequent_watering,
    summarize_plants,
    unique_species,
)
from kzp_lab06.cli import main as cli_main
from kzp_lab06.errors import DataError
from kzp_lab06.loader import load_records
from kzp_lab06.reporting import format_report, write_report


def test_load_sample_csv_with_comma_and_duplicates() -> None:
    """Перевіряє читання CSV із комою в назві виду, дублікатами та типізацією полів."""
    csv_path = Path("data/plants.csv")
    records = load_records(csv_path)

    assert len(records) == 6
    assert records[2]["species"] == "Thuja smaragd, section A"
    assert isinstance(records[0]["age"], int)
    assert isinstance(records[0]["height"], float)
    assert isinstance(records[0]["price"], float)
    assert isinstance(records[0]["watering_days"], int)

    species_set = unique_species(records)
    assert species_set == {
        "Thuja occidentalis",
        "Lavandula angustifolia",
        "Thuja smaragd, section A",
        "Pinus mugo",
        "Hydrangea paniculata",
    }

    avgs = average_price_by_species(records)
    assert list(avgs.keys()) == sorted(species_set)
    assert avgs["Lavandula angustifolia"] == pytest.approx(195.0)


def test_select_and_summarize_with_args_defaults_and_kwargs() -> None:
    """Перевіряє відбір за порогом, крайове значення порогу та *args / **kwargs."""
    records = [
        {"species": "A", "age": 2, "height": 120.0, "price": 300.0, "watering_days": 2},
        {"species": "B", "age": 3, "height": 180.0, "price": 500.0, "watering_days": 1},
        {"species": "C", "age": 4, "height": 220.0, "price": 900.0, "watering_days": 5},
    ]

    selected = select_frequent_watering(records)
    assert len(selected) == 2

    summary = summarize_plants(
        records,
        "height",
        "price",
        max_watering_days=2,
        height="Сума висот (см)",
        price="Сума цін",
    )
    assert summary["selected_count"] == 2
    assert summary["tallest_height"] == pytest.approx(180.0)
    assert summary["average_price"] == pytest.approx(400.0)
    assert summary["Сума висот (см)"] == pytest.approx(300.0)
    assert summary["Сума цін"] == pytest.approx(800.0)


def test_empty_csv_and_malformed_inputs(tmp_path: Path) -> None:
    """Перевіряє порожній набір записів, відсутній стовпець, хибне число та від'ємне значення."""
    header_only = tmp_path / "empty_records.csv"
    header_only.write_text(
        "species,age,height,price,watering_days\n", encoding="utf-8", newline="\n"
    )
    empty_records = load_records(header_only)
    assert empty_records == []
    empty_summary = summarize_plants(empty_records)
    assert empty_summary["tallest_height"] == pytest.approx(0.0)
    assert empty_summary["average_price"] == pytest.approx(0.0)

    missing_col = tmp_path / "missing_col.csv"
    missing_col.write_text(
        "species,age,height,price\nThuja,2,100.0,300.0\n", encoding="utf-8", newline="\n"
    )
    with pytest.raises(DataError, match="Рядок 1"):
        load_records(missing_col)

    bad_number = tmp_path / "bad_number.csv"
    bad_number.write_text(
        "species,age,height,price,watering_days\nThuja,2,100.0,300.0,2\nPine,abc,80.0,250.0,2\n",
        encoding="utf-8",
        newline="\n",
    )
    with pytest.raises(DataError, match="Рядок 3.*age") as exc_info:
        load_records(bad_number)
    assert isinstance(exc_info.value.__cause__, ValueError)

    negative_price = tmp_path / "negative_price.csv"
    negative_price.write_text(
        "species,age,height,price,watering_days\nThuja,2,100.0,-10.0,2\n",
        encoding="utf-8",
        newline="\n",
    )
    with pytest.raises(DataError, match="Рядок 2.*price"):
        load_records(negative_price)


def test_write_report_and_cli_success_and_error(tmp_path: Path) -> None:
    """Перевіряє запис звіту у UTF-8 та коди завершення CLI для успішного й хибного входу."""
    report_path = tmp_path / "nested" / "summary.txt"
    text = format_report(
        {
            "total_count": 2,
            "selected_count": 1,
            "tallest_height": 150.0,
            "average_price": 450.0,
            "species_set": {"Thuja", "Pinus"},
            "avg_price_by_species": {"Pinus": 500.0, "Thuja": 450.0},
        }
    )
    write_report(report_path, text)
    assert report_path.read_text(encoding="utf-8") == text

    ok_out = tmp_path / "cli_ok.txt"
    rc_ok = cli_main(["data/plants.csv", str(ok_out)])
    assert rc_ok == 0
    assert ok_out.exists()
    assert "Найвища рослина (см): 185.50" in ok_out.read_text(encoding="utf-8")

    broken_csv = tmp_path / "broken.csv"
    broken_csv.write_text(
        "species,age,height,price,watering_days\nThuja,-1,100.0,200.0,2\n", encoding="utf-8"
    )
    bad_out = tmp_path / "cli_bad.txt"
    rc_bad = cli_main([str(broken_csv), str(bad_out)])
    assert rc_bad != 0
