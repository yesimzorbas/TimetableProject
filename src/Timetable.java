import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Timetable {
    private final Map<TimeSlot, List<Session>> assignments = new LinkedHashMap<>();
    public void assignSession(TimeSlot slot, Session session) {
        if (slot == null || session == null) return;
        List<Session> list = assignments.computeIfAbsent(slot, k -> new ArrayList<Session>());
        if (!list.contains(session)) list.add(session);
    }
    public void removeAssignment(TimeSlot slot) { assignments.remove(slot); }
    public void removeSession(Session session) {
        for (List<Session> list : assignments.values()) list.remove(session);
        assignments.entrySet().removeIf(e -> e.getValue().isEmpty());
    }
    public Map<TimeSlot, List<Session>> getAssignments() { return assignments; }
    public List<Session> getAllSessions() {
        List<Session> result = new ArrayList<>();
        for (List<Session> list : assignments.values()) for (Session s : list) if (!result.contains(s)) result.add(s);
        return result;
    }
}
