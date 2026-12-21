import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private final DataLoader dataLoader = new DataLoader();
    private final Scheduler scheduler = new Scheduler();
    private List<Course> courses;
    private List<Instructor> instructors;
    private List<Room> rooms;
    private List<SpecialRequest> requests;
    private final Scanner scanner = new Scanner(System.in);
    private boolean timetableGenerated = false;

    public void start() { showMenu(); }

    public void showMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== Department Course Timetable Management System ===");
            System.out.println("1. Load input data");
            System.out.println("2. Generate timetable automatically");
            System.out.println("3. Display timetable and export report");
            System.out.println("4. Modify a scheduled session");
            System.out.println("5. Remove a scheduled session");
            System.out.println("6. Generate classroom request email");
            System.out.println("7. View unscheduled sessions");
            System.out.println("8. View conflicts and warnings");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": loadData(); break;
                case "2": generate(); break;
                case "3": display(); break;
                case "4": modify(); break;
                case "5": remove(); break;
                case "6": classroomEmail(); break;
                case "7": showUnscheduled(); break;
                case "8": showConflictsAndWarnings(); break;
                case "0": running = false; System.out.println("Goodbye!"); break;
                default: System.out.println("Invalid option. Enter a number from 0 to 8.");
            }
        }
    }

    private void loadData() {
        instructors = dataLoader.loadInstructors();
        courses = dataLoader.loadCourses();
        rooms = dataLoader.loadRooms();
        requests = dataLoader.loadSpecialRequests();
        timetableGenerated = false;
        System.out.println("Courses loaded: " + courses.size());
        System.out.println("Instructors loaded: " + instructors.size());
        System.out.println("Rooms loaded: " + rooms.size());
        System.out.println("Special requests loaded: " + requests.size());
    }

    private boolean ready() {
        if (courses == null || instructors == null || rooms == null) {
            System.out.println("Please select option 1 and load input data first.");
            return false;
        }
        return true;
    }

    private boolean generated() {
        if (!timetableGenerated) {
            System.out.println("Generate a timetable first (option 2).");
            return false;
        }
        return true;
    }

    private void generate() {
        if (!ready()) return;
        boolean result = scheduler.generateTimetable(courses, instructors, rooms, requests);
        timetableGenerated = true;
        System.out.println("Timetable generation completed. All sessions assigned: " + result);
        if (!result) System.out.println("Some sessions remain unscheduled. Select option 7 for details.");
        display();
    }

    private void display() {
        if (!generated()) return;
        TimetableReporter reporter = new TimetableReporter();
        reporter.displayByYearGroup(scheduler.getTimetable());
        reporter.writeReports(scheduler.getTimetable(), scheduler.getConflictManager());
    }

    private void modify() {
        if (!generated()) return;
        System.out.print("Session ID (e.g. SENG101-T): ");
        String id = scanner.nextLine().trim();
        System.out.print("New day (MON/TUE/WED/THU/FRI): ");
        String day = InputValidator.normalizeDay(scanner.nextLine());
        System.out.print("New start hour (9-16): ");
        int hour;
        try { hour = Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { System.out.println("Invalid hour."); return; }
        System.out.print("New room ID: ");
        String room = scanner.nextLine().trim();
        if (!new InputValidator().validateTime(day, String.valueOf(hour))) {
            System.out.println("Invalid weekday or time. Use MON-FRI and 9-16.");
            return;
        }
        boolean ok = scheduler.modifyAssignment(id, day, hour, room);
        System.out.println(ok ? "Modification accepted. Timetable updated."
                : "Modification rejected: session/room not found or a hard constraint would be violated.");
    }

    private void remove() {
        if (!generated()) return;
        System.out.print("Session ID to remove: ");
        String id = scanner.nextLine().trim();
        System.out.println(scheduler.removeAssignment(id)
                ? "Assignment removed. The session is now listed as unassigned."
                : "Session not found in the timetable.");
    }

    private void classroomEmail() {
        if (!generated()) return;
        List<Session> missing = scheduler.getUnassignedSessionObjects();
        if (missing.isEmpty()) {
            System.out.println("There are no unscheduled sessions. Use a constrained test dataset to demonstrate this feature.");
            return;
        }
        System.out.println("Unscheduled sessions:");
        for (Session session : missing) {
            System.out.println(session.getId() + " | " + session.getSessionType()
                    + " | " + session.getStudents() + " students");
        }
        System.out.print("Enter session ID: ");
        String id = scanner.nextLine().trim();
        for (Session session : missing) {
            if (session.getId().equalsIgnoreCase(id)) {
                ClassroomRequestWriter writer = new ClassroomRequestWriter();
                String draft = writer.createDraft(session, null);
                System.out.println("\n" + draft);
                writer.saveDraft(draft, "classroom_request_" + id.replace('-', '_') + ".txt");
                return;
            }
        }
        System.out.println("Session ID not found in unscheduled list.");
    }

    private void showUnscheduled() {
        if (!generated()) return;
        List<Session> missing = scheduler.getUnassignedSessionObjects();
        System.out.println("\n=== UNSCHEDULED SESSIONS ===");
        if (missing.isEmpty()) { System.out.println("None"); return; }
        for (Session session : missing) {
            System.out.println(session.getId() + " | " + session.getSessionType()
                    + " | " + session.getDuration() + " hour(s) | "
                    + session.getStudents() + " students");
        }
    }

    private void showConflictsAndWarnings() {
        if (!generated()) return;
        ConflictManager manager = scheduler.getConflictManager();
        System.out.println("\n=== CONFLICTS ===");
        if (manager.getConflicts().isEmpty()) System.out.println("None");
        else for (String item : manager.getConflicts()) System.out.println("- " + item);
        System.out.println("\n=== WARNINGS ===");
        if (manager.getWarnings().isEmpty()) System.out.println("None");
        else for (String item : manager.getWarnings()) System.out.println("- " + item);
    }

    public void displayWarning(String warning) { System.out.println("Warning: " + warning); }
    public void displayTimetable(Timetable timetable) { new TimetableReporter().displayByYearGroup(timetable); }
}
