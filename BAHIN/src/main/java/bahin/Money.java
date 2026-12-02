package bahin;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * An exact amount of pesos, stored as whole centavos in a long.
 *
 * Why not double? Doubles cannot store 0.10 exactly, so money math drifts.
 * Whole centavos are exact. Money is immutable: every operation returns a
 * NEW Money and never changes the old one.
 *
 * OOP concept: Encapsulation (private final field, controlled access).
 */
public final class Money implements Comparable<Money> {

    public static final Money ZERO = new Money(0);
    private static final String PESO_SIGN = "\u20B1";

    private final long centavos;

    private Money(long centavos) {
        this.centavos = centavos;
    }

    public static Money ofCentavos(long centavos) {
        return new Money(centavos);
    }

    /** Turns text such as "1,299.00" or "P1299.5" into Money. Rejects bad input. */
    public static Money parse(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new ValidationException("Amount is required.");
        }
        String cleaned = text.replace(PESO_SIGN, "").replace(",", "").trim();
        BigDecimal value;
        try {
            value = new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            throw new ValidationException("'" + text.trim() + "' is not a valid amount.");
        }
        try {
            // BigDecimal is used only here, to read the typed text safely.
            return new Money(value.movePointRight(2).longValueExact());
        } catch (ArithmeticException e) {
            throw new ValidationException("Amount must have at most 2 decimal places and be a reasonable size.");
        }
    }

    public Money plus(Money other) {
        return new Money(centavos + other.centavos);
    }

    public Money minus(Money other) {
        return new Money(centavos - other.centavos);
    }

    public Money negate() {
        return new Money(-centavos);
    }

    public boolean isZero() {
        return centavos == 0;
    }

    public boolean isPositive() {
        return centavos > 0;
    }

    public boolean isNegative() {
        return centavos < 0;
    }

    public long getCentavos() {
        return centavos;
    }

    /**
     * Splits this amount into 'parts' shares that ALWAYS add back to the exact
     * total. Leftover centavos go one each to the first shares.
     * Example: 100.00 split 3 ways gives 33.34, 33.33, 33.33.
     */
    public List<Money> splitEvenly(int parts) {
        if (parts <= 0) {
            throw new ValidationException("Cannot split an amount among " + parts + " people.");
        }
        long sign = centavos < 0 ? -1 : 1;
        long absolute = Math.abs(centavos);
        long base = absolute / parts;
        long leftover = absolute % parts;
        List<Money> shares = new ArrayList<>();
        for (int i = 0; i < parts; i++) {
            long share = base + (i < leftover ? 1 : 0);
            shares.add(new Money(sign * share));
        }
        return shares;
    }

    @Override
    public int compareTo(Money other) {
        return Long.compare(centavos, other.centavos);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Money && ((Money) other).centavos == centavos;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(centavos);
    }

    @Override
    public String toString() {
        long absolute = Math.abs(centavos);
        String sign = centavos < 0 ? "-" : "";
        return sign + PESO_SIGN + String.format(Locale.US, "%,d.%02d", absolute / 100, absolute % 100);
    }
}
