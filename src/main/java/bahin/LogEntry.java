package bahin;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Parent class for every kind of activity-log event.
 *
 * OOP concepts: Abstraction (abstract class with an abstract describe method),
 * Inheritance (BillLogEntry and PaymentLogEntry extend it and reuse the
 * timestamp and actor) and Polymorphism (format calls describe, and each
 * subclass answers differently).
 */
public abstract class LogEntry {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final LocalDateTime timestamp;
    private final Member actor;

    protected LogEntry(LocalDateTime timestamp, Member actor) {
        if (timestamp == null || actor == null) {
            throw new ValidationException("A log entry needs a time and a member.");
        }
        this.timestamp = timestamp;
        this.actor = actor;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public Member getActor() {
        return actor;
    }

    /** Each subclass writes its own sentence about what happened. */
    public abstract String describe();

    /** The line shown to the user: time + the subclass's sentence. */
    public String format() {
        return timestamp.format(STAMP) + "  " + describe();
    }
}
