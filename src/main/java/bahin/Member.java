package bahin;

/**
 * One person in the group (a housemate, family member or friend).
 *
 * OOP concept: Classes and objects + Encapsulation. The name is private and can
 * only change through setName, which refuses blank names.
 */
public final class Member {

    private final int id;
    private String name;

    public Member(int id, String name) {
        this.id = id;
        setName(name);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("A member's name cannot be blank.");
        }
        if (name.trim().length() > 40) {
            throw new ValidationException("A member's name can have at most 40 characters.");
        }
        this.name = name.trim();
    }

    /** Two Member objects are the same person when their ids match. */
    @Override
    public boolean equals(Object other) {
        return other instanceof Member && ((Member) other).id == id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return name;
    }
}
