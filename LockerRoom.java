/**
 * All lockers of the gym. This is the only class that knows the
 * placement RULES (rule 2 and rule 3 from the assignment): which
 * locker a student gets, and that a student cannot hold two lockers
 * at once.
 *
 * No ArrayList is used (the assignment forbids collections), so we
 * use a plain array "lockers" plus a counter "count" that says how
 * many of its cells are actually filled - this is the classic
 * "array + size" pattern you use instead of a growable list.
 */
public class LockerRoom {

    private Locker[] lockers;
    private int count; // how many lockers have been added so far

    /**
     * @param capacity maximum number of lockers this room can ever hold
     */
    public LockerRoom(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        lockers = new Locker[capacity];
        count = 0;
    }

    /**
     * Adds one more locker of the given size. Lockers are numbered
     * automatically, in the order they are added: 1, 2, 3, ...
     */
    public void addLocker(int size) {
        if (count >= lockers.length) {
            throw new IllegalStateException("the locker room is full");
        }
        int number = count + 1;
        Locker locker = new Locker(number, size); // may throw -> caller prints "Error: ..."
        lockers[count] = locker;
        count++;
    }

    /**
     * Looks for the locker currently held by the student with this
     * name. Returns null if nobody with that name has a locker.
     *
     * Why search by name and not by a Student object? Because every
     * "put"/"take"/"where" command in the console only gives us a
     * name (a String), not a reference to a Student object created
     * earlier - the name is the only identity we have to compare by.
     */
    private Locker findByOwnerName(String name) {
        for (int i = 0; i < count; i++) {
            Student owner = lockers[i].getOwner();
            if (owner != null && owner.getName().equals(name)) {
                return lockers[i];
            }
        }
        return null;
    }

    /**
     * Gives the student the smallest free locker that fits the bag
     * (rule 2), unless the student already holds one (rule 3).
     *
     * @return the locker the student was assigned
     */
    public Locker put(Student student) {
        if (findByOwnerName(student.getName()) != null) {
            throw new IllegalStateException(student.getName() + " already has a locker");
        }

        // Scan every free locker that is big enough and remember the
        // "best" one so far: smallest size, and on a tie, smallest number.
        Locker best = null;
        for (int i = 0; i < count; i++) {
            Locker candidate = lockers[i];
            if (!candidate.isFree()) {
                continue;
            }
            if (candidate.getSize() < student.getBagSize()) {
                continue; // too small, does not fit
            }
            if (best == null
                    || candidate.getSize() < best.getSize()
                    || (candidate.getSize() == best.getSize() && candidate.getNumber() < best.getNumber())) {
                best = candidate;
            }
        }

        if (best == null) {
            throw new IllegalStateException("no free locker for " + student.getName());
        }

        best.put(student);
        return best;
    }

    /**
     * Frees the locker held by this student name.
     * @return the number of the locker that was freed
     */
    public int take(String name) {
        Locker locker = findByOwnerName(name);
        if (locker == null) {
            throw new IllegalStateException(name + " has no locker");
        }
        int number = locker.getNumber();
        locker.take();
        return number;
    }

    /**
     * @return the number of the locker held by this student name
     */
    public int where(String name) {
        Locker locker = findByOwnerName(name);
        if (locker == null) {
            throw new IllegalStateException(name + " has no locker");
        }
        return locker.getNumber();
    }

    /** Task 2's "status": one line per locker, free or occupied. */
    public void printStatus() {
        for (int i = 0; i < count; i++) {
            System.out.println(lockers[i]);
        }
    }

    /**
     * Task 3's "report": one line per locker (occupied ones also show
     * the empty space), then three summary lines.
     */
    public void printReport() {
        int occupied = 0;
        int freeVolume = 0;
        int occupiedVolume = 0;
        int bagsVolume = 0;
        int emptyVolume = 0;

        for (int i = 0; i < count; i++) {
            Locker locker = lockers[i];
            if (locker.isFree()) {
                System.out.println(locker);
                freeVolume += locker.getSize();
            } else {
                Student owner = locker.getOwner();
                System.out.println("Locker " + locker.getNumber() + " (" + locker.getSize() + " l): "
                        + owner.getName() + ", bag " + owner.getBagSize() + " l, empty "
                        + locker.getEmptySpace() + " l");
                occupied++;
                occupiedVolume += locker.getSize();
                bagsVolume += owner.getBagSize();
                emptyVolume += locker.getEmptySpace();
            }
        }

        System.out.println("Occupied lockers: " + occupied + " of " + count);
        System.out.println("Free volume: " + freeVolume + " l");
        System.out.println("Occupied volume: " + occupiedVolume + " l (bags " + bagsVolume
                + " l, empty " + emptyVolume + " l)");
    }

    public int getCount() {
        return count;
    }
}
