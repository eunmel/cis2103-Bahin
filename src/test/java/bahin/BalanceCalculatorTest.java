package bahin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BalanceCalculatorTest {

    private final BalanceCalculator calculator = new BalanceCalculator();
    private final LocalDate date = LocalDate.of(2026, 11, 1);

    private Group groupWith(String... names) {
        Group group = new Group("Test House");
        for (String name : names) {
            group.addMember(name);
        }
        return group;
    }

    private Bill bill(Member payer, String amount, List<Member> included) {
        return new Bill("Test bill", "Test", payer, Money.parse(amount), date, included, new EqualSplitRule());
    }

    private Money sum(Map<Member, Money> balances) {
        Money total = Money.ZERO;
        for (Money balance : balances.values()) {
            total = total.plus(balance);
        }
        return total;
    }

    @Test
    void payerIncludedInSplitIsOwedTheOthersShares() {
        Group group = groupWith("A", "B", "C");
        List<Member> m = group.getMembers();
        group.addBill(bill(m.get(0), "300", m));
        Map<Member, Money> balances = calculator.calculate(group);
        assertEquals(Money.parse("200"), balances.get(m.get(0)));
        assertEquals(Money.parse("-100"), balances.get(m.get(1)));
        assertEquals(Money.parse("-100"), balances.get(m.get(2)));
    }

    @Test
    void payerNotIncludedIsOwedTheWholeBill() {
        Group group = groupWith("A", "B", "C");
        List<Member> m = group.getMembers();
        group.addBill(bill(m.get(0), "300", List.of(m.get(1), m.get(2))));
        Map<Member, Money> balances = calculator.calculate(group);
        assertEquals(Money.parse("300"), balances.get(m.get(0)));
        assertEquals(Money.parse("-150"), balances.get(m.get(1)));
        assertEquals(Money.parse("-150"), balances.get(m.get(2)));
    }

    @Test
    void excludedMemberIsNotAffectedByTheBill() {
        Group group = groupWith("A", "B", "C", "D");
        List<Member> m = group.getMembers();
        group.addBill(bill(m.get(0), "300", List.of(m.get(0), m.get(1), m.get(2))));
        Map<Member, Money> balances = calculator.calculate(group);
        assertTrue(balances.get(m.get(3)).isZero());   // D was excluded
        assertEquals(Money.parse("200"), balances.get(m.get(0)));
    }

    @Test
    void memberWhoJoinsLaterOnlyOwesForLaterBills() {
        Group group = groupWith("A", "B");
        Member a = group.getMembers().get(0);
        Member b = group.getMembers().get(1);
        group.addBill(bill(a, "200", List.of(a, b)));        // before C joins
        Member c = group.addMember("C");
        group.addBill(bill(b, "300", group.getMembers()));   // after C joins
        Map<Member, Money> balances = calculator.calculate(group);
        assertTrue(balances.get(a).isZero());                       // +100 then -100
        assertEquals(Money.parse("100"), balances.get(b));          // -100 then +200
        assertEquals(Money.parse("-100"), balances.get(c));         // only the second bill
    }

    @Test
    void paymentBringsAMemberToZeroBalance() {
        Group group = groupWith("A", "B", "C");
        List<Member> m = group.getMembers();
        group.addBill(bill(m.get(0), "300", m));
        group.recordPayment(new Payment(m.get(1), m.get(0), Money.parse("100"), "GCash", date));
        Map<Member, Money> balances = calculator.calculate(group);
        assertTrue(balances.get(m.get(1)).isZero());                // B is settled up
        assertEquals(Money.parse("100"), balances.get(m.get(0)));
        assertEquals(Money.parse("-100"), balances.get(m.get(2)));
        assertTrue(sum(balances).isZero());
    }

    @Test
    void roundingKeepsEveryCentavoAndBalancesSumToZero() {
        Group group = groupWith("A", "B", "C");
        List<Member> m = group.getMembers();
        group.addBill(bill(m.get(0), "100", m));   // 33.34 + 33.33 + 33.33
        Map<Member, Money> balances = calculator.calculate(group);
        assertEquals(Money.ofCentavos(6666), balances.get(m.get(0)));
        assertEquals(Money.ofCentavos(-3333), balances.get(m.get(1)));
        assertEquals(Money.ofCentavos(-3333), balances.get(m.get(2)));
        assertTrue(sum(balances).isZero());
    }

    @Test
    void groupWithNoBillsHasAllZeroBalances() {
        Map<Member, Money> balances = calculator.calculate(groupWith("A", "B"));
        for (Money balance : balances.values()) {
            assertTrue(balance.isZero());
        }
    }
}
