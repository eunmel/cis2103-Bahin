import datetime
import unittest

from bahin.bill import Bill
from bahin.errors import ValidationError
from bahin.member import Member
from bahin.money import Money
from bahin.split_rule import EqualSplitRule


class BillTest(unittest.TestCase):

    def setUp(self):
        self.a = Member(1, "A")
        self.b = Member(2, "B")
        self.day = datetime.date(2026, 11, 1)
        self.rule = EqualSplitRule()

    def make(self, description="Desc", category="Cat", payer="default", amount="default",
             day="default", included="default", rule="default"):
        return Bill(
            description,
            category,
            self.a if payer == "default" else payer,
            Money.parse("10") if amount == "default" else amount,
            self.day if day == "default" else day,
            [self.a, self.b] if included == "default" else included,
            self.rule if rule == "default" else rule,
        )

    def test_valid_bill_calculates_shares_for_included_members_only(self):
        bill = Bill("Internet", "Internet", self.a, Money.parse("1299"), self.day,
                    [self.a, self.b], self.rule)
        shares = bill.calculate_shares()
        self.assertEqual(2, len(shares))
        self.assertEqual(Money(64950), shares[self.a])
        self.assertEqual(Money(64950), shares[self.b])

    def test_rejects_invalid_fields(self):
        bad_bills = [
            lambda: self.make(description=" "),
            lambda: self.make(category=""),
            lambda: self.make(payer=None),
            lambda: self.make(amount=Money.ZERO),
            lambda: self.make(amount=Money.parse("-5")),
            lambda: self.make(day=None),
            lambda: self.make(included=[]),
            lambda: self.make(included=[self.a, self.a]),
            lambda: self.make(rule=None),
        ]
        for build in bad_bills:
            with self.assertRaises(ValidationError):
                build()

    def test_included_members_cannot_be_changed_from_outside(self):
        original = [self.a, self.b]
        bill = self.make(included=original)
        original.remove(self.b)  # changing the caller's list must not change the bill
        self.assertEqual(2, len(bill.included_members))
        with self.assertRaises(AttributeError):
            bill.included_members.append(Member(3, "C"))  # a tuple has no append


if __name__ == "__main__":
    unittest.main()
