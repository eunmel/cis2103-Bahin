package bahin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Keeps the history of events. It stores LogEntry objects of mixed kinds in one
 * list and treats them all the same way (polymorphism).
 */
public class ActivityLog {

    private final List<LogEntry> entries = new ArrayList<>();

    public void add(LogEntry entry) {
        if (entry == null) {
            throw new ValidationException("Cannot add an empty log entry.");
        }
        entries.add(entry);
    }

    public int size() {
        return entries.size();
    }

    public List<LogEntry> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    /** Lines ready to print, newest event first. */
    public List<String> describeNewestFirst() {
        List<String> lines = new ArrayList<>();
        for (int i = entries.size() - 1; i >= 0; i--) {
            LogEntry entry = entries.get(i);   // typed as the parent class
            lines.add(entry.format());         // runs the subclass's describe()
        }
        return lines;
    }
}
