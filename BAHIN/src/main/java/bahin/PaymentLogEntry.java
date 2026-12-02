package bahin;

import java.time.LocalDateTime;

/** Log event: a simulated payment was recorded. Inherits from LogEntry. */
public class PaymentLogEntry extends LogEntry {

    private final Payment payment;

    public PaymentLogEntry(LocalDateTime timestamp, Payment payment) {
        super(timestamp, payment.getFrom());
        this.payment = payment;
    }

    @Override
    public String describe() {
        return payment.getFrom().getName() + " paid " + payment.getTo().getName() + " "
                + payment.getAmount() + " via " + payment.getMethod() + " (simulated)";
    }
}
