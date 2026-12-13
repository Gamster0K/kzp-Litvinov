"""Моделі предметної області «Розсадник рослин» (варіант №12)."""

from __future__ import annotations

from dataclasses import dataclass
from typing import Protocol, runtime_checkable


@runtime_checkable
class Careable(Protocol):
    """Протокол об'єктів, для яких можна обчислити оцінку потреби в догляді."""

    def care_score(self) -> float:
        """Повертає числову оцінку потреби в догляді."""
        ...


class Plant:
    """Базова сутність рослини розсадника зі спільним станом та інваріантами."""

    def __init__(
        self,
        species: str,
        age: int,
        height: float,
        price: float,
        watering_days: int,
    ) -> None:
        self.species = species
        self.age = age
        self.height = height
        self.price = price
        self.watering_days = watering_days

    @property
    def species(self) -> str:
        """Повертає назву виду рослини."""
        return self._species

    @species.setter
    def species(self, value: str) -> None:
        cleaned = value.strip()
        if not cleaned:
            raise ValueError("Назва виду не може бути порожньою")
        self._species = cleaned

    @property
    def age(self) -> int:
        """Повертає вік рослини у роках."""
        return self._age

    @age.setter
    def age(self, value: int) -> None:
        if isinstance(value, bool) or value < 0:
            raise ValueError("Вік рослини не може бути від'ємним")
        self._age = int(value)

    @property
    def height(self) -> float:
        """Повертає висоту рослини у сантиметрах."""
        return self._height

    @height.setter
    def height(self, value: float) -> None:
        if isinstance(value, bool) or value <= 0:
            raise ValueError("Висота рослини має бути додатною")
        self._height = float(value)

    @property
    def price(self) -> float:
        """Повертає ціну рослини."""
        return self._price

    @price.setter
    def price(self, value: float) -> None:
        if isinstance(value, bool) or value < 0:
            raise ValueError("Ціна рослини не може бути від'ємною")
        self._price = float(value)

    @property
    def watering_days(self) -> int:
        """Повертає інтервал між поливами у днях."""
        return self._watering_days

    @watering_days.setter
    def watering_days(self, value: int) -> None:
        if isinstance(value, bool) or value <= 0:
            raise ValueError("Інтервал поливу має бути додатним числом днів")
        self._watering_days = int(value)

    def care_score(self) -> float:
        """Базова формула оцінки потреби в догляді."""
        return round(self.price / max(self.watering_days, 1) + self.height * 0.05, 4)

    def sort_key(self) -> tuple[str, int, float]:
        """Повертає детермінований ключ упорядкування рослини."""
        return (self.species, self.watering_days, self.height)

    def __str__(self) -> str:
        return (
            f"{self.species} (вік: {self.age} р., висота: {self.height:.2f} см, "
            f"ціна: {self.price:.2f}, полив кожні {self.watering_days} дн.)"
        )

    def __repr__(self) -> str:
        return (
            f"{type(self).__name__}("
            f"species={self.species!r}, age={self.age!r}, height={self.height!r}, "
            f"price={self.price!r}, watering_days={self.watering_days!r})"
        )

    def __eq__(self, other: object) -> bool:
        if not isinstance(other, Plant):
            return NotImplemented
        return (
            type(self) is type(other)
            and self.species == other.species
            and self.age == other.age
            and self.height == other.height
            and self.price == other.price
            and self.watering_days == other.watering_days
        )


class Tree(Plant):
    """Підтип «Дерево»: оцінка догляду враховує висоту, вік та інтервал поливу."""

    def care_score(self) -> float:
        return round(self.height * 0.35 + self.age * 1.5 + 12.0 / self.watering_days, 4)


class Flower(Plant):
    """Підтип «Квітка»: оцінка догляду враховує частіший полив та вартість рослини."""

    def care_score(self) -> float:
        return round(20.0 / self.watering_days + self.price * 0.25 + self.height * 0.1, 4)


@dataclass(frozen=True)
class NurserySummary:
    """Незмінний підсумок аналізу рослин розсадника."""

    total_count: int
    selected_count: int
    max_watering_days: int
    species_set: frozenset[str]
    avg_price_by_species: dict[str, float]
    tallest_height: float
    average_price: float
    total_care_score: float
    highest_care_species: str | None
    extra_metrics: dict[str, float]
