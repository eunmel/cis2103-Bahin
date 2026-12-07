package bahin;

import java.util.List;
import java.util.Map;

/**
 * Abstraction: says WHAT a split rule must do (turn a total into one share per
 * member) without saying HOW. A Bill only knows this interface, so a new rule
 * (for example, split by days present) can be added later without changing Bill.
 */
public interface SplitRule {

    /** Returns each member's share. The shares must add up exactly to the total. */
    Map<Member, Money> split(Money total, List<Member> members);

    /** A short name to show the user, such as "Equal split". */
    String getName();
}
