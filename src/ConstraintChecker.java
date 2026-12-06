
import java.util.ArrayList;
import java.util.List;

public class ConstraintChecker {

    private List<Session> scheduledSessions;

    public ConstraintChecker() {
        scheduledSessions = new ArrayList<>();
    }

    public void setScheduledSessions(List<Session> scheduledSessions) {
        this.scheduledSessions = scheduledSessions != null
                ? scheduledSessions
                : new ArrayList<>();
    }

    public boolean checkHardConstraints(
            Session session,
            Instructor instructor,
            TimeSlot slot,
            Room room) {

        return checkInstructorAvailability(instructor, slot)
                && checkRoomAvailability(room, slot)
                && checkYearGroupConflict(session, slot)
                && checkSpecialRequestConstraints(session, slot);
    }

    public boolean checkInstructorAvailability(
            Instructor instructor, TimeSlot slot) {

        return instructor != null
                && slot != null
                && instructor.isAvailableSlot(slot);
    }

    public boolean checkRoomAvailability(Room room, TimeSlot slot) {

        return room != null
                && slot != null
                && room.isAvailableSlot(slot);
    }

    public boolean checkYearGroupConflict(
            Session session, TimeSlot slot) {

        if (session == null || slot == null) {
            return false;
        }

        int start = slot.getStartHour();
        int end = start + session.getDuration();

        for (Session other : scheduledSessions) {

            if (other == null || other == session
                    || other.getAssignedSlot() == null) {
                continue;
            }

            if (other.getYearGroup() != session.getYearGroup()) {
                continue;
            }

            TimeSlot otherSlot = other.getAssignedSlot();

            if (!otherSlot.getDay().equals(slot.getDay())) {
                continue;
            }

            int otherStart = otherSlot.getStartHour();
            int otherEnd = otherStart + other.getDuration();

            if (start < otherEnd && otherStart < end) {
                return false;
            }
        }

        return true;
    }

    public boolean checkSpecialRequestConstraints(
            Session session, TimeSlot slot) {

        return session != null && slot != null;
    }
}
