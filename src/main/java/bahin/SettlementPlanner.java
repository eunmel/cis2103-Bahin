package bahin;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Suggests payments that settle everyone, using a simple greedy method:
 *
 *   1. Find the member who is owed the most (biggest creditor).
 *   2. Find the member who owes the most (biggest debtor).
 *   3. Suggest the debtor pays the creditor the smaller of the two amounts.
 *   4. Repeat until nobody owes anything.
 *
 * What this guarantees: after all suggested payments are made, every balance is
 * zero, and there are never more than (people with a balance - 1) payments.
 *
 * What this does NOT guarantee: that the number of payments is the smallest
 * possible. Finding the absolute minimum is a much harder problem. Greedy is
 * simple, fast and settles everyone correctly.
 */
public class SettlementPlanner {

    private static final String DEFAULT_METHOD = "GCash";

    /** These are only suggestions. Nothing changes until a Payment is recorded in the Group. */
    public List<Payment> suggest(Map<Member, Money> balances) {
        if (balances == null) {
            throw new ValidationException("Balances are required.");
        }
        Money total = Money.ZERO;
        for (Money balance : balances.values()) {
            total = total.plus(balance);
        }
        if (!total.isZero()) {
            throw new ValidationException("Balances must add up to zero but add up to " + total + ".");
        }

        Map<Member, Money> remaining = new LinkedHashMap<>(balances);
        List<Payment> suggestions = new ArrayList<>();
        LocalDate today = LocalDate.now();

        while (true) {
            Member creditor = findBiggestCreditor(remaining);
            Member debtor = findBiggestDebtor(remaining);
            if (creditor == null || debtor == null) {
                break;
            }
            Money credit = remaining.get(creditor);
            Money debt = remaining.get(debtor).negate();
            Money amount = credit.compareTo(debt) <= 0 ? credit : debt;

            suggestions.add(new Payment(debtor, creditor, amount, DEFAULT_METHOD, today));
            remaining.put(creditor, credit.minus(amount));
            remaining.put(debtor, remaining.get(debtor).plus(amount));
        }
        return suggestions;
    }

    private Member findBiggestCreditor(Map<Member, Money> remaining) {
        Member best = null;
        for (Map.Entry<Member, Money> entry : remaining.entrySet()) {
            if (entry.getValue().isPositive()
                    && (best == null || entry.getValue().compareTo(remaining.get(best)) > 0)) {
                best = entry.getKey();
            }
        }
        return best;
    }

    private Member findBiggestDebtor(Map<Member, Money> remaining) {
        Member best = null;
        for (Map.Entry<Member, Money> entry : remaining.entrySet()) {
            if (entry.getValue().isNegative()
                    && (best == null || entry.getValue().compareTo(remaining.get(best)) < 0)) {
                best = entry.getKey();
            }
        }
        return best;
    }
}
