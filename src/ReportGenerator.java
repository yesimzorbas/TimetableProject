
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class ReportGenerator {

    private final Timetable timetable;
    private final ConflictManager conflictManager;

    public ReportGenerator(Timetable timetable, ConflictManager conflictManager) {
        this.timetable = timetable;
        this.conflictManager = conflictManager;
    }

    public void exportTimetables() {
        new File("output").mkdirs();

        try (PrintWriter out = new PrintWriter(
                new FileWriter("output/final_timetable.txt"))) {

            out.println("DEPARTMENT COURSE TIMETABLE");
            out.println("===========================");

            List<Session> sessions = timetable.getAllSessions();

            for (Session s : sessions) {
                TimeSlot slot = s.getAssignedSlot();

                String room = s.getAssignedRoom() == null
                        ? "UNASSIGNED"
                        : s.getAssignedRoom().getId();

                String time;

                if (slot == null) {
                    time = "UNSCHEDULED";
                } else {
                    int startHour = slot.getStartHour();
                    int endHour = startHour + s.getDuration();

                    time = slot.getDay() + " "
                            + String.format("%02d:00-%02d:00",
                            startHour, endHour);
                }

                out.println(s.getId()
                        + " | Year " + s.getYearGroup()
                        + " | " + time
                        + " | " + room
                        + " | " + s.getInstructorId());
            }

            System.out.println(
                    "Timetable exported to output/final_timetable.txt");

        } catch (IOException e) {
            System.out.println(
                    "Could not export timetable: " + e.getMessage());
        }
    }

    public void exportUnscheduledReport() {
        new File("output").mkdirs();

        try (PrintWriter out = new PrintWriter(
                new FileWriter("output/unscheduled_report.txt"))) {

            out.println("UNSCHEDULED SESSIONS");
            out.println("====================");

            List<String> items =
                    conflictManager.getUnassignedSessions();

            if (items.isEmpty()) {
                out.println("None");
            } else {
                for (String item : items) {
                    out.println(item);
                }
            }

            System.out.println(
                    "Unscheduled report exported to output/unscheduled_report.txt");

        } catch (IOException e) {
            System.out.println(
                    "Could not export unscheduled report: " + e.getMessage());
        }
    }
}
