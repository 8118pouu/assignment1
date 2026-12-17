import java.util.Scanner;

/**
 * Main only reads input, creates objects, calls their methods and
 * prints the results - it must not contain any of the placement
 * rules itself (those live in Locker / LockerRoom / Student).
 *
 * Expected input:
 *   line 1: how many lockers to create (capacity)
 *   line 2: the sizes of those lockers, separated by spaces
 *           -> this alone reproduces Task 1.
 *   every line after that: a command, until the input ends:
 *     put <name> <bagSize>
 *     take <name>
 *     where <name>
 *     status
 *     report
 *     day <barcode>   (a shortcut that runs Task 4 for a 6-digit barcode)
 *
 * Any bad input (bad numbers, a student who already has a locker, a
 * bag that fits nowhere, etc.) must not crash the program: we catch
 * it and print a message starting with "Error:", then keep going.
 */
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        if (!scanner.hasNextLine()) {
            return; // no input at all - nothing to do
        }

        // ---- build the lockers (this part alone is Task 1) ----
        LockerRoom room;
        try {
            int capacity = Integer.parseInt(scanner.nextLine().trim());
            room = new LockerRoom(capacity);
        } catch (NumberFormatException e) {
            System.out.println("Error: the first line must be a number of lockers");
            return;
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }

        if (scanner.hasNextLine()) {
            String[] sizeWords = scanner.nextLine().trim().split("\\s+");
            for (String word : sizeWords) {
                if (word.isEmpty()) {
                    continue;
                }
                try {
                    int size = Integer.parseInt(word);
                    room.addLocker(size);
                } catch (NumberFormatException e) {
                    System.out.println("Error: a locker size must be a number");
                } catch (RuntimeException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        }

        room.printStatus(); // show the lockers we just created (Task 1's output)

        // ---- Tasks 2-4: one command per line, until the input ends ----
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] words = line.split("\\s+");
            String command = words[0];

            try {
                runCommand(room, command, words);
            } catch (RuntimeException e) {
                // Covers IllegalArgumentException, IllegalStateException,
                // NumberFormatException and ArrayIndexOutOfBoundsException
                // (e.g. "put Aliya" with a missing bag size) in one place,
                // so the program never crashes on bad input.
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    /** Executes a single parsed command. May throw - the caller turns that into "Error: ...". */
    private static void runCommand(LockerRoom room, String command, String[] words) {
        switch (command) {
            case "put": {
                String name = words[1];
                int bagSize = Integer.parseInt(words[2]);
                Student student = new Student(name, bagSize);
                Locker locker = room.put(student);
                System.out.println(name + " -> locker " + locker.getNumber() + " (" + locker.getSize() + " l)");
                break;
            }
            case "take": {
                String name = words[1];
                int number = room.take(name);
                System.out.println(name + " took the bag from locker " + number);
                break;
            }
            case "where": {
                String name = words[1];
                int number = room.where(name);
                System.out.println(name + ": locker " + number);
                break;
            }
            case "status":
                room.printStatus();
                break;
            case "report":
                room.printReport();
                break;
            case "day":
                // Convenience command for Task 4, see runDay() below.
                runDay(room, words[1]);
                break;
            default:
                throw new IllegalArgumentException("unknown command \"" + command + "\"");
        }
    }

    /**
     * Task 4: turns a 6-digit barcode into the scripted sequence the
     * assignment describes, and prints the final report.
     *
     * Each digit d becomes a bag of (d + 1) * 5 liters, carried in
     * that order by students S1..S6; then S2 and S5 take their bags
     * back; then S7 puts a 40 l bag and S8 puts a 15 l bag; then we
     * print the report. Replace the barcode in your test input with
     * your own student ID.
     */
    private static void runDay(LockerRoom room, String barcode) {
        if (barcode.length() != 6) {
            throw new IllegalArgumentException("a barcode must have exactly 6 digits");
        }
        for (int i = 0; i < 6; i++) {
            int digit = Character.getNumericValue(barcode.charAt(i));
            if (digit < 0 || digit > 9) {
                throw new IllegalArgumentException("a barcode must contain only digits");
            }
            int bagSize = (digit + 1) * 5;
            String name = "S" + (i + 1);
            try {
                Student student = new Student(name, bagSize);
                Locker locker = room.put(student);
                System.out.println(name + " -> locker " + locker.getNumber() + " (" + locker.getSize() + " l)");
            } catch (RuntimeException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        try {
            int number = room.take("S2");
            System.out.println("S2 took the bag from locker " + number);
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
        try {
            int number = room.take("S5");
            System.out.println("S5 took the bag from locker " + number);
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
        try {
            Locker locker = room.put(new Student("S7", 40));
            System.out.println("S7 -> locker " + locker.getNumber() + " (" + locker.getSize() + " l)");
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
        try {
            Locker locker = room.put(new Student("S8", 15));
            System.out.println("S8 -> locker " + locker.getNumber() + " (" + locker.getSize() + " l)");
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
        room.printReport();
    }
}
