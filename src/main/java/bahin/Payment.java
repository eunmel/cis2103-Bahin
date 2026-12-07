package bahin;

import java.time.LocalDate;

/**
 * A recorded, SIMULATED payment from one member to another. Bahin never moves
 * real money; this only records that the members say a payment happened.
 */
public class Payment {

    private final Member from;
    private final Member to;
    private final Money amount;
    private final String method;
    private final LocalDate date;

    public Payment(Member from, Member to, Money amount, String method, LocalDate date) {
        if (from == null || to == null) {
            throw new ValidationException("A payment needs a sender and a receiver.");
        }
        if (from.equals(to)) {
            throw new ValidationException("A member cannot pay themselves.");
        }
        if (amount == null || !amount.isPositive()) {
            throw new ValidationException("A payment amount must be greater than zero.");
        }
        if (method == null || method.trim().isEmpty()) {
            throw new ValidationException("A payment needs a method label, such as GCash.");
        }
        if (date == null) {
            throw new ValidationException("A payment needs a date.");
        }
        this.from = from;
        this.to = to;
        this.amount = amount;
        this.method = method.trim();
        this.date = date;
    }

    public Member getFrom() {
        return from;
    }

    public Member getTo() {
        return to;
    }

    public Money getAmount() {
        return amount;
    }

    public String getMethod() {
        return method;
    }

    public LocalDate getDate() {
        return date;
    }
}
