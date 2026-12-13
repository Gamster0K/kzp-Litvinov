"""Форматування та запис детермінованого текстового звіту розсадника."""

from __future__ import annotations

from pathlib import Path


def format_report(summary: dict[str, object], *, threshold_days: int = 2) -> str:
    """Форматує підсумок аналізу у стабільний текстовий звіт."""
    total_count = int(str(summary["total_count"]))
    selected_count = int(str(summary["selected_count"]))
    tallest_height = float(str(summary["tallest_height"]))
    average_price = float(str(summary["average_price"]))

    raw_species = summary.get("species_set", set())
    species_list = (
        sorted(str(item) for item in raw_species)
        if isinstance(raw_species, set | list | tuple)
        else []
    )

    raw_totals = summary.get("avg_price_by_species", {})
    avg_by_species = dict(raw_totals) if isinstance(raw_totals, dict) else {}

    species_summary = ", ".join(species_list) if species_list else "немає"

    lines: list[str] = [
        "Звіт розсадника рослин (варіант №12)",
        f"Поріг поливу (watering_days <=): {threshold_days}",
        f"Усього записів: {total_count}",
        f"Відібрано записів: {selected_count}",
        f"Найвища рослина (см): {tallest_height:.2f}",
        f"Середня ціна відібраних: {average_price:.2f}",
        f"Унікальні види ({len(species_list)}): {species_summary}",
        "Середня ціна за видом:",
    ]

    for species_name in sorted(avg_by_species):
        avg_val = float(str(avg_by_species[species_name]))
        lines.append(f"  - {species_name}: {avg_val:.2f}")

    if not avg_by_species:
        lines.append("  - немає даних")

    return "\n".join(lines) + "\n"


def write_report(path: Path, text: str) -> None:
    """Створює батьківські каталоги та записує звіт у кодуванні UTF-8."""
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="\n") as target:
        target.write(text)
