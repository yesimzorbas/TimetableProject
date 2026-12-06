import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TimetableReporter {
    public void displayByYearGroup(Timetable timetable) {
        System.out.println("\n========== WEEKLY TIMETABLE ==========");
        List<Session> all = timetable.getAllSessions();
        all.sort(Comparator.comparingInt(Session::getYearGroup)
                .thenComparing(s -> s.getAssignedSlot().getDay())
                .thenComparingInt(s -> s.getAssignedSlot().getStartHour()));
        for (int year = 1; year <= 4; year++) {
            System.out.println("\n--- Year " + year + " ---");
            boolean found = false;
            for (Session s : all) {
                if (s.getYearGroup() != year) continue;
                found = true;
                String room = s.getAssignedRoom() == null ? "Not assigned" : s.getAssignedRoom().getId();
                TimeSlot slot = s.getAssignedSlot();
                System.out.println(slot.getDay() + " " + String.format("%02d:00 - %02d:00",
                        slot.getStartHour(), slot.getStartHour() + s.getDuration())
                        + " | Session: " + s.getId() + " | Type: " + s.getSessionType()
                        + " | Room: " + room + " | Instructor: " + s.getInstructorId()
                        + " | Students: " + s.getStudents());
            }
            if (!found) System.out.println("No sessions scheduled for Year " + year);
        }
    }

    public void writeReports(Timetable timetable, ConflictManager conflicts) {
        System.out.println("\n=== CONFLICTS, WARNINGS & UNASSIGNED SESSIONS ===");
        printList("Conflicts", conflicts.getConflicts());
        printList("Warnings", conflicts.getWarnings());
        printList("Unassigned sessions", conflicts.getUnassignedSessions());
        try {
            new File("output").mkdirs();
            try (PrintWriter out = new PrintWriter(new FileWriter("output/timetable_report.txt"))) {
                out.println("SCHEDULED SESSIONS");
                for (Session s : timetable.getAllSessions())
                    out.println(s.getId() + " | " + s.getAssignedSlot() + " | "
                            + s.getDuration() + " hour(s) | " + s.getAssignedRoom().getId());
                out.println("\nCONFLICTS"); for (String x : conflicts.getConflicts()) out.println(x);
                out.println("\nWARNINGS"); for (String x : conflicts.getWarnings()) out.println(x);
                out.println("\nUNASSIGNED SESSIONS"); for (String x : conflicts.getUnassignedSessions()) out.println(x);
            }
            System.out.println("Report saved to output/timetable_report.txt");
        } catch (IOException e) {
            System.out.println("Could not save report: " + e.getMessage());
        }
    }

    private void printList(String title, List<String> items) {
        System.out.println("\n" + title + ":");
        if (items.isEmpty()) System.out.println("None");
        else for (String item : items) System.out.println("- " + item);
    }
}
