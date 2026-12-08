import datetime
import unittest

from bahin.balance_calculator import BalanceCalculator
from bahin.bill import Bill
from bahin.errors import ValidationError
from bahin.group import Group
from bahin.member import Member
from bahin.money import Money
from bahin.settlement_planner import SettlementPlanner
from bahin.split_rule import EqualSplitRule


class SettlementPlannerTest(unittest.TestCase):

    def setUp(self):
        self.planner = SettlementPlanner()

    def test_sample_balances_need_two_payments(self):
        """Sample balances from the Bahin Settle Up mockup (used here only as test input)."""
        ate = Member(1, "Ate Bing")
        karl = Member(2, "Karl Reyes")
        jessa = Member(3, "Jessa Lim")
        miko = Member(4, "Miko Santos")
        lijin = Member(5, "Lijin Rubyjane")
        balances = {
            ate: Money.parse("29.79"),
            karl: Money.ZERO,
            jessa: Money.parse("-861.68"),
            miko: Money.parse("-29.79"),
            lijin: Money.parse("861.68"),
        }

        payments = self.planner.suggest(balances)

        self.assertEqual(2, len(payments))
        self.assertEqual(jessa, payments[0].sender)
        self.assertEqual(lijin, payments[0].receiver)
        self.assertEqual(Money.parse("861.68"), payments[0].amount)
        self.assertEqual(miko, payments[1].sender)
        self.assertEqual(ate, payments[1].receiver)
        self.assertEqual(Money.parse("29.79"), payments[1].amount)

    def test_no_suggestions_when_everyone_is_at_zero(self):
        balances = {Member(1, "A"): Money.ZERO, Member(2, "B"): Money.ZERO}
        self.assertEqual([], self.planner.suggest(balances))

    def test_balances_that_do_not_add_to_zero_are_rejected(self):
        balances = {Member(1, "A"): Money.parse("100"), Member(2, "B"): Money.parse("-50")}
        with self.assertRaises(ValidationError):
            self.planner.suggest(balances)

    def test_after_all_suggested_payments_every_balance_is_zero(self):
        """The key test: apply every suggested payment and check everyone ends at exactly zero."""
        group = Group("Test House")
        for name in ["A", "B", "C", "D", "E"]:
            group.add_member(name)
        m = group.members
        day = datetime.date(2026, 11, 1)
        rule = EqualSplitRule()
        group.add_bill(Bill("b1", "c", m[0], Money.parse("1234.57"), day, m, rule))
        group.add_bill(Bill("b2", "c", m[1], Money.parse("99.99"), day, [m[0], m[1], m[2]], rule))
        group.add_bill(Bill("b3", "c", m[2], Money.parse("3000"), day, [m[1], m[3], m[4]], rule))
        group.add_bill(Bill("b4", "c", m[4], Money.parse("0.01"), day, m, rule))  # one centavo among five
        group.add_bill(Bill("b5", "c", m[3], Money.parse("680"), day, [m[0], m[2], m[3]], rule))

        calculator = BalanceCalculator()
        suggestions = self.planner.suggest(calculator.calculate(group))
        self.assertTrue(len(suggestions) <= len(m) - 1)  # greedy never needs more than n-1 payments

        for payment in suggestions:
            group.record_payment(payment)
        for balance in calculator.calculate(group).values():
            self.assertTrue(balance.is_zero())


if __name__ == "__main__":
    unittest.main()
