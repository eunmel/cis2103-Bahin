package bahin;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The household. It owns the members, bills, payments and activity log, and it
 * is the only place that adds to them, so every change is checked and logged.
 *
 * OOP concepts: Encapsulation (private lists, read-only getters, validation)
 * and Composition (a Group HAS members, bills, payments and a log).
 */
public final class Group {

    private String name;
    private final List<Member> members = new ArrayList<>();
    private final List<Bill> bills = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();
    private final ActivityLog activityLog = new ActivityLog();
    private int nextMemberId = 1;

    public Group(String name) {
        setName(name);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("A group name cannot be blank.");
        }
        this.name = name.trim();
    }

    /** Adds a member. A member added later is simply not part of older bills. */
    public Member addMember(String memberName) {
        Member member = new Member(nextMemberId, memberName);   // validates the name
        for (Member existing : members) {
            if (existing.getName().equalsIgnoreCase(member.getName())) {
                throw new ValidationException("There is already a member named " + existing.getName() + ".");
            }
        }
        members.add(member);
        nextMemberId++;
        return member;
    }

    public void addBill(Bill bill) {
        if (bill == null) {
            throw new ValidationException("A bill is required.");
        }
        requireMember(bill.getPayer());
        for (Member included : bill.getIncludedMembers()) {
            requireMember(included);
        }
        bills.add(bill);
        activityLog.add(new BillLogEntry(LocalDateTime.now(), bill));
    }

    public void recordPayment(Payment payment) {
        if (payment == null) {
            throw new ValidationException("A payment is required.");
        }
        requireMember(payment.getFrom());
        requireMember(payment.getTo());
        payments.add(payment);
        activityLog.add(new PaymentLogEntry(LocalDateTime.now(), payment));
    }

    private void requireMember(Member member) {
        if (!members.contains(member)) {
            throw new ValidationException(member.getName() + " is not a member of " + name + ".");
        }
    }

    public List<Member> getMembers() {
        return Collections.unmodifiableList(members);
    }

    public List<Bill> getBills() {
        return Collections.unmodifiableList(bills);
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }

    public ActivityLog getActivityLog() {
        return activityLog;
    }
}
