"""The one custom error type used for bad input."""


class ValidationError(ValueError):
    """Raised when someone gives Bahin bad data, such as a blank name or a negative amount.

    The console menu catches it and shows the message instead of crashing.
    """
