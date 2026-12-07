package bahin;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * One shared expense: who paid, how much, when, what category, and which
 * members are included in the split.
 *
 * OOP concepts: Encapsulation (private final fields, validation in the
 * constructor, read-only member list) and Polymorphism (calculateShares calls
 * whatever SplitRule it was given).
 *
 * A Bill never changes after it is created. To fix a mistake you would add a
 * new bill (refunds come in Progress 2).
 */
public class Bill {

    private final String description;
    private final String category;
    private final Member payer;
    private final Money amount;
    private final LocalDate date;
    private final List<Member> includedMembers;
    private final SplitRule rule;

    public Bill(String description, String category, Member payer, Money amount,
                LocalDate date, List<Member> includedMembers, SplitRule rule) {
        if (description == null || description.trim().isEmpty()) {
            throw new ValidationException("A bill needs a description.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new ValidationException("A bill needs a category.");
        }
        if (payer == null) {
            throw new ValidationException("A bill needs a payer.");
        }
        if (amount == null || !amount.isPositive()) {
            throw new ValidationException("A bill amount must be greater than zero.");
        }
        if (date == null) {
            throw new ValidationException("A bill needs a date.");
        }
        if (includedMembers == null || includedMembers.isEmpty()) {
            throw new ValidationException("A bill must include at least one member.");
        }
        if (rule == null) {
            throw new ValidationException("A bill needs a split rule.");
        }
        List<Member> copy = new ArrayList<>(includedMembers);
        for (int i = 0; i < copy.size(); i++) {
            if (copy.get(i) == null) {
                throw new ValidationException("A bill cannot include a missing member.");
            }
            if (copy.indexOf(copy.get(i)) != i) {
                throw new ValidationException(copy.get(i) + " is included in the bill twice.");
            }
        }
        this.description = description.trim();
        this.category = category.trim();
        this.payer = payer;
        this.amount = amount;
        this.date = date;
        this.includedMembers = copy;
        this.rule = rule;
    }

    /** Each included member's share. Members who are not included are not in the result. */
    public Map<Member, Money> calculateShares() {
        return rule.split(amount, includedMembers);
    }

    public String getDescription() {
        return description;
    }

    public String getCategory() {
        return category;
    }

    public Member getPayer() {
        return payer;
    }

    public Money getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public SplitRule getRule() {
        return rule;
    }

    /** A read-only view, so other classes cannot secretly change who is in the split. */
    public List<Member> getIncludedMembers() {
        return Collections.unmodifiableList(includedMembers);
    }
}
