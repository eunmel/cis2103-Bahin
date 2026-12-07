package bahin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BillTest {

    private final Member a = new Member(1, "A");
    private final Member b = new Member(2, "B");
    private final LocalDate date = LocalDate.of(2026, 11, 1);
    private final SplitRule rule = new EqualSplitRule();

    @Test
    void validBillCalculatesSharesForIncludedMembersOnly() {
        Bill bill = new Bill("Internet", "Internet", a, Money.parse("1299"), date, List.of(a, b), rule);
        Map<Member, Money> shares = bill.calculateShares();
        assertEquals(2, shares.size());
        assertEquals(Money.ofCentavos(64950), shares.get(a));
        assertEquals(Money.ofCentavos(64950), shares.get(b));
    }

    @Test
    void rejectsInvalidFields() {
        List<Member> both = List.of(a, b);
        assertThrows(ValidationException.class, () -> new Bill(" ", "Cat", a, Money.parse("10"), date, both, rule));
        assertThrows(ValidationException.class, () -> new Bill("Desc", "", a, Money.parse("10"), date, both, rule));
        assertThrows(ValidationException.class, () -> new Bill("Desc", "Cat", null, Money.parse("10"), date, both, rule));
        assertThrows(ValidationException.class, () -> new Bill("Desc", "Cat", a, Money.ZERO, date, both, rule));
        assertThrows(ValidationException.class, () -> new Bill("Desc", "Cat", a, Money.parse("-5"), date, both, rule));
        assertThrows(ValidationException.class, () -> new Bill("Desc", "Cat", a, Money.parse("10"), null, both, rule));
        assertThrows(ValidationException.class, () -> new Bill("Desc", "Cat", a, Money.parse("10"), date, List.of(), rule));
        assertThrows(ValidationException.class, () -> new Bill("Desc", "Cat", a, Money.parse("10"), date, List.of(a, a), rule));
        assertThrows(ValidationException.class, () -> new Bill("Desc", "Cat", a, Money.parse("10"), date, both, null));
    }

    @Test
    void includedMembersCannotBeChangedFromOutside() {
        List<Member> original = new ArrayList<>(List.of(a, b));
        Bill bill = new Bill("Desc", "Cat", a, Money.parse("10"), date, original, rule);
        original.remove(b);   // changing the caller's list must not change the bill
        assertEquals(2, bill.getIncludedMembers().size());
        assertThrows(UnsupportedOperationException.class, () -> bill.getIncludedMembers().add(new Member(3, "C")));
    }
}
