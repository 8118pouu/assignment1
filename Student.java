
public class Student {

    // Fields must be private: nobody outside this class may read or
    // change them directly. Other classes must go through methods
    // (getters / setBagSize), which is where we enforce the rules.
    private String name;
    private int bagSize;

    /**
     * Creates a student with a bag of the given size.
     * @throws IllegalArgumentException if bagSize is not in 1..100
     */
    public Student(String name, int bagSize) {
        this.name = name;
        // We reuse setBagSize() instead of copy-pasting the check:
        // the constructor and the setter must reject exactly the same
        // invalid values, so it is safer to have the rule in one place.
        setBagSize(bagSize);
    }

    /**
     * Changes the bag size. Rejects anything outside 1..100 liters
     * (rule 1 in the assignment: "Bags have the same size range"
     * as lockers, i.e. 1-100).
     */
    public void setBagSize(int bagSize) {
        if (bagSize < 1 || bagSize > 100) {
            throw new IllegalArgumentException("a bag must have 1-100 l");
        }
        this.bagSize = bagSize;
    }

    public String getName() {
        return name;
    }

    public int getBagSize() {
        return bagSize;
    }
}
