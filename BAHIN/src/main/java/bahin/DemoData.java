package bahin;

import java.time.LocalDate;
import java.util.List;

/**
 * Builds the "Sunrise Boarding House" demo group so the app can be shown without
 * typing everything in. The member names, payers, bill names and amounts come
 * from the Bahin mockup (total P8,409.00). The dates and who is included in each
 * bill are OUR demo choices (the mockup does not show them), and every bill uses
 * equal split. So the fair shares will not match the mockup's; they will get
 * closer once days-present splitting exists.
 */
public final class DemoData {

    private DemoData() {
    }

    public static Group createSunriseBoardingHouse() {
        Group group = new Group("Sunrise Boarding House");
        Member lijin = group.addMember("Lijin Rubyjane");
        Member ate = group.addMember("Ate Bing");
        Member karl = group.addMember("Karl Reyes");
        Member jessa = group.addMember("Jessa Lim");
        Member miko = group.addMember("Miko Santos");

        List<Member> everyone = group.getMembers();
        List<Member> withoutKarl = List.of(lijin, ate, jessa, miko);
        SplitRule equal = new EqualSplitRule();

        group.addBill(new Bill("VECO electricity", "Electricity", lijin, Money.parse("3000"),
                LocalDate.of(2026, 11, 3), everyone, equal));
        group.addBill(new Bill("Market run", "Groceries", ate, Money.parse("1860"),
                LocalDate.of(2026, 11, 5), everyone, equal));
        group.addBill(new Bill("Fiber internet", "Internet", miko, Money.parse("1299"),
                LocalDate.of(2026, 11, 8), everyone, equal));
        group.addBill(new Bill("Rice sack", "Rice", lijin, Money.parse("1150"),
                LocalDate.of(2026, 11, 10), withoutKarl, equal));
        group.addBill(new Bill("MCWD water", "Water", jessa, Money.parse("680"),
                LocalDate.of(2026, 11, 12), everyone, equal));
        group.addBill(new Bill("LPG gas", "Gas", karl, Money.parse("420"),
                LocalDate.of(2026, 11, 15), everyone, equal));
        return group;
    }
}
