package bahin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class GroupTest {

    private final LocalDate date = LocalDate.of(2026, 11, 1);

    @Test
    void addMemberAssignsIdsAndRejectsBlankOrDuplicateNames() {
        Group group = new Group("House");
        Member a = group.addMember("  Ana ");
        Member b = group.addMember("Ben");
        assertEquals("Ana", a.getName());
        assertEquals(1, a.getId());
        assertEquals(2, b.getId());
        assertThrows(ValidationException.class, () -> group.addMember("   "));
        assertThrows(ValidationException.class, () -> group.addMember("ana"));   // same name, different case
        assertEquals(2, group.getMembers().size());
    }

    @Test
    void groupNameCannotBeBlank() {
        assertThrows(ValidationException.class, () -> new Group(" "));
    }

    @Test
    void billWithOutsiderIsRejected() {
        Group group = new Group("House");
        Member ana = group.addMember("Ana");
        Member outsider = new Member(99, "Outsider");
        Bill bill = new Bill("Desc", "Cat", ana, Money.parse("10"), date, List.of(ana, outsider), new EqualSplitRule());
        assertThrows(ValidationException.class, () -> group.addBill(bill));
        assertEquals(0, group.getBills().size());
    }

    @Test
    void paymentWithOutsiderIsRejected() {
        Group group = new Group("House");
        Member ana = group.addMember("Ana");
        Member outsider = new Member(99, "Outsider");
        Payment payment = new Payment(outsider, ana, Money.parse("10"), "GCash", date);
        assertThrows(ValidationException.class, () -> group.recordPayment(payment));
    }

    @Test
    void paymentValidationRejectsSelfPaymentAndBadAmount() {
        Member a = new Member(1, "A");
        Member b = new Member(2, "B");
        assertThrows(ValidationException.class, () -> new Payment(a, a, Money.parse("10"), "GCash", date));
        assertThrows(ValidationException.class, () -> new Payment(a, b, Money.ZERO, "GCash", date));
        assertThrows(ValidationException.class, () -> new Payment(a, b, Money.parse("10"), " ", date));
    }

    @Test
    void billsAndPaymentsAreLogged() {
        Group group = new Group("House");
        Member ana = group.addMember("Ana");
        Member ben = group.addMember("Ben");
        group.addBill(new Bill("Water", "Water", ana, Money.parse("100"), date, List.of(ana, ben), new EqualSplitRule()));
        assertEquals(1, group.getActivityLog().size());
        group.recordPayment(new Payment(ben, ana, Money.parse("50"), "GCash", date));
        assertEquals(2, group.getActivityLog().size());
    }
}
