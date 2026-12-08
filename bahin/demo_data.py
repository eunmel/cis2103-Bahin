"""Demo data, so the app can be shown without typing everything in."""

import datetime

from bahin.bill import Bill
from bahin.group import Group
from bahin.money import Money
from bahin.split_rule import EqualSplitRule


def create_sunrise_boarding_house():
    """Builds a small demo group. This is only example data (no calculation depends on it).

    It is chosen so the numbers are easy to check by hand:

      Electricity P900 paid by Lijin, split 3 ways      -> P300 each
      Groceries   P600 paid by Ate Bing, split 3 ways   -> P200 each
      Water       P200 paid by Karl, split Ate + Karl   -> P100 each (Lijin is NOT included)

      Lijin  paid 900, share 500 -> is owed P400
      Ate    paid 600, share 600 -> settled up (zero balance)
      Karl   paid 200, share 600 -> owes P400
    """
    group = Group("Sunrise Boarding House")
    lijin = group.add_member("Lijin")
    ate = group.add_member("Ate Bing")
    karl = group.add_member("Karl")
    equal = EqualSplitRule()

    group.add_bill(Bill("VECO electricity", "Electricity", lijin, Money.parse("900"),
                        datetime.date(2026, 11, 3), group.members, equal))
    group.add_bill(Bill("Groceries", "Groceries", ate, Money.parse("600"),
                        datetime.date(2026, 11, 5), group.members, equal))
    group.add_bill(Bill("Water", "Water", karl, Money.parse("200"),
                        datetime.date(2026, 11, 8), [ate, karl], equal))
    return group
