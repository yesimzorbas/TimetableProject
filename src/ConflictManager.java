
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConflictManager {

    private List<String> conflicts;
    private List<String> warnings;
    private List<String> unassignedSessions;

    private Map<String, List<TimeSlot>> instructorSchedule;

    public ConflictManager() {
        conflicts = new ArrayList<>();
        warnings = new ArrayList<>();
        unassignedSessions = new ArrayList<>();
        instructorSchedule = new HashMap<>();
    }

    public void addConflict(String conflict) {
        conflicts.add(conflict);
    }

    public void addWarning(String warning) {
        warnings.add(warning);
    }

    public void addUnassignedSession(String session) {
        unassignedSessions.add(session);
    }

    public List<String> getConflicts() {
        return conflicts;
    }

    public List<String> getWarnings() {
        return warnings;
    }

    public List<String> getUnassignedSessions() {
        return unassignedSessions;
    }

    public boolean checkInstructorConflict(Instructor instructor, TimeSlot slot) {

        if (instructor == null || slot == null) {
            return false;
        }

        String instructorId = instructor.getId();

        if (!instructorSchedule.containsKey(instructorId)) {
            instructorSchedule.put(instructorId, new ArrayList<>());
        }

        List<TimeSlot> assignedSlots = instructorSchedule.get(instructorId);

        for (TimeSlot assignedSlot : assignedSlots) {
            if (assignedSlot.toString().equals(slot.toString())) {
                addConflict("Instructor " + instructorId
                        + " has a conflict at " + slot);
                return true;
            }
        }

        assignedSlots.add(slot);
        return false;
    }

    public void clearConflicts() {
        conflicts.clear();
    }

    public void clearWarnings() {
        warnings.clear();
    }

    public void clearUnassignedSessions() {
        unassignedSessions.clear();
    }

    public void clearInstructorSchedule() {
        instructorSchedule.clear();
    }
}
