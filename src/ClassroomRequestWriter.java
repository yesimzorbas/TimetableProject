
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class ClassroomRequestWriter {

    public String createDraft(Session session, TimeSlot suggestedSlot) {

        if (session == null) {
            return "Error: Session information is missing.";
        }

        StringBuilder b = new StringBuilder();

        String sessionId = session.getId() == null
                ? "N/A" : session.getId();

        String sessionType = session.getSessionType() == null
                ? "Not specified" : session.getSessionType();

        String roomType = session.isLab()
                ? "Laboratory" : "Classroom";

        String suggestedTime = suggestedSlot == null
                ? "Not specified"
                : suggestedSlot.getDay() + " at "
                + suggestedSlot.getStartHour() + ":00";

        b.append("Subject: Classroom / Laboratory Request for ")
                .append(sessionId).append("\n\n");

        b.append("Dear Scheduling Coordinator,\n\n");

        b.append("We kindly request a suitable room for the following course session:\n");

        b.append("- Course/session: ").append(sessionId).append("\n");
        b.append("- Session type: ").append(sessionType).append("\n");
        b.append("- Required room type: ").append(roomType).append("\n");
        b.append("- Suggested time: ").append(suggestedTime).append("\n\n");

        b.append("Best regards,\n");
        b.append("Department Timetable Coordinator");

        return b.toString();
    }

    public void saveDraft(String content, String fileName) {

        try (PrintWriter out = new PrintWriter(
                new FileWriter("output/" + fileName))) {

            out.print(content);
            System.out.println("Draft saved to output/" + fileName);

        } catch (IOException e) {
            System.out.println("Could not save draft: " + e.getMessage());
        }
    }
}
