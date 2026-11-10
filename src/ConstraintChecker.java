public class ConstraintChecker {

    public boolean checkHardConstraints(Session session, TimeSlot slot, Room room) {
        return true;
    }

    public boolean checkInstructorAvailability(Instructor instructor, TimeSlot slot) {
        return instructor == null || instructor.isAvailableSlot(slot);
    }

    public boolean checkRoomAvailability(Room room, TimeSlot slot) {
        return room == null || room.isAvailableSlot(slot);
    }

    public boolean checkYearGroupConflict(Session session, TimeSlot slot) {
        return true;
    }

    public boolean checkSpecialRequestConstraints(Session session, TimeSlot slot) {
        return true;
    }
}
