import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class ClassroomRequestWriter {
    public String createDraft(Session session, TimeSlot suggestedSlot) {
        if (session == null) return "Error: Session information is missing.";
        String roomType = session.isLab() ? "Laboratory" : "Classroom";
        String suggestedTime = suggestedSlot == null ? "To be determined" : suggestedSlot.toString();
        return "Subject: Classroom Request - " + session.getId() + "\n\n"
                + "Dear Student Affairs Office,\n\n"
                + "A suitable room could not be assigned for this course session.\n\n"
                + "Course/session: " + session.getId() + "\n"
                + "Year group: " + session.getYearGroup() + "\n"
                + "Number of students: " + session.getStudents() + "\n"
                + "Required room type: " + roomType + "\n"
                + "Duration: " + session.getDuration() + " hour(s)\n"
                + "Suggested time: " + suggestedTime + "\n\n"
                + "We kindly request your assistance in providing a suitable room.\n\n"
                + "Best regards,\nDepartment Timetable Coordinator\n";
    }
    public void saveDraft(String content, String fileName) {
        try {
            new File("output").mkdirs();
            try (PrintWriter out = new PrintWriter(new FileWriter("output/" + fileName))) { out.print(content); }
            System.out.println("Draft saved to output/" + fileName);
        } catch (IOException e) { System.out.println("Could not save draft: " + e.getMessage()); }
    }
}
