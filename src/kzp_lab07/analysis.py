"""Об'єктно-орієнтований аналіз рослин розсадника через спільний протокол."""

from __future__ import annotations

from collections.abc import Iterable

from kzp_lab07.models import Careable, NurserySummary, Plant

DEFAULT_MAX_WATERING_DAYS = 2


def select_frequent_watering(
    plants: Iterable[Plant],
    max_watering_days: int = DEFAULT_MAX_WATERING_DAYS,
) -> list[Plant]:
    """Відбирає рослини з інтервалом поливу не більше заданого порогу."""
    return [plant for plant in plants if plant.watering_days <= max_watering_days]


def unique_species(plants: Iterable[Plant]) -> frozenset[str]:
    """Повертає незмінну множину унікальних видів рослин."""
    return frozenset(plant.species for plant in plants)


def average_price_by_species(plants: Iterable[Plant]) -> dict[str, float]:
    """Обчислює середню ціну за кожним видом рослин у відсортованому порядку."""
    plant_list = list(plants)
    species_names = sorted({plant.species for plant in plant_list})
    result: dict[str, float] = {}
    for name in species_names:
        prices = [plant.price for plant in plant_list if plant.species == name]
        result[name] = sum(prices) / len(prices)
    return result


def top_care_target(items: Iterable[Careable]) -> Careable | None:
    """Повертає об'єкт із найбільшим care_score() через протокол Careable."""
    return max(items, key=lambda item: item.care_score(), default=None)


def summarize_plants(
    plants: Iterable[Plant],
    *metrics: str,
    max_watering_days: int = DEFAULT_MAX_WATERING_DAYS,
    **labels: str,
) -> NurserySummary:
    """Формує незмінний підсумок NurserySummary та додаткові метрики."""
    all_plants = list(plants)
    selected = select_frequent_watering(all_plants, max_watering_days=max_watering_days)

    tallest_height = max((plant.height for plant in selected), default=0.0)
    avg_price = sum(plant.price for plant in selected) / len(selected) if selected else 0.0
    total_care = round(sum(plant.care_score() for plant in all_plants), 4)
    top_item = top_care_target(all_plants)
    top_species = top_item.species if isinstance(top_item, Plant) else None

    extra_metrics: dict[str, float] = {}
    for metric in metrics:
        if all_plants and not hasattr(all_plants[0], metric):
            raise ValueError(f"Невідома метрика: {metric}")
        output_key = labels.get(metric, metric)
        extra_metrics[output_key] = round(
            sum(float(getattr(plant, metric)) for plant in selected),
            4,
        )

    return NurserySummary(
        total_count=len(all_plants),
        selected_count=len(selected),
        max_watering_days=max_watering_days,
        species_set=unique_species(all_plants),
        avg_price_by_species=average_price_by_species(all_plants),
        tallest_height=tallest_height,
        average_price=avg_price,
        total_care_score=total_care,
        highest_care_species=top_species,
        extra_metrics=extra_metrics,
    )
