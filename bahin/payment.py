"""Payment: a recorded, SIMULATED transfer between two members."""

import datetime

from bahin.errors import ValidationError
from bahin.member import Member
from bahin.money import Money


class Payment:
    """A recorded, SIMULATED payment from one member to another.

    Bahin never moves real money; this only records that the members say a
    payment happened.
    """

    def __init__(self, sender, receiver, amount, method, payment_date):
        if not isinstance(sender, Member) or not isinstance(receiver, Member):
            raise ValidationError("A payment needs a sender and a receiver.")
        if sender == receiver:
            raise ValidationError("A member cannot pay themselves.")
        if not isinstance(amount, Money) or not amount.is_positive():
            raise ValidationError("A payment amount must be greater than zero.")
        if not isinstance(method, str) or not method.strip():
            raise ValidationError("A payment needs a method label, such as GCash.")
        if not isinstance(payment_date, datetime.date):
            raise ValidationError("A payment needs a date.")
        self._sender = sender
        self._receiver = receiver
        self._amount = amount
        self._method = method.strip()
        self._date = payment_date

    @property
    def sender(self):
        return self._sender

    @property
    def receiver(self):
        return self._receiver

    @property
    def amount(self):
        return self._amount

    @property
    def method(self):
        return self._method

    @property
    def date(self):
        return self._date
