package bahin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SettlementPlannerTest {

    private final SettlementPlanner planner = new SettlementPlanner();

    /** The net balances shown on the Bahin Settle Up mockup. */
    @Test
    void mockupBalancesNeedTwoPayments() {
        Member ate = new Member(1, "Ate Bing");
        Member karl = new Member(2, "Karl Reyes");
        Member jessa = new Member(3, "Jessa Lim");
        Member miko = new Member(4, "Miko Santos");
        Member lijin = new Member(5, "Lijin Rubyjane");
        Map<Member, Money> balances = new LinkedHashMap<>();
        balances.put(ate, Money.parse("29.79"));
        balances.put(karl, Money.ZERO);
        balances.put(jessa, Money.parse("-861.68"));
        balances.put(miko, Money.parse("-29.79"));
        balances.put(lijin, Money.parse("861.68"));

        List<Payment> payments = planner.suggest(balances);

        assertEquals(2, payments.size());
        assertEquals(jessa, payments.get(0).getFrom());
        assertEquals(lijin, payments.get(0).getTo());
        assertEquals(Money.parse("861.68"), payments.get(0).getAmount());
        assertEquals(miko, payments.get(1).getFrom());
        assertEquals(ate, payments.get(1).getTo());
        assertEquals(Money.parse("29.79"), payments.get(1).getAmount());
    }

    @Test
    void noSuggestionsWhenEveryoneIsAtZero() {
        Map<Member, Money> balances = new LinkedHashMap<>();
        balances.put(new Member(1, "A"), Money.ZERO);
        balances.put(new Member(2, "B"), Money.ZERO);
        assertTrue(planner.suggest(balances).isEmpty());
    }

    @Test
    void balancesThatDoNotAddToZeroAreRejected() {
        Map<Member, Money> balances = new LinkedHashMap<>();
        balances.put(new Member(1, "A"), Money.parse("100"));
        balances.put(new Member(2, "B"), Money.parse("-50"));
        assertThrows(ValidationException.class, () -> planner.suggest(balances));
    }

    /** The key test: apply every suggested payment and check that everyone ends at exactly zero. */
    @Test
    void afterAllSuggestedPaymentsEveryBalanceIsZero() {
        Group group = new Group("Test House");
        for (String name : new String[] {"A", "B", "C", "D", "E"}) {
            group.addMember(name);
        }
        List<Member> m = group.getMembers();
        LocalDate date = LocalDate.of(2026, 11, 1);
        SplitRule rule = new EqualSplitRule();
        group.addBill(new Bill("b1", "c", m.get(0), Money.parse("1234.57"), date, m, rule));
        group.addBill(new Bill("b2", "c", m.get(1), Money.parse("99.99"), date, List.of(m.get(0), m.get(1), m.get(2)), rule));
        group.addBill(new Bill("b3", "c", m.get(2), Money.parse("3000"), date, List.of(m.get(1), m.get(3), m.get(4)), rule));
        group.addBill(new Bill("b4", "c", m.get(4), Money.parse("0.01"), date, m, rule));   // one centavo among five
        group.addBill(new Bill("b5", "c", m.get(3), Money.parse("680"), date, List.of(m.get(0), m.get(2), m.get(3)), rule));

        BalanceCalculator calculator = new BalanceCalculator();
        List<Payment> suggestions = planner.suggest(calculator.calculate(group));
        assertTrue(suggestions.size() <= m.size() - 1);   // greedy never needs more than n-1 payments

        for (Payment payment : suggestions) {
            group.recordPayment(payment);
        }
        for (Money balance : calculator.calculate(group).values()) {
            assertTrue(balance.isZero());
        }
    }
}
