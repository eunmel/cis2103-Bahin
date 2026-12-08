"""Member: one person in the group."""

from bahin.errors import ValidationError


class Member:
    """One person in the group (a housemate, family member or friend).

    OOP concepts: Classes and objects + Encapsulation. The name is stored in a
    private attribute (_name) and can only change through the 'name' setter,
    which refuses blank names.
    """

    MAX_NAME_LENGTH = 40

    def __init__(self, member_id, name):
        self._id = member_id
        self.name = name  # goes through the setter below, so it is validated

    @property
    def id(self):
        return self._id

    @property
    def name(self):
        return self._name

    @name.setter
    def name(self, value):
        if not isinstance(value, str) or not value.strip():
            raise ValidationError("A member's name cannot be blank.")
        if len(value.strip()) > self.MAX_NAME_LENGTH:
            raise ValidationError(f"A member's name can have at most {self.MAX_NAME_LENGTH} characters.")
        self._name = value.strip()

    def __eq__(self, other):
        """Two Member objects are the same person when their ids match."""
        if not isinstance(other, Member):
            return NotImplemented
        return self._id == other._id

    def __hash__(self):
        return hash(self._id)

    def __str__(self):
        return self._name

    def __repr__(self):
        return f"Member({self._id}, {self._name!r})"
