
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {

    private DataLoader dataLoader;
    private Scheduler scheduler;
    private List<Course> courses;
    private List<Instructor> instructors;
    private List<Room> rooms;
    private Scanner scanner;

    public ConsoleUI() {
        dataLoader = new DataLoader();
        scheduler = new Scheduler();
        scanner = new Scanner(System.in);
    }

    public void start() {
        showMenu();
    }

    public void showMenu() {

        boolean running = true;

        while (running) {

            System.out.println("\nDepartment Course Timetable Management System");
            System.out.println("1. Load input data");
            System.out.println("2. Generate timetable automatically");
            System.out.println("3. Display timetable");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            switch (choice) {

                case "1":
                    courses = dataLoader.loadCourses();
                    instructors = dataLoader.loadInstructors();
                    rooms = dataLoader.loadRooms();

                    System.out.println("Courses loaded: " + courses.size());
                    System.out.println("Instructors loaded: " + instructors.size());
                    System.out.println("Rooms loaded: " + rooms.size());
                    break;

                case "2":
                    if (courses == null || instructors == null || rooms == null) {
                        System.out.println("Please load input data first.");
                        break;
                    }

                    boolean result = scheduler.generateTimetable(
                            courses,
                            instructors,
                            rooms
                    );

                    System.out.println("Timetable generated: " + result);

                    if (!result) {
                        System.out.println("Some sessions could not be scheduled. See details below.");
                    }
                    TimetableReporter report = new TimetableReporter();
                    report.writeReports(scheduler.getTimetable(), scheduler.getConflictManager());
                    break;

                case "3":
                    if (courses == null || scheduler.getTimetable() == null) {
                        System.out.println("Generate a timetable first.");
                    } else {
                        TimetableReporter reporter = new TimetableReporter();
                        reporter.displayByYearGroup(scheduler.getTimetable());
                    }
                    break;

                case "0":
                    running = false;
                    System.out.println("Goodbye!");
                    break;

                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    public void displayWarning(String warning) {
        System.out.println("Warning: " + warning);
    }

    public void displayTimetable(Timetable timetable) {
        TimetableReporter reporter = new TimetableReporter();
        reporter.displayByYearGroup(timetable);
    }
}
