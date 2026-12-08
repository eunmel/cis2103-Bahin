"""Split rules: HOW a bill's total is divided among members."""

from abc import ABC, abstractmethod

from bahin.errors import ValidationError
from bahin.money import Money


class SplitRule(ABC):
    """Abstraction (interface): says WHAT a split rule must do, not HOW.

    A Bill only knows this class, so a new rule (for example, split by days
    present) can be added later without changing Bill.
    """

    @abstractmethod
    def split(self, total, members):
        """Returns {member: share}. The shares must add up exactly to the total."""

    @property
    @abstractmethod
    def name(self):
        """A short name to show the user, such as 'Equal split'."""


class EqualSplitRule(SplitRule):
    """Splits a total equally among ONLY the members passed in.

    A member who is not in the list gets no share at all.

    OOP concepts: Inheritance/Polymorphism (it is a SplitRule) and Abstraction.
    """

    def split(self, total, members):
        if not isinstance(total, Money):
            raise ValidationError("A total amount is required.")
        if not members:
            raise ValidationError("A bill needs at least one member to split with.")
        shares = total.split_evenly(len(members))
        result = {}
        for member, share in zip(members, shares):
            if member in result:
                raise ValidationError(f"{member} is listed twice in the split.")
            result[member] = share
        return result

    @property
    def name(self):
        return "Equal split"
