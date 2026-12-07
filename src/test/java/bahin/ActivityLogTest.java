package bahin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class ActivityLogTest {

    private final Member lijin = new Member(1, "Lijin Rubyjane");
    private final Member miko = new Member(2, "Miko Santos");

    @Test
    void differentEntryTypesDescribeThemselvesDifferently() {
        Bill bill = new Bill("VECO electricity", "Electricity", lijin, Money.parse("3000"),
                LocalDate.of(2026, 11, 3), List.of(lijin, miko), new EqualSplitRule());
        Payment payment = new Payment(miko, lijin, Money.parse("369.51"), "GCash", LocalDate.of(2026, 11, 20));

        LogEntry first = new BillLogEntry(LocalDateTime.of(2026, 11, 3, 9, 0), bill);       // typed as the parent
        LogEntry second = new PaymentLogEntry(LocalDateTime.of(2026, 11, 20, 18, 30), payment);

        assertEquals("Lijin Rubyjane logged VECO electricity - \u20B13,000.00", first.describe());
        assertTrue(second.describe().startsWith("Miko Santos paid Lijin Rubyjane \u20B1369.51 via GCash"));
    }

    @Test
    void newestEntryComesFirst() {
        Bill bill = new Bill("Water", "Water", lijin, Money.parse("680"),
                LocalDate.of(2026, 11, 3), List.of(lijin, miko), new EqualSplitRule());
        Payment payment = new Payment(miko, lijin, Money.parse("340"), "GCash", LocalDate.of(2026, 11, 4));
        ActivityLog log = new ActivityLog();
        log.add(new BillLogEntry(LocalDateTime.of(2026, 11, 3, 9, 0), bill));
        log.add(new PaymentLogEntry(LocalDateTime.of(2026, 11, 4, 9, 0), payment));

        List<String> lines = log.describeNewestFirst();
        assertEquals(2, lines.size());
        assertTrue(lines.get(0).contains("Miko Santos paid"));
        assertTrue(lines.get(1).contains("logged Water"));
    }

    @Test
    void nullEntriesAreRejected() {
        assertThrows(ValidationException.class, () -> new ActivityLog().add(null));
    }
}
