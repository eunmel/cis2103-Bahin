package bahin;

import java.time.LocalDateTime;

/** Log event: someone added a shared bill. Inherits from LogEntry. */
public class BillLogEntry extends LogEntry {

    private final Bill bill;

    public BillLogEntry(LocalDateTime timestamp, Bill bill) {
        super(timestamp, bill.getPayer());
        this.bill = bill;
    }

    @Override
    public String describe() {
        return getActor().getName() + " logged " + bill.getDescription() + " - " + bill.getAmount();
    }
}
