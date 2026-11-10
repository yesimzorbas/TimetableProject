public class ConsoleUI {
    private DataLoader dataLoader;
    private Scheduler scheduler;

    public ConsoleUI() {
        dataLoader = new DataLoader();
        scheduler = new Scheduler();
    }

    public void start() {
        System.out.println("Department Course Timetable Management System");
        System.out.println("1. Load input data");
        System.out.println("2. Generate timetable automatically");
        System.out.println("0. Exit");
    }

    public void showMenu() {
        // TODO: implement menu interaction
    }

    public void displayWarning(String warning) {
        System.out.println("Warning: " + warning);
    }

    public void displayTimetable(Timetable timetable) {
        System.out.println("Timetable ready.");
    }
}
