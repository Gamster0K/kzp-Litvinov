"""Інтерфейс командного рядка для обробки CSV розсадника рослин."""

from __future__ import annotations

import argparse
import sys
from pathlib import Path

from .analysis import DEFAULT_MAX_WATERING_DAYS, summarize_plants
from .errors import DataError
from .loader import load_records
from .reporting import format_report, write_report


def _write_error(message: str) -> None:
    try:
        sys.stderr.reconfigure(encoding="utf-8")
    except (AttributeError, ValueError):
        pass
    print(f"Помилка даних: {message}", file=sys.stderr)


def main(argv: list[str] | None = None) -> int:
    """Запускає завантаження CSV, аналіз та запис звіту."""
    parser = argparse.ArgumentParser(
        prog="kzp-lab06",
        description="Аналіз CSV-даних розсадника рослин (варіант №12) та формування звіту.",
    )
    parser.add_argument("input_csv", type=Path, help="Шлях до вхідного CSV-файлу (UTF-8)")
    parser.add_argument("output_report", type=Path, help="Шлях до вихідного файлу звіту (UTF-8)")
    parser.add_argument(
        "--max-watering-days",
        type=int,
        default=DEFAULT_MAX_WATERING_DAYS,
        help="Поріг інтервалу поливу (за замовчуванням: 2)",
    )

    args = parser.parse_args(argv)
    try:
        records = load_records(args.input_csv)
        summary = summarize_plants(records, max_watering_days=args.max_watering_days)
        report_text = format_report(summary, threshold_days=args.max_watering_days)
        write_report(args.output_report, report_text)
    except DataError as error:
        _write_error(str(error))
        return 2
    except ValueError as error:
        _write_error(str(error))
        return 2

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
