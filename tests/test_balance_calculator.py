import datetime
import unittest

from bahin.balance_calculator import BalanceCalculator
from bahin.bill import Bill
from bahin.group import Group
from bahin.money import Money
from bahin.payment import Payment
from bahin.split_rule import EqualSplitRule

DAY = datetime.date(2026, 11, 1)


def group_with(*names):
    group = Group("Test House")
    for name in names:
        group.add_member(name)
    return group


def bill(payer, amount, included):
    return Bill("Test bill", "Test", payer, Money.parse(amount), DAY, included, EqualSplitRule())


def total_of(balances):
    total = Money.ZERO
    for balance in balances.values():
        total += balance
    return total


class BalanceCalculatorTest(unittest.TestCase):

    def setUp(self):
        self.calculator = BalanceCalculator()

    def test_payer_included_in_split_is_owed_the_others_shares(self):
        group = group_with("A", "B", "C")
        a, b, c = group.members
        group.add_bill(bill(a, "300", [a, b, c]))
        balances = self.calculator.calculate(group)
        self.assertEqual(Money.parse("200"), balances[a])
        self.assertEqual(Money.parse("-100"), balances[b])
        self.assertEqual(Money.parse("-100"), balances[c])

    def test_payer_not_included_is_owed_the_whole_bill(self):
        group = group_with("A", "B", "C")
        a, b, c = group.members
        group.add_bill(bill(a, "300", [b, c]))
        balances = self.calculator.calculate(group)
        self.assertEqual(Money.parse("300"), balances[a])
        self.assertEqual(Money.parse("-150"), balances[b])
        self.assertEqual(Money.parse("-150"), balances[c])

    def test_excluded_member_is_not_affected_by_the_bill(self):
        group = group_with("A", "B", "C", "D")
        a, b, c, d = group.members
        group.add_bill(bill(a, "300", [a, b, c]))
        balances = self.calculator.calculate(group)
        self.assertTrue(balances[d].is_zero())  # D was excluded
        self.assertEqual(Money.parse("200"), balances[a])

    def test_member_who_joins_later_only_owes_for_later_bills(self):
        group = group_with("A", "B")
        a, b = group.members
        group.add_bill(bill(a, "200", [a, b]))       # before C joins
        c = group.add_member("C")
        group.add_bill(bill(b, "300", group.members))  # after C joins
        balances = self.calculator.calculate(group)
        self.assertTrue(balances[a].is_zero())              # +100 then -100
        self.assertEqual(Money.parse("100"), balances[b])   # -100 then +200
        self.assertEqual(Money.parse("-100"), balances[c])  # only the second bill

    def test_payment_brings_a_member_to_zero_balance(self):
        group = group_with("A", "B", "C")
        a, b, c = group.members
        group.add_bill(bill(a, "300", [a, b, c]))
        group.record_payment(Payment(b, a, Money.parse("100"), "GCash", DAY))
        balances = self.calculator.calculate(group)
        self.assertTrue(balances[b].is_zero())  # B is settled up
        self.assertEqual(Money.parse("100"), balances[a])
        self.assertEqual(Money.parse("-100"), balances[c])
        self.assertTrue(total_of(balances).is_zero())

    def test_rounding_keeps_every_centavo_and_balances_sum_to_zero(self):
        group = group_with("A", "B", "C")
        a, b, c = group.members
        group.add_bill(bill(a, "100", [a, b, c]))  # 33.34 + 33.33 + 33.33
        balances = self.calculator.calculate(group)
        self.assertEqual(Money(6666), balances[a])
        self.assertEqual(Money(-3333), balances[b])
        self.assertEqual(Money(-3333), balances[c])
        self.assertTrue(total_of(balances).is_zero())

    def test_group_with_no_bills_has_all_zero_balances(self):
        balances = self.calculator.calculate(group_with("A", "B"))
        for balance in balances.values():
            self.assertTrue(balance.is_zero())


if __name__ == "__main__":
    unittest.main()
