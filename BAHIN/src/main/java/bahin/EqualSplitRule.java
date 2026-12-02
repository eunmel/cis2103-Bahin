package bahin;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Splits a total equally among ONLY the members passed in. A member who is not
 * in the list gets no share at all.
 *
 * OOP concept: Polymorphism (implements SplitRule) and Abstraction.
 */
public class EqualSplitRule implements SplitRule {

    @Override
    public Map<Member, Money> split(Money total, List<Member> members) {
        if (total == null) {
            throw new ValidationException("A total amount is required.");
        }
        if (members == null || members.isEmpty()) {
            throw new ValidationException("A bill needs at least one member to split with.");
        }
        List<Money> shares = total.splitEvenly(members.size());
        Map<Member, Money> result = new LinkedHashMap<>();
        for (int i = 0; i < members.size(); i++) {
            if (result.put(members.get(i), shares.get(i)) != null) {
                throw new ValidationException(members.get(i) + " is listed twice in the split.");
            }
        }
        return result;
    }

    @Override
    public String getName() {
        return "Equal split";
    }
}
