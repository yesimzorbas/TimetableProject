import java.util.ArrayList;
import java.util.List;

public class ConstraintChecker {

    private List<Session> scheduledSessions;

    public ConstraintChecker() {
        scheduledSessions = new ArrayList<>();
    }

    public void setScheduledSessions(List<Session> scheduledSessions) {
        this.scheduledSessions = scheduledSessions;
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
            Instructor instructor,
            TimeSlot slot) {

        if (instructor == null || slot == null) {
            return false;
        }

        return instructor.isAvailableSlot(slot);
    }

    public boolean checkRoomAvailability(
            Room room,
            TimeSlot slot) {

        return room == null || room.isAvailableSlot(slot);
    }

    public boolean checkYearGroupConflict(
            Session session,
            TimeSlot slot) {

        if (session == null || slot == null) {
            return false;
        }

        for (Session otherSession : scheduledSessions) {

            if (otherSession == null || otherSession == session) {
                continue;
            }

            if (otherSession.getYearGroup() == session.getYearGroup()
                    && otherSession.getAssignedSlot() != null
                    && otherSession.getAssignedSlot().equals(slot)) {

                return false;
            }
        }

        return true;
    }

    public boolean checkSpecialRequestConstraints(
            Session session,
            TimeSlot slot) {

        return true;
    }
}