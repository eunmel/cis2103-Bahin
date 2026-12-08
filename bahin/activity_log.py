"""ActivityLog: the history of events."""

from bahin.errors import ValidationError
from bahin.log_entry import LogEntry


class ActivityLog:
    """Keeps the history of events.

    It stores LogEntry objects of mixed kinds in one list and treats them all
    the same way (polymorphism).
    """

    def __init__(self):
        self._entries = []

    def add(self, entry):
        if not isinstance(entry, LogEntry):
            raise ValidationError("Only log entries can be added to the activity log.")
        self._entries.append(entry)

    def __len__(self):
        return len(self._entries)

    @property
    def entries(self):
        return tuple(self._entries)

    def describe_newest_first(self):
        """Lines ready to print, newest event first."""
        # entry is treated as a LogEntry; Python runs the subclass's describe().
        return [entry.format() for entry in reversed(self._entries)]
