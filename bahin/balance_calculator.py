"""BalanceCalculator: works out who is owed and who owes."""

from bahin.money import Money


class BalanceCalculator:
    """Works out each member's NET balance:

        balance = what they paid - their fair shares
                  + payments they made - payments they received

    Positive = the group owes this member. Negative = this member owes the group.
    Because every peso paid is also somebody's share, all balances add up to zero.
    """

    def calculate(self, group):
        balances = {member: Money.ZERO for member in group.members}
        for bill in group.bills:
            balances[bill.payer] += bill.amount
            for member, share in bill.calculate_shares().items():
                balances[member] -= share
        for payment in group.payments:
            balances[payment.sender] += payment.amount
            balances[payment.receiver] -= payment.amount
        return balances
