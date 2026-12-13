"""Аналітичні функції для записів розсадника рослин (варіант №12)."""

from __future__ import annotations

from collections.abc import Iterable

DEFAULT_MAX_WATERING_DAYS = 2


def select_frequent_watering(
    records: Iterable[dict[str, object]],
    max_watering_days: int = DEFAULT_MAX_WATERING_DAYS,
) -> list[dict[str, object]]:
    """Відбирає записи з інтервалом поливу не більше заданого порогу."""
    return [record for record in records if int(str(record["watering_days"])) <= max_watering_days]


def unique_species(records: Iterable[dict[str, object]]) -> set[str]:
    """Повертає множину унікальних видів рослин."""
    return {str(record["species"]) for record in records}


def average_price_by_species(records: Iterable[dict[str, object]]) -> dict[str, float]:
    """Обчислює середню ціну за кожним видом рослин у відсортованому порядку ключів."""
    record_list = list(records)
    species_names = sorted({str(record["species"]) for record in record_list})
    result: dict[str, float] = {}
    for name in species_names:
        prices = [
            float(str(record["price"])) for record in record_list if str(record["species"]) == name
        ]
        result[name] = sum(prices) / len(prices)
    return result


def summarize_plants(
    records: Iterable[dict[str, object]],
    *metrics: str,
    max_watering_days: int = DEFAULT_MAX_WATERING_DAYS,
    **labels: str,
) -> dict[str, object]:
    """Формує підсумок і додаткові метрики з підтримкою *args, типового параметра та **kwargs."""
    all_records = list(records)
    selected = select_frequent_watering(all_records, max_watering_days=max_watering_days)

    tallest_height = max((float(str(item["height"])) for item in selected), default=0.0)
    avg_price = (
        sum(float(str(item["price"])) for item in selected) / len(selected) if selected else 0.0
    )

    summary: dict[str, object] = {
        "total_count": len(all_records),
        "selected_count": len(selected),
        "max_watering_days": max_watering_days,
        "species_set": unique_species(all_records),
        "avg_price_by_species": average_price_by_species(all_records),
        "tallest_height": tallest_height,
        "average_price": avg_price,
    }

    for metric in metrics:
        if all_records and any(metric not in item for item in all_records):
            raise ValueError(f"Невідома метрика: {metric}")
        output_key = labels.get(metric, metric)
        summary[output_key] = sum(float(str(item[metric])) for item in selected)

    return summary
