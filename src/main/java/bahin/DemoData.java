package bahin;

import java.time.LocalDate;
import java.util.List;

/**
 * Builds a small demo group so the app can be shown without typing everything in.
 * This is only example data (not used by any calculation). It is chosen so the
 * numbers are easy to check by hand:
 *
 *   Electricity P900 paid by Lijin, split 3 ways      -> P300 each
 *   Groceries    P600 paid by Ate Bing, split 3 ways  -> P200 each
 *   Water        P200 paid by Karl, split Ate + Karl  -> P100 each (Lijin is NOT included)
 *
 *   Lijin  paid 900, share 500 -> is owed P400
 *   Ate    paid 600, share 600 -> settled up (zero balance)
 *   Karl   paid 200, share 600 -> owes P400
 */
public final class DemoData {

    private DemoData() {
    }

    public static Group createSunriseBoardingHouse() {
        Group group = new Group("Sunrise Boarding House");
        Member lijin = group.addMember("Lijin");
        Member ate = group.addMember("Ate Bing");
        Member karl = group.addMember("Karl");

        SplitRule equal = new EqualSplitRule();

        group.addBill(new Bill("VECO electricity", "Electricity", lijin, Money.parse("900"),
                LocalDate.of(2026, 11, 3), group.getMembers(), equal));
        group.addBill(new Bill("Groceries", "Groceries", ate, Money.parse("600"),
                LocalDate.of(2026, 11, 5), group.getMembers(), equal));
        group.addBill(new Bill("Water", "Water", karl, Money.parse("200"),
                LocalDate.of(2026, 11, 8), List.of(ate, karl), equal));
        return group;
    }
}
