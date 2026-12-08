import unittest

from bahin.errors import ValidationError
from bahin.member import Member
from bahin.money import Money
from bahin.split_rule import EqualSplitRule, SplitRule


class EqualSplitRuleTest(unittest.TestCase):

    def setUp(self):
        self.a = Member(1, "A")
        self.b = Member(2, "B")
        self.c = Member(3, "C")

    def test_only_included_members_get_a_share(self):
        shares = EqualSplitRule().split(Money.parse("100"), [self.a, self.b])
        self.assertEqual(2, len(shares))
        self.assertEqual(Money.parse("50"), shares[self.a])
        self.assertEqual(Money.parse("50"), shares[self.b])
        self.assertNotIn(self.c, shares)  # C was excluded

    def test_rounding_leftover_centavo_goes_to_the_first_member(self):
        shares = EqualSplitRule().split(Money.parse("100"), [self.a, self.b, self.c])
        self.assertEqual(Money(3334), shares[self.a])
        self.assertEqual(Money(3333), shares[self.b])
        self.assertEqual(Money(3333), shares[self.c])

    def test_rejects_empty_member_list_and_duplicates(self):
        rule = EqualSplitRule()
        with self.assertRaises(ValidationError):
            rule.split(Money.parse("100"), [])
        with self.assertRaises(ValidationError):
            rule.split(Money.parse("100"), [self.a, self.a])

    def test_split_rule_itself_cannot_be_created(self):
        with self.assertRaises(TypeError):
            SplitRule()  # abstract: it only says WHAT a rule must do


if __name__ == "__main__":
    unittest.main()
