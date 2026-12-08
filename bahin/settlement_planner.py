"""SettlementPlanner: suggests payments that settle everyone."""

import datetime

from bahin.errors import ValidationError
from bahin.money import Money
from bahin.payment import Payment

DEFAULT_METHOD = "GCash"


class SettlementPlanner:
    """Suggests payments that settle everyone, using a simple greedy method:

      1. Find the member who is owed the most (biggest creditor).
      2. Find the member who owes the most (biggest debtor).
      3. Suggest the debtor pays the creditor the smaller of the two amounts.
      4. Repeat until nobody owes anything.

    What this guarantees: after all suggested payments are made, every balance
    is zero, and there are never more than (people with a balance - 1) payments.

    What this does NOT guarantee: that the number of payments is the smallest
    possible. Finding the absolute minimum is a much harder problem. Greedy is
    simple, fast and settles everyone correctly.
    """

    def suggest(self, balances):
        """Returns a list of Payment objects. These are only suggestions: nothing
        changes until a Payment is recorded in the Group."""
        total = Money.ZERO
        for balance in balances.values():
            total += balance
        if not total.is_zero():
            raise ValidationError(f"Balances must add up to zero but add up to {total}.")

        remaining = dict(balances)
        suggestions = []
        today = datetime.date.today()
        while True:
            creditor = self._biggest_creditor(remaining)
            debtor = self._biggest_debtor(remaining)
            if creditor is None or debtor is None:
                break
            credit = remaining[creditor]
            debt = -remaining[debtor]
            amount = credit if credit <= debt else debt
            suggestions.append(Payment(debtor, creditor, amount, DEFAULT_METHOD, today))
            remaining[creditor] = credit - amount
            remaining[debtor] = remaining[debtor] + amount
        return suggestions

    def _biggest_creditor(self, remaining):
        best = None
        for member, balance in remaining.items():
            if balance.is_positive() and (best is None or balance > remaining[best]):
                best = member
        return best

    def _biggest_debtor(self, remaining):
        best = None
        for member, balance in remaining.items():
            if balance.is_negative() and (best is None or balance < remaining[best]):
                best = member
        return best
