package bahin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class EqualSplitRuleTest {

    private final Member a = new Member(1, "A");
    private final Member b = new Member(2, "B");
    private final Member c = new Member(3, "C");

    @Test
    void onlyIncludedMembersGetAShare() {
        Map<Member, Money> shares = new EqualSplitRule().split(Money.parse("100"), List.of(a, b));
        assertEquals(2, shares.size());
        assertEquals(Money.parse("50"), shares.get(a));
        assertEquals(Money.parse("50"), shares.get(b));
        assertFalse(shares.containsKey(c));   // C was excluded
    }

    @Test
    void roundingLeftoverCentavoGoesToTheFirstMember() {
        Map<Member, Money> shares = new EqualSplitRule().split(Money.parse("100"), List.of(a, b, c));
        assertEquals(Money.ofCentavos(3334), shares.get(a));
        assertEquals(Money.ofCentavos(3333), shares.get(b));
        assertEquals(Money.ofCentavos(3333), shares.get(c));
    }

    @Test
    void rejectsEmptyMemberListAndDuplicates() {
        EqualSplitRule rule = new EqualSplitRule();
        assertThrows(ValidationException.class, () -> rule.split(Money.parse("100"), List.of()));
        assertThrows(ValidationException.class, () -> rule.split(Money.parse("100"), List.of(a, a)));
    }
}
