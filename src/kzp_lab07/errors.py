"""Користувацькі винятки для обробки даних розсадника."""

from __future__ import annotations


class DataError(ValueError):
    """Помилка формату, структури або інваріантів вхідних даних."""

    def __init__(self, message: str, *, line: int | None = None, field: str | None = None) -> None:
        self.line = line
        self.field = field
        details: list[str] = []
        if line is not None:
            details.append(f"рядок {line}")
        if field:
            details.append(f"поле '{field}'")
        prefix = f"[{', '.join(details)}] " if details else ""
        super().__init__(f"{prefix}{message}")
