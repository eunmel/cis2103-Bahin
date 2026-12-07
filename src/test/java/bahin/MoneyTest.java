package bahin;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class MoneyTest {

    private static final String PESO = "\u20B1";

    @Test
    void parseAcceptsPesoSignAndCommas() {
        assertEquals(Money.ofCentavos(129900), Money.parse(PESO + "1,299.00"));
        assertEquals(Money.ofCentavos(150), Money.parse("1.5"));
        assertEquals(Money.ofCentavos(300000), Money.parse("3000"));
    }

    @Test
    void parseRejectsBadInput() {
        assertThrows(ValidationException.class, () -> Money.parse("abc"));
        assertThrows(ValidationException.class, () -> Money.parse(""));
        assertThrows(ValidationException.class, () -> Money.parse(null));
        assertThrows(ValidationException.class, () -> Money.parse("1.234"));   // fractions of a centavo
    }

    @Test
    void toStringShowsPesoSignCommasAndCentavos() {
        assertEquals(PESO + "861.68", Money.ofCentavos(86168).toString());
        assertEquals(PESO + "1,234,567.89", Money.ofCentavos(123456789).toString());
        assertEquals(PESO + "0.00", Money.ZERO.toString());
        assertEquals("-" + PESO + "29.79", Money.ofCentavos(-2979).toString());
    }

    @Test
    void plusMinusAndNegateWork() {
        Money a = Money.parse("10.25");
        Money b = Money.parse("0.75");
        assertEquals(Money.parse("11"), a.plus(b));
        assertEquals(Money.parse("9.50"), a.minus(b));
        assertEquals(Money.parse("-10.25"), a.negate());
        assertTrue(a.minus(a).isZero());
    }

    @Test
    void splitHundredThreeWaysGivesLeftoverToFirstShare() {
        List<Money> shares = Money.parse("100").splitEvenly(3);
        assertEquals(Money.ofCentavos(3334), shares.get(0));
        assertEquals(Money.ofCentavos(3333), shares.get(1));
        assertEquals(Money.ofCentavos(3333), shares.get(2));
    }

    @Test
    void splitSharesAlwaysAddUpToTheTotal() {
        for (long centavos = 1; centavos <= 500; centavos++) {
            for (int parts = 1; parts <= 7; parts++) {
                Money sum = Money.ZERO;
                for (Money share : Money.ofCentavos(centavos).splitEvenly(parts)) {
                    sum = sum.plus(share);
                }
                assertEquals(Money.ofCentavos(centavos), sum);
            }
        }
    }

    @Test
    void splitRejectsZeroParts() {
        assertThrows(ValidationException.class, () -> Money.parse("10").splitEvenly(0));
    }
}
