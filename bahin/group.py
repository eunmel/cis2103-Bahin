"""Group: the household that owns members, bills, payments and the log."""

import datetime

from bahin.activity_log import ActivityLog
from bahin.bill import Bill
from bahin.errors import ValidationError
from bahin.log_entry import BillLogEntry, PaymentLogEntry
from bahin.member import Member
from bahin.payment import Payment


class Group:
    """The household. It owns the members, bills, payments and activity log, and
    it is the only place that adds to them, so every change is checked and logged.

    OOP concepts: Encapsulation (private lists, read-only properties,
    validation) and Composition (a Group HAS members, bills, payments and a log).
    """

    def __init__(self, name):
        self.name = name  # goes through the setter, so it is validated
        self._members = []
        self._bills = []
        self._payments = []
        self._activity_log = ActivityLog()
        self._next_member_id = 1

    @property
    def name(self):
        return self._name

    @name.setter
    def name(self, value):
        if not isinstance(value, str) or not value.strip():
            raise ValidationError("A group name cannot be blank.")
        self._name = value.strip()

    def add_member(self, member_name):
        """Adds a member. A member added later is simply not part of older bills."""
        member = Member(self._next_member_id, member_name)  # validates the name
        for existing in self._members:
            if existing.name.casefold() == member.name.casefold():
                raise ValidationError(f"There is already a member named {existing.name}.")
        self._members.append(member)
        self._next_member_id += 1
        return member

    def add_bill(self, bill):
        if not isinstance(bill, Bill):
            raise ValidationError("A bill is required.")
        self._require_member(bill.payer)
        for member in bill.included_members:
            self._require_member(member)
        self._bills.append(bill)
        self._activity_log.add(BillLogEntry(datetime.datetime.now(), bill))

    def record_payment(self, payment):
        if not isinstance(payment, Payment):
            raise ValidationError("A payment is required.")
        self._require_member(payment.sender)
        self._require_member(payment.receiver)
        self._payments.append(payment)
        self._activity_log.add(PaymentLogEntry(datetime.datetime.now(), payment))

    def _require_member(self, member):
        if member not in self._members:
            raise ValidationError(f"{member.name} is not a member of {self._name}.")

    @property
    def members(self):
        return tuple(self._members)

    @property
    def bills(self):
        return tuple(self._bills)

    @property
    def payments(self):
        return tuple(self._payments)

    @property
    def activity_log(self):
        return self._activity_log
