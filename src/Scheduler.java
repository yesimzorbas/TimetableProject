import java.util.ArrayList;
import java.util.List;

public class Scheduler {
    private Timetable timetable = new Timetable();
    private final ConstraintChecker checker = new ConstraintChecker();
    private final ConflictManager conflicts = new ConflictManager();
    private final String[] days = {"MON", "TUE", "WED", "THU", "FRI"};
    private List<Session> scheduled = new ArrayList<>();
    private final List<Session> unassignedObjects = new ArrayList<>();
    private List<Instructor> currentInstructors = new ArrayList<>();
    private List<Room> currentRooms = new ArrayList<>();

    public boolean generateTimetable(List<Course> courses, List<Instructor> instructors) {
        return generateTimetable(courses, instructors, new ArrayList<Room>(), new ArrayList<SpecialRequest>());
    }

    public boolean generateTimetable(List<Course> courses, List<Instructor> instructors, List<Room> rooms) {
        return generateTimetable(courses, instructors, rooms, new ArrayList<SpecialRequest>());
    }

    public boolean generateTimetable(List<Course> courses, List<Instructor> instructors,
                                     List<Room> rooms, List<SpecialRequest> requests) {
        if (courses == null || instructors == null || rooms == null) return false;

        timetable = new Timetable();
        scheduled = new ArrayList<>();
        unassignedObjects.clear();
        currentInstructors = instructors;
        currentRooms = rooms;
        conflicts.clearConflicts();
        conflicts.clearWarnings();
        conflicts.clearUnassignedSessions();
        conflicts.clearInstructorSchedule();
        checker.setScheduledSessions(scheduled);

        List<Session> allSessions = new ArrayList<>();
        for (Course course : courses) {
            if (course == null) continue;
            if (course.getTheoryHours() > 0) allSessions.add(createSession(course, "THEORY", course.getTheoryHours()));
            if (course.getLabHours() > 0) allSessions.add(createSession(course, "LAB", course.getLabHours()));
        }

        // Mandatory fixed-time sessions must be placed before flexible sessions.
        for (Session session : allSessions) {
            SpecialRequest fixed = findRequest(requests, session.getId(), "FIXED_TIME");
            if (fixed != null && fixed.isMandatory()) {
                Instructor instructor = findInstructor(instructors, session.getInstructorId());
                if (instructor == null || !tryAtRequestedTime(session, instructor, rooms, fixed.getValue(), requests)) {
                    recordUnassigned(session, "mandatory fixed time could not be satisfied");
                }
            }
        }

        // Schedule remaining sessions, trying soft preferences before unrestricted slots.
        for (Session session : allSessions) {
            if (session.getAssignedSlot() != null || unassignedObjects.contains(session)) continue;
            Instructor instructor = findInstructor(instructors, session.getInstructorId());
            if (instructor == null) {
                recordUnassigned(session, "instructor not found");
            } else if (!tryScheduleBlock(session, instructor, rooms, requests)) {
                recordUnassigned(session, "no suitable consecutive slot or room");
            }
        }
        return unassignedObjects.isEmpty();
    }

    private Session createSession(Course course, String type, int duration) {
        Session session = new Session();
        session.setId(course.getCode() + ("LAB".equals(type) ? "-L" : "-T"));
        session.setYearGroup(course.getYearGroup());
        session.setInstructorId(course.getInstructorId());
        session.setStudents(course.getStudents());
        session.setSessionType(type);
        session.setDuration(duration);
        return session;
    }

    private Instructor findInstructor(List<Instructor> instructors, String id) {
        if (instructors == null || id == null) return null;
        for (Instructor instructor : instructors) {
            if (instructor != null && instructor.getId() != null
                    && id.equalsIgnoreCase(instructor.getId())) return instructor;
        }
        return null;
    }

    private SpecialRequest findRequest(List<SpecialRequest> requests, String sessionId, String type) {
        if (requests == null) return null;
        for (SpecialRequest request : requests) {
            if (request != null && request.getRequestType().equalsIgnoreCase(type)
                    && request.getSessionId().equalsIgnoreCase(sessionId)) return request;
        }
        return null;
    }

