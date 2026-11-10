import java.util.HashMap;
import java.util.Map;

public class Timetable {
    private Map<TimeSlot, Session> assignments;

    public Timetable() {
        assignments = new HashMap<>();
    }

    public void assignSession(TimeSlot slot, Session session) {
        assignments.put(slot, session);
    }

    public void removeAssignment(TimeSlot slot) {
        assignments.remove(slot);
    }

    public Map<TimeSlot, Session> getAssignments() {
        return assignments;
    }
}
