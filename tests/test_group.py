import datetime
import unittest

from bahin.bill import Bill
from bahin.errors import ValidationError
from bahin.group import Group
from bahin.member import Member
from bahin.money import Money
from bahin.payment import Payment
from bahin.split_rule import EqualSplitRule

DAY = datetime.date(2026, 11, 1)


class GroupTest(unittest.TestCase):

    def test_add_member_assigns_ids_and_rejects_blank_or_duplicate_names(self):
        group = Group("House")
        a = group.add_member("  Ana ")
        b = group.add_member("Ben")
        self.assertEqual("Ana", a.name)
        self.assertEqual(1, a.id)
        self.assertEqual(2, b.id)
        with self.assertRaises(ValidationError):
            group.add_member("   ")
        with self.assertRaises(ValidationError):
            group.add_member("ana")  # same name, different case
        self.assertEqual(2, len(group.members))

    def test_group_name_cannot_be_blank(self):
        with self.assertRaises(ValidationError):
            Group(" ")

    def test_member_name_setter_validates(self):
        member = Member(1, "Ana")
        member.name = "Anna"
        self.assertEqual("Anna", member.name)
        with self.assertRaises(ValidationError):
            member.name = "  "
        self.assertEqual("Anna", member.name)  # unchanged after the failed attempt

    def test_bill_with_outsider_is_rejected(self):
        group = Group("House")
        ana = group.add_member("Ana")
        outsider = Member(99, "Outsider")
        bill = Bill("Desc", "Cat", ana, Money.parse("10"), DAY, [ana, outsider], EqualSplitRule())
        with self.assertRaises(ValidationError):
            group.add_bill(bill)
        self.assertEqual(0, len(group.bills))

    def test_payment_with_outsider_is_rejected(self):
        group = Group("House")
        ana = group.add_member("Ana")
        outsider = Member(99, "Outsider")
        with self.assertRaises(ValidationError):
            group.record_payment(Payment(outsider, ana, Money.parse("10"), "GCash", DAY))

    def test_payment_validation_rejects_self_payment_and_bad_amount(self):
        a, b = Member(1, "A"), Member(2, "B")
        with self.assertRaises(ValidationError):
            Payment(a, a, Money.parse("10"), "GCash", DAY)
        with self.assertRaises(ValidationError):
            Payment(a, b, Money.ZERO, "GCash", DAY)
        with self.assertRaises(ValidationError):
            Payment(a, b, Money.parse("10"), " ", DAY)

    def test_bills_and_payments_are_logged(self):
        group = Group("House")
        ana = group.add_member("Ana")
        ben = group.add_member("Ben")
        group.add_bill(Bill("Water", "Water", ana, Money.parse("100"), DAY, [ana, ben], EqualSplitRule()))
        self.assertEqual(1, len(group.activity_log))
        group.record_payment(Payment(ben, ana, Money.parse("50"), "GCash", DAY))
        self.assertEqual(2, len(group.activity_log))

    def test_members_list_cannot_be_changed_from_outside(self):
        group = Group("House")
        group.add_member("Ana")
        with self.assertRaises(AttributeError):
            group.members.append(Member(2, "Sneaky"))


if __name__ == "__main__":
    unittest.main()