    private Room findRequestedRoom(List<Room> rooms, SpecialRequest request) {
        if (request == null || rooms == null) return null;
        for (Room room : rooms) {
            if (room != null && room.getId().equalsIgnoreCase(request.getValue())) return room;
        }
        return null;
    }

    private boolean tryAtRequestedTime(Session session, Instructor instructor, List<Room> rooms,
                                       String value, List<SpecialRequest> requests) {
        TimeSlot requestedSlot = parseRangeStart(value);
        if (requestedSlot == null || requestedSlot.getStartHour() + session.getDuration() > 17) {
            conflicts.addWarning("Invalid FIXED_TIME value for " + session.getId() + ": " + value);
            return false;
        }
        SpecialRequest roomRequest = findRequest(requests, session.getId(), "ROOM");
        Room requiredRoom = findRequestedRoom(rooms, roomRequest);
        if (roomRequest != null && requiredRoom == null) return false;
        for (Room room : rooms) {
            if (requiredRoom != null && room != requiredRoom) continue;
            if (checker.checkHardConstraints(session, instructor, requestedSlot, room)) {
                assign(session, room, requestedSlot);
                return true;
            }
        }
        return false;
    }

    private TimeSlot parseRangeStart(String value) {
        if (value == null) return null;
        try {
            String text = value.trim().toUpperCase();
            if (text.length() < 8) return null;
            String day = InputValidator.normalizeDay(text.substring(0, 3));
            int start = Integer.parseInt(text.substring(3, 5));
            int end = Integer.parseInt(text.substring(6, 8));
            if (!InputValidator.isWeekday(day) || start < 9 || end > 17 || end <= start) return null;
            return new TimeSlot(day, start);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private TimeSlot parsePreferredStart(String value) {
        if (value == null) return null;
        try {
            String text = value.trim().toUpperCase();
            String day = InputValidator.normalizeDay(text.substring(0, 3));
            int hour = Integer.parseInt(text.substring(3, 5));
            if (!InputValidator.isWeekday(day) || hour < 9 || hour > 16) return null;
            return new TimeSlot(day, hour);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private boolean tryScheduleBlock(Session session, Instructor instructor, List<Room> rooms,
                                     List<SpecialRequest> requests) {
        SpecialRequest roomRequest = findRequest(requests, session.getId(), "ROOM");
        Room requiredRoom = findRequestedRoom(rooms, roomRequest);
        if (roomRequest != null && requiredRoom == null) return false;

        SpecialRequest preferredRequest = findRequest(requests, session.getId(), "PREFERRED_TIME");
        if (preferredRequest == null) {
            SpecialRequest flexibleFixed = findRequest(requests, session.getId(), "FIXED_TIME");
            if (flexibleFixed != null && !flexibleFixed.isMandatory()) preferredRequest = flexibleFixed;
        }
        TimeSlot preferredSlot = preferredRequest == null ? null : parsePreferredStart(preferredRequest.getValue());

        // First try the explicit soft preference.
        if (preferredSlot != null && preferredSlot.getStartHour() + session.getDuration() <= 17) {
            for (Room room : rooms) {
                if (requiredRoom != null && room != requiredRoom) continue;
                if (checker.checkHardConstraints(session, instructor, preferredSlot, room)) {
                    assign(session, room, preferredSlot);
                    return true;
                }
            }
        }

        // Then try the instructor's preferred availability ranges.
        List<TimeSlot> instructorPreferences = instructor.getAvailableSlots();
        if (instructorPreferences != null && !instructorPreferences.isEmpty()) {
            for (String day : days) {
                for (int hour = 9; hour + session.getDuration() <= 17; hour++) {
                    boolean preferred = true;
                    for (int offset = 0; offset < session.getDuration(); offset++) {
                        if (!instructorPreferences.contains(new TimeSlot(day, hour + offset))) {
                            preferred = false;
                            break;
                        }
                    }
                    if (!preferred) continue;
                    TimeSlot slot = new TimeSlot(day, hour);
                    for (Room room : rooms) {
                        if (requiredRoom != null && room != requiredRoom) continue;
                        if (checker.checkHardConstraints(session, instructor, slot, room)) {
                            assign(session, room, slot);
                            return true;
                        }
                    }
                }
            }
        }

        // Finally use any valid slot; soft preferences never override hard constraints.
        for (String day : days) {
            for (int hour = 9; hour + session.getDuration() <= 17; hour++) {
                TimeSlot slot = new TimeSlot(day, hour);
                for (Room room : rooms) {
                    if (requiredRoom != null && room != requiredRoom) continue;
                    if (checker.checkHardConstraints(session, instructor, slot, room)) {
                        assign(session, room, slot);
                        if (preferredRequest != null) {
                            conflicts.addWarning("Soft preferred time not available for " + session.getId()
                                    + "; assigned at " + slot + " instead.");
                        }
                        addInstructorPreferenceWarning(session, instructor, slot);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void addInstructorPreferenceWarning(Session session, Instructor instructor, TimeSlot slot) {
        List<TimeSlot> preferences = instructor.getAvailableSlots();
        if (preferences == null || preferences.isEmpty()) return;
        for (int offset = 0; offset < session.getDuration(); offset++) {
            if (!preferences.contains(new TimeSlot(slot.getDay(), slot.getStartHour() + offset))) {
                conflicts.addWarning("Instructor preferred time not met for " + session.getId() + ".");
                return;
            }
        }
    }

    private void assign(Session session, Room room, TimeSlot slot) {
        session.setAssignedSlot(slot);
        session.setAssignedRoom(room);
        scheduled.add(session);
        checker.setScheduledSessions(scheduled);
        for (int offset = 0; offset < session.getDuration(); offset++) {
            timetable.assignSession(new TimeSlot(slot.getDay(), slot.getStartHour() + offset), session);
        }
    }

    private void recordUnassigned(Session session, String reason) {
        if (!unassignedObjects.contains(session)) unassignedObjects.add(session);
        conflicts.addConflict("Could not schedule " + session.getId() + ": " + reason);
        conflicts.addUnassignedSession(session.getId() + " (" + session.getSessionType() + ", "
                + session.getDuration() + " hour(s)): " + reason);
    }

    public boolean modifyAssignment(String sessionId, String day, int start, String roomId) {
        Session target = findScheduled(sessionId);
        if (target == null || day == null || roomId == null) return false;
        String normalizedDay = InputValidator.normalizeDay(day);
        if (!InputValidator.isWeekday(normalizedDay) || start < 9 || start > 16
                || start + target.getDuration() > 17) return false;

        Room newRoom = null;
        for (Room room : currentRooms) {
            if (room != null && room.getId().equalsIgnoreCase(roomId)) {
                newRoom = room;
                break;
            }
        }
        Instructor instructor = findInstructor(currentInstructors, target.getInstructorId());
        if (newRoom == null || instructor == null) return false;

        scheduled.remove(target);
        checker.setScheduledSessions(scheduled);
        TimeSlot newSlot = new TimeSlot(normalizedDay, start);
        boolean valid = checker.checkHardConstraints(target, instructor, newSlot, newRoom);
        if (valid) {
            timetable.removeSession(target);
            assign(target, newRoom, newSlot);
        } else {
            scheduled.add(target);
            checker.setScheduledSessions(scheduled);
        }
        return valid;
    }

    public boolean removeAssignment(String sessionId) {
        Session target = findScheduled(sessionId);
        if (target == null) return false;
        timetable.removeSession(target);
        scheduled.remove(target);
        target.setAssignedSlot(null);
        target.setAssignedRoom(null);
        if (!unassignedObjects.contains(target)) unassignedObjects.add(target);
        conflicts.addUnassignedSession(target.getId() + " (manually removed from timetable)");
        checker.setScheduledSessions(scheduled);
        return true;
    }

    private Session findScheduled(String id) {
        if (id == null) return null;
        for (Session session : scheduled) if (session.getId().equalsIgnoreCase(id)) return session;
        return null;
    }

    public Timetable getTimetable() { return timetable; }
    public ConflictManager getConflictManager() { return conflicts; }
    public List<Session> getUnassignedSessionObjects() { return unassignedObjects; }
    public List<Room> getRooms() { return currentRooms; }
}
