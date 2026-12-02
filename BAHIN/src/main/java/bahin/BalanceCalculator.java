package bahin;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Works out each member's NET balance:
 *
 *   balance = what they paid - their fair shares + payments they made - payments they received
 *
 * Positive = the group owes this member. Negative = this member owes the group.
 * Because every peso paid is also somebody's share, all balances add up to zero.
 */
public class BalanceCalculator {

    public Map<Member, Money> calculate(Group group) {
        Map<Member, Money> balances = new LinkedHashMap<>();
        for (Member member : group.getMembers()) {
            balances.put(member, Money.ZERO);
        }
        for (Bill bill : group.getBills()) {
            add(balances, bill.getPayer(), bill.getAmount());
            for (Map.Entry<Member, Money> share : bill.calculateShares().entrySet()) {
                add(balances, share.getKey(), share.getValue().negate());
            }
        }
        for (Payment payment : group.getPayments()) {
            add(balances, payment.getFrom(), payment.getAmount());
            add(balances, payment.getTo(), payment.getAmount().negate());
        }
        return balances;
    }

    private void add(Map<Member, Money> balances, Member member, Money amount) {
        balances.put(member, balances.get(member).plus(amount));
    }
}
