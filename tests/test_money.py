import unittest

from bahin.errors import ValidationError
from bahin.money import Money

PESO = "\u20b1"


class MoneyTest(unittest.TestCase):

    def test_parse_accepts_peso_sign_and_commas(self):
        self.assertEqual(Money(129900), Money.parse(PESO + "1,299.00"))
        self.assertEqual(Money(150), Money.parse("1.5"))
        self.assertEqual(Money(300000), Money.parse("3000"))
        self.assertEqual(Money(-500), Money.parse("-5"))

    def test_parse_rejects_bad_input(self):
        for bad in ["abc", "", "   ", None, "1.234", "12.5.1", "1e3", "99999999999999"]:
            with self.subTest(bad=bad):
                with self.assertRaises(ValidationError):
                    Money.parse(bad)

    def test_str_shows_peso_sign_commas_and_centavos(self):
        self.assertEqual(PESO + "861.68", str(Money(86168)))
        self.assertEqual(PESO + "1,234,567.89", str(Money(123456789)))
        self.assertEqual(PESO + "0.00", str(Money.ZERO))
        self.assertEqual("-" + PESO + "29.79", str(Money(-2979)))

    def test_plus_minus_and_negate_work(self):
        a = Money.parse("10.25")
        b = Money.parse("0.75")
        self.assertEqual(Money.parse("11"), a + b)
        self.assertEqual(Money.parse("9.50"), a - b)
        self.assertEqual(Money.parse("-10.25"), -a)
        self.assertTrue((a - a).is_zero())

    def test_comparison_works(self):
        self.assertTrue(Money(100) < Money(200))
        self.assertTrue(Money(200) > Money(100))
        self.assertTrue(Money(100) <= Money(100))

    def test_money_cannot_be_changed_after_creation(self):
        money = Money(500)
        with self.assertRaises(AttributeError):
            money.centavos = 1

    def test_money_must_be_made_from_whole_centavos(self):
        with self.assertRaises(ValidationError):
            Money(1.5)

    def test_split_hundred_three_ways_gives_leftover_to_first_share(self):
        shares = Money.parse("100").split_evenly(3)
        self.assertEqual([Money(3334), Money(3333), Money(3333)], shares)

    def test_split_shares_always_add_up_to_the_total(self):
        for centavos in range(1, 501):
            for parts in range(1, 8):
                total = Money.ZERO
                for share in Money(centavos).split_evenly(parts):
                    total += share
                self.assertEqual(Money(centavos), total)

    def test_split_rejects_zero_parts(self):
        with self.assertRaises(ValidationError):
            Money.parse("10").split_evenly(0)


if __name__ == "__main__":
    unittest.main()
