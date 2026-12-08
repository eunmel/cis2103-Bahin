"""Money: an exact amount of pesos."""

import re
from functools import total_ordering

from bahin.errors import ValidationError

PESO_SIGN = "\u20b1"
MAX_WHOLE_PESO_DIGITS = 12


@total_ordering
class Money:
    """An exact amount of pesos, stored as WHOLE CENTAVOS in an int.

    Why not float? Floats cannot store 0.10 exactly, so money math drifts.
    Whole centavos are exact. Money is immutable: every operation returns a NEW
    Money and never changes the old one.

    OOP concept: Encapsulation (private _centavos, read-only property).
    """

    __slots__ = ("_centavos",)

    def __init__(self, centavos):
        if isinstance(centavos, bool) or not isinstance(centavos, int):
            raise ValidationError("Money must be made from a whole number of centavos.")
        self._centavos = centavos

    @property
    def centavos(self):
        return self._centavos

    @staticmethod
    def parse(text):
        """Turns text such as '1,299.00' or '1299.5' into Money. Rejects bad input."""
        if text is None or not str(text).strip():
            raise ValidationError("Amount is required.")
        original = str(text).strip()
        cleaned = original.replace(PESO_SIGN, "").replace(",", "").strip()
        # Pattern: optional minus sign, digits, optionally a dot and more digits.
        match = re.fullmatch(r"(-?)(\d+)(?:\.(\d*))?", cleaned)
        if match is None:
            raise ValidationError(f"'{original}' is not a valid amount.")
        sign, whole, fraction = match.groups()
        fraction = fraction or ""
        if len(fraction) > 2:
            raise ValidationError("Amount can have at most 2 decimal places (centavos).")
        if len(whole) > MAX_WHOLE_PESO_DIGITS:
            raise ValidationError("Amount is too large.")
        centavos = int(whole) * 100 + int(fraction.ljust(2, "0"))
        return Money(-centavos if sign else centavos)

    def is_zero(self):
        return self._centavos == 0

    def is_positive(self):
        return self._centavos > 0

    def is_negative(self):
        return self._centavos < 0

    def split_evenly(self, parts):
        """Splits this amount into 'parts' shares that ALWAYS add back to the exact total.

        Leftover centavos go one each to the first shares.
        Example: 100.00 split 3 ways gives 33.34, 33.33, 33.33.
        """
        if not isinstance(parts, int) or parts <= 0:
            raise ValidationError(f"Cannot split an amount among {parts} people.")
        sign = -1 if self._centavos < 0 else 1
        absolute = abs(self._centavos)
        base, leftover = divmod(absolute, parts)
        shares = []
        for i in range(parts):
            share = base + (1 if i < leftover else 0)
            shares.append(Money(sign * share))
        return shares

    # --- operators, so we can write a + b, a - b, -a, a < b ---

    def __add__(self, other):
        if not isinstance(other, Money):
            return NotImplemented
        return Money(self._centavos + other._centavos)

    def __sub__(self, other):
        if not isinstance(other, Money):
            return NotImplemented
        return Money(self._centavos - other._centavos)

    def __neg__(self):
        return Money(-self._centavos)

    def __eq__(self, other):
        if not isinstance(other, Money):
            return NotImplemented
        return self._centavos == other._centavos

    def __lt__(self, other):
        if not isinstance(other, Money):
            return NotImplemented
        return self._centavos < other._centavos

    def __hash__(self):
        return hash(self._centavos)

    def __str__(self):
        absolute = abs(self._centavos)
        sign = "-" if self._centavos < 0 else ""
        return f"{sign}{PESO_SIGN}{absolute // 100:,}.{absolute % 100:02d}"

    def __repr__(self):
        return f"Money({self._centavos})"


Money.ZERO = Money(0)
