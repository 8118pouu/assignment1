/**
 * One locker in the gym. A locker knows only about itself: its own
 * number, size and (if any) the student who currently owns it.
 *
 * It does NOT know how to search for "the best locker for a bag" -
 * that is a question about the whole room, so it belongs to
 * LockerRoom, not here (again: single responsibility).
 */
public class Locker {

    private int number;
    private int size;
    private Student owner; // null means the locker is free

    /**
     * @throws IllegalArgumentException if number < 1 or size is not in 1..100
     */
    public Locker(int number, int size) {
        if (number < 1) {
            throw new IllegalArgumentException("a locker number must be positive");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("a locker size must be 1-100");
        }
        this.number = number;
        this.size = size;
        this.owner = null;
    }

    public boolean isFree() {
        return owner == null;
    }

    /**
     * Puts a student's bag into this locker.
     * @throws IllegalStateException if the locker is already occupied
     * @throws IllegalArgumentException if the bag does not fit
     */
    public void put(Student student) {
        if (!isFree()) {
            throw new IllegalStateException("locker " + number + " is occupied");
        }
        if (student.getBagSize() > size) {
            throw new IllegalArgumentException("the bag does not fit in locker " + number);
        }
        owner = student;
    }

    /**
     * Takes the bag out and frees the locker.
     * @return the student who owned the locker
     * @throws IllegalStateException if the locker was already free
     */
    public Student take() {
        if (isFree()) {
            throw new IllegalStateException("locker " + number + " is already free");
        }
        Student former = owner;
        owner = null;
        return former;
    }

    /**
     * How many liters are left unused. For a free locker that is the
     * whole size; for an occupied one it is size minus the bag.
     */
    public int getEmptySpace() {
        if (isFree()) {
            return size;
        }
        return size - owner.getBagSize();
    }

    public int getNumber() {
        return number;
    }

    public int getSize() {
        return size;
    }

    public Student getOwner() {
        return owner;
    }

    /**
     * Text used for the simple "status" listing, e.g.
     * "Locker 2 (20 l): free" or "Locker 4 (30 l): Dias, bag 25 l".
     * The longer "report" line (with "empty X l") is built separately
     * in LockerRoom, because it needs an extra number this toString
     * does not show.
     */
    @Override
    public String toString() {
        if (isFree()) {
            return "Locker " + number + " (" + size + " l): free";
        }
        return "Locker " + number + " (" + size + " l): "
                + owner.getName() + ", bag " + owner.getBagSize() + " l";
    }
}
