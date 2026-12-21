import java.util.List;

public class EmailDraftGenerator {
    private final ClassroomRequestWriter writer = new ClassroomRequestWriter();

    /** Prints and saves one classroom-request draft for every unscheduled session. */
    public void generateEmail(List<Session> missingRooms) {
        if (missingRooms == null || missingRooms.isEmpty()) {
            System.out.println("No unscheduled sessions. No classroom request email is required.");
            return;
        }
        for (Session session : missingRooms) {
            String draft = writer.createDraft(session, null);
            System.out.println("\n" + draft);
            String safeId = session.getId().replaceAll("[^A-Za-z0-9_-]", "_");
            writer.saveDraft(draft, "classroom_request_" + safeId + ".txt");
        }
    }
}
