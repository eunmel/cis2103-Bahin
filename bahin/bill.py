"""Bill: one shared expense."""

import datetime

from bahin.errors import ValidationError
from bahin.member import Member
from bahin.money import Money
from bahin.split_rule import SplitRule


class Bill:
    """One shared expense: who paid, how much, when, what category, and which
    members are included in the split.

    OOP concepts: Encapsulation (private attributes, validation in __init__,
    read-only properties, members kept in a tuple) and Polymorphism
    (calculate_shares calls whatever SplitRule it was given).

    A Bill never changes after it is created. To fix a mistake you would add a
    new bill (refunds come in Progress 2).
    """

    def __init__(self, description, category, payer, amount, bill_date, included_members, rule):
        if not isinstance(description, str) or not description.strip():
            raise ValidationError("A bill needs a description.")
        if not isinstance(category, str) or not category.strip():
            raise ValidationError("A bill needs a category.")
        if not isinstance(payer, Member):
            raise ValidationError("A bill needs a payer.")
        if not isinstance(amount, Money) or not amount.is_positive():
            raise ValidationError("A bill amount must be greater than zero.")
        if not isinstance(bill_date, datetime.date):
            raise ValidationError("A bill needs a date.")
        if not included_members:
            raise ValidationError("A bill must include at least one member.")
        if not isinstance(rule, SplitRule):
            raise ValidationError("A bill needs a split rule.")
        members = list(included_members)
        for index, member in enumerate(members):
            if not isinstance(member, Member):
                raise ValidationError("A bill can only include members.")
            if member in members[:index]:
                raise ValidationError(f"{member} is included in the bill twice.")

        self._description = description.strip()
        self._category = category.strip()
        self._payer = payer
        self._amount = amount
        self._date = bill_date
        self._included_members = tuple(members)  # a tuple cannot be changed
        self._rule = rule

    def calculate_shares(self):
        """Each included member's share. Members who are not included are not in the result."""
        return self._rule.split(self._amount, self._included_members)

    @property
    def description(self):
        return self._description

    @property
    def category(self):
        return self._category

    @property
    def payer(self):
        return self._payer

    @property
    def amount(self):
        return self._amount

    @property
    def date(self):
        return self._date

    @property
    def rule(self):
        return self._rule

    @property
    def included_members(self):
        """A tuple, so other code cannot secretly change who is in the split."""
        return self._included_members
