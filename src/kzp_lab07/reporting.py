"""Форматування та запис текстового звіту розсадника на базі NurserySummary."""

from __future__ import annotations

from pathlib import Path

from kzp_lab07.models import NurserySummary


def format_report(summary: NurserySummary, *, threshold_days: int = 2) -> str:
    """Форматує незмінний підсумок у сумісний текстовий звіт."""
    species_list = sorted(summary.species_set)
    species_summary = ", ".join(species_list) if species_list else "немає"

    lines: list[str] = [
        "Звіт розсадника рослин (варіант №12)",
        f"Поріг поливу (watering_days <=): {threshold_days}",
        f"Усього записів: {summary.total_count}",
        f"Відібрано записів: {summary.selected_count}",
        f"Найвища рослина (см): {summary.tallest_height:.2f}",
        f"Середня ціна відібраних: {summary.average_price:.2f}",
        f"Унікальні види ({len(species_list)}): {species_summary}",
        "Середня ціна за видом:",
    ]

    for species_name in sorted(summary.avg_price_by_species):
        avg_val = summary.avg_price_by_species[species_name]
        lines.append(f"  - {species_name}: {avg_val:.2f}")

    if not summary.avg_price_by_species:
        lines.append("  - немає даних")

    return chr(10).join(lines) + chr(10)


def write_report(path: Path, text: str) -> None:
    """Створює батьківські каталоги та записує звіт у UTF-8."""
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline=chr(10)) as target:
        target.write(text)
