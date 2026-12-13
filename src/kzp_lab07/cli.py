"""Інтерфейс командного рядка для об'єктної обробки даних розсадника (ЛР №7)."""

from __future__ import annotations

import argparse
import sys
from collections.abc import Sequence
from pathlib import Path

from kzp_lab07.analysis import DEFAULT_MAX_WATERING_DAYS, summarize_plants
from kzp_lab07.errors import DataError
from kzp_lab07.loader import load_plants_csv
from kzp_lab07.reporting import format_report, write_report


def build_parser() -> argparse.ArgumentParser:
    """Створює парсер аргументів CLI."""
    parser = argparse.ArgumentParser(
        prog="kzp-lab07",
        description="Об'єктно-орієнтований аналіз даних розсадника рослин (варіант №12).",
    )
    parser.add_argument(
        "--input",
        type=Path,
        default=Path("data/plants.csv"),
        help="Шлях до вхідного CSV-файлу",
    )
    parser.add_argument(
        "--output",
        type=Path,
        default=Path("out/report_lab07.txt"),
        help="Шлях до вихідного текстового звіту",
    )
    parser.add_argument(
        "--max-watering-days",
        type=int,
        default=DEFAULT_MAX_WATERING_DAYS,
        help="Поріг інтервалу поливу (watering_days <= значення)",
    )
    return parser


def main(argv: Sequence[str] | None = None) -> int:
    """Запускає обробку CSV та формування звіту, повертаючи код завершення."""
    parser = build_parser()
    args = parser.parse_args(argv)
    try:
        plants = load_plants_csv(args.input)
        summary = summarize_plants(plants, max_watering_days=args.max_watering_days)
        report_text = format_report(summary, threshold_days=args.max_watering_days)
        write_report(args.output, report_text)
    except DataError as exc:
        sys.stderr.write(f"Помилка даних: {exc}" + chr(10))
        return 2
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
