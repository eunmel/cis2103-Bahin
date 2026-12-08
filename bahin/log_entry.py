"""Log entries: one class per kind of activity-log event."""

import datetime
from abc import ABC, abstractmethod

from bahin.errors import ValidationError
from bahin.member import Member


class LogEntry(ABC):
    """Parent class for every kind of activity-log event.

    OOP concepts: Abstraction (abstract class with an abstract describe method),
    Inheritance (BillLogEntry and PaymentLogEntry extend it and reuse the
    timestamp and actor) and Polymorphism (format calls describe, and each
    subclass answers differently).
    """

    def __init__(self, timestamp, actor):
        if not isinstance(timestamp, datetime.datetime) or not isinstance(actor, Member):
            raise ValidationError("A log entry needs a time and a member.")
        self._timestamp = timestamp
        self._actor = actor

    @property
    def timestamp(self):
        return self._timestamp

    @property
    def actor(self):
        return self._actor

    @abstractmethod
    def describe(self):
        """Each subclass writes its own sentence about what happened."""

    def format(self):
        """The line shown to the user: time + the subclass's sentence."""
        return f"{self._timestamp:%Y-%m-%d %H:%M}  {self.describe()}"


class BillLogEntry(LogEntry):
    """Log event: someone added a shared bill. Inherits from LogEntry."""

    def __init__(self, timestamp, bill):
        super().__init__(timestamp, bill.payer)
        self._bill = bill

    def describe(self):
        return f"{self.actor.name} logged {self._bill.description} - {self._bill.amount}"


class PaymentLogEntry(LogEntry):
    """Log event: a simulated payment was recorded. Inherits from LogEntry."""

    def __init__(self, timestamp, payment):
        super().__init__(timestamp, payment.sender)
        self._payment = payment

    def describe(self):
        p = self._payment
        return f"{p.sender.name} paid {p.receiver.name} {p.amount} via {p.method} (simulated)"
