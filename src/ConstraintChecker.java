import java.util.ArrayList;
import java.util.List;

public class ConstraintChecker {
    private List<Session> scheduledSessions = new ArrayList<>();
    public void setScheduledSessions(List<Session> sessions) {
        scheduledSessions = sessions == null ? new ArrayList<Session>() : sessions;
    }

    public boolean checkHardConstraints(Session session, Instructor instructor, TimeSlot slot, Room room) {
        if (session == null || instructor == null || slot == null || room == null) return false;
        if (!InputValidator.isWeekday(InputValidator.normalizeDay(slot.getDay()))) return false;
        if (session.getDuration() <= 0 || slot.getStartHour() < 9
                || slot.getStartHour() + session.getDuration() > 17) return false;
        if (!room.isSuitableForSession(session)) return false;
        for (int h = 0; h < session.getDuration(); h++) {
            TimeSlot hour = new TimeSlot(slot.getDay(), slot.getStartHour() + h);
            if (!instructor.isAvailableSlot(hour) || !room.isAvailableSlot(hour)) return false;
            for (Session other : scheduledSessions) {
                if (other == null || other == session || other.getAssignedSlot() == null) continue;
                if (!overlaps(hour, other)) continue;
                if (other.getYearGroup() == session.getYearGroup()) return false;
                if (same(instructor.getId(), other.getInstructorId())) return false;
                if (other.getAssignedRoom() != null && same(room.getId(), other.getAssignedRoom().getId())) return false;
            }
        }
        return true;
    }

    private boolean overlaps(TimeSlot hour, Session other) {
        TimeSlot os = other.getAssignedSlot();
        return os.getDay().equalsIgnoreCase(hour.getDay())
                && hour.getStartHour() >= os.getStartHour()
                && hour.getStartHour() < os.getStartHour() + other.getDuration();
    }
    private boolean same(String a, String b) { return a != null && b != null && a.equalsIgnoreCase(b); }
    public boolean checkInstructorAvailability(Instructor i, TimeSlot s) { return i != null && i.isAvailableSlot(s); }
    public boolean checkRoomAvailability(Room r, TimeSlot s) { return r != null && r.isAvailableSlot(s); }
    public boolean checkYearGroupConflict(Session s, TimeSlot slot) {
        if (s == null || slot == null) return false;
        for (Session other : scheduledSessions) {
            if (other == null || other == s || other.getAssignedSlot() == null || other.getYearGroup() != s.getYearGroup()) continue;
            TimeSlot os = other.getAssignedSlot();
            if (os.getDay().equalsIgnoreCase(slot.getDay())
                    && slot.getStartHour() < os.getStartHour() + other.getDuration()
                    && os.getStartHour() < slot.getStartHour() + s.getDuration()) return false;
        }
        return true;
    }
    public boolean checkSpecialRequestConstraints(Session s, TimeSlot slot) { return s != null && slot != null; }
}
