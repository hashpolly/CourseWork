import java.util.HashMap;
import java.util.HashSet;
import java.util.Scanner;

public class Main {

    // course -> set of its prerequisites
    static HashMap<String, HashSet<String>> prereqs = new HashMap<>();

    // student -> set of completed courses
    static HashMap<String, HashSet<String>> completed = new HashMap<>();

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        printHelp();

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;

            // split into at most 3 tokens
            String[] parts = line.split("\\s+", 3);
            String cmd = parts[0].toUpperCase();

            switch (cmd) {
                case "HELP":
                    printHelp();
                    break;
                case "ADD_COURSE":
                    if (parts.length < 2) { System.out.println("Usage: ADD_COURSE <C>"); break; }
                    addCourse(parts[1]);
                    break;
                case "ADD_PREREQ":
                    if (parts.length < 3) { System.out.println("Usage: ADD_PREREQ <C> <P>"); break; }
                    addPrereq(parts[1], parts[2]);
                    break;
                case "PREREQS":
                    if (parts.length < 2) { System.out.println("Usage: PREREQS <C>"); break; }
                    showPrereqs(parts[1]);
                    break;
                case "COMPLETE":
                    if (parts.length < 3) { System.out.println("Usage: COMPLETE <student> <C>"); break; }
                    completeCourse(parts[1], parts[2]);
                    break;
                case "DONE":
                    if (parts.length < 2) { System.out.println("Usage: DONE <student>"); break; }
                    showDone(parts[1]);
                    break;
                case "CAN_TAKE":
                    if (parts.length < 3) { System.out.println("Usage: CAN_TAKE <student> <C>"); break; }
                    canTake(parts[1], parts[2]);
                    break;
                case "EXIT":
                    System.out.println("Goodbye!");
                    sc.close();
                    return;
                default:
                    System.out.println("Unknown command. Type HELP to see available commands.");
            }
        }
        sc.close();
    }

    // prints the help menu
    static void printHelp() {
        System.out.println("=== Course Enrollment Planner ===");
        System.out.println("HELP                      - show this menu");
        System.out.println("ADD_COURSE <C>            - add a new course");
        System.out.println("ADD_PREREQ <C> <P>        - set P as a prerequisite for C");
        System.out.println("PREREQS <C>               - list prerequisites of C");
        System.out.println("COMPLETE <student> <C>    - mark course C as completed for student");
        System.out.println("DONE <student>            - show all courses completed by student");
        System.out.println("CAN_TAKE <student> <C>    - check if student can take course C");
        System.out.println("EXIT                      - quit");
        System.out.println("=================================");
    }

    // adds a course if it does not exist yet
    static void addCourse(String course) {
        if (!isValidName(course)) {
            System.out.println("Invalid course name. Use letters, digits, or underscores only.");
            return;
        }
        // putIfAbsent is O(1) average - no duplicate created
        prereqs.putIfAbsent(course, new HashSet<>());
        System.out.println("Added course: " + course);
    }

    // adds P as a prerequisite of C
    // O(1) average - just two HashMap lookups and one HashSet add
    static void addPrereq(String course, String prereq) {
        if (!isValidName(course) || !isValidName(prereq)) {
            System.out.println("Invalid name. Use letters, digits, or underscores only.");
            return;
        }
        if (course.equals(prereq)) {
            System.out.println("A course cannot be its own prerequisite.");
            return;
        }

        // auto-create courses if they don't exist yet
        prereqs.putIfAbsent(course, new HashSet<>());
        prereqs.putIfAbsent(prereq, new HashSet<>());

        // simple immediate-cycle check (optional but useful)
        if (prereqs.get(prereq).contains(course)) {
            System.out.println("Warning: Potential cycle detected (" + prereq + " already requires " + course + ").");
        }

        prereqs.get(course).add(prereq);
        System.out.println("Added prereq: " + prereq + " -> " + course);
    }

    // prints prerequisites of the given course
    // O(1) average for the HashMap lookup
    static void showPrereqs(String course) {
        if (!prereqs.containsKey(course)) {
            System.out.println("Course not found: " + course);
            return;
        }
        HashSet<String> set = prereqs.get(course);
        if (set.isEmpty()) {
            System.out.println("Prereqs for " + course + ": (none)");
        } else {
            System.out.println("Prereqs for " + course + ": " + set);
        }
    }

    // marks a course as completed for a student
    // O(1) average - HashMap and HashSet operations
    static void completeCourse(String student, String course) {
        if (!isValidName(student) || !isValidName(course)) {
            System.out.println("Invalid name. Use letters, digits, or underscores only.");
            return;
        }
        completed.putIfAbsent(student, new HashSet<>());
        completed.get(student).add(course);  // idempotent - HashSet ignores duplicates
        System.out.println(student + " completed " + course);
    }

    // shows all completed courses for a student
    static void showDone(String student) {
        if (!completed.containsKey(student)) {
            System.out.println("No record for student: " + student);
            return;
        }
        System.out.println(student + " completed: " + completed.get(student));
    }

    // checks if the student has met all prerequisites for the course
    // O(k) where k = number of prerequisites of course
    static void canTake(String student, String course) {
        // if course is unknown or has no prereqs -> YES
        if (!prereqs.containsKey(course) || prereqs.get(course).isEmpty()) {
            System.out.println("YES");
            return;
        }

        HashSet<String> studentDone = completed.getOrDefault(student, new HashSet<>());
        HashSet<String> needed = prereqs.get(course);

        // check that every prerequisite is in the student's completed set
        for (String p : needed) {
            if (!studentDone.contains(p)) {
                System.out.println("NO");
                return;
            }
        }
        System.out.println("YES");
    }

    // simple validation: only letters, digits, underscores; no spaces or empty
    static boolean isValidName(String name) {
        if (name == null || name.isEmpty()) return false;
        return name.matches("[a-zA-Z0-9_]+");
    }
}