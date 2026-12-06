
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Scheduler {

    private Timetable timetable = new Timetable();
    private ConstraintChecker constraintChecker = new ConstraintChecker();
    private ConflictManager conflictManager = new ConflictManager();

    private final String[] days = {"MON", "TUE", "WED", "THU", "FRI"};

    public boolean generateTimetable(
            List<Course> courses, List<Instructor> instructors) {
        return generateTimetable(courses, instructors, new ArrayList<Room>());
    }

    public boolean generateTimetable(
            List<Course> courses,
            List<Instructor> instructors,
            List<Room> rooms) {

        if (courses == null || instructors == null || rooms == null) {
            return false;
        }

        timetable = new Timetable();

        List<Session> scheduled = new ArrayList<>();
        constraintChecker.setScheduledSessions(scheduled);

        conflictManager.clearConflicts();
        conflictManager.clearWarnings();
        conflictManager.clearUnassignedSessions();
        conflictManager.clearInstructorSchedule();

        for (Course course : courses) {

            Instructor instructor =
                    findInstructor(instructors, course.getInstructorId());

            if (instructor == null) {
                conflictManager.addWarning(
                        "Instructor not found for course "
                                + course.getCode() + ": "
                                + course.getInstructorId());
                continue;
            }

            if (course.getTheoryHours() > 0) {
                Session theory =
                        createSession(course, "THEORY", course.getTheoryHours());

                if (!tryScheduleBlock(theory, instructor, rooms, scheduled)) {
                    recordUnassigned(theory);
                }
            }

            if (course.getLabHours() > 0) {
                Session lab =
                        createSession(course, "LAB", course.getLabHours());

                if (!tryScheduleBlock(lab, instructor, rooms, scheduled)) {
                    recordUnassigned(lab);
                }
            }
        }

        return conflictManager.getUnassignedSessions().isEmpty()
                && conflictManager.getWarnings().isEmpty();
    }

    private Instructor findInstructor(
            List<Instructor> list, String id) {

        if (id == null) return null;

        for (Instructor instructor : list) {
            if (instructor != null
                    && id.equalsIgnoreCase(instructor.getId())) {
                return instructor;
            }
        }

        return null;
    }

    private Session createSession(
            Course course, String type, int duration) {

        Session session = new Session();

        session.setId(course.getCode()
                + (type.equals("LAB") ? "-L" : "-T"));

        session.setYearGroup(course.getYearGroup());
        session.setInstructorId(course.getInstructorId());
        session.setStudents(course.getStudents());
        session.setSessionType(type);
        session.setDuration(duration);

        return session;
    }

    private boolean tryScheduleBlock(
            Session session,
            Instructor instructor,
            List<Room> rooms,
            List<Session> scheduled) {

        if (rooms.isEmpty()) return false;

        int duration = session.getDuration();

        if (duration <= 0 || duration > 8) return false;

        // Önce en az ders yükü olan günleri dene.
        List<String> orderedDays = getDaysByLoad(scheduled);

        for (String day : orderedDays) {

            for (int start = 9; start + duration <= 17; start++) {

                for (Room room : rooms) {

                    if (room == null
                            || !room.isSuitableForSession(session)) {
                        continue;
                    }

                    boolean fits = true;

                    for (int offset = 0;
                         offset < duration && fits;
                         offset++) {

                        TimeSlot slot =
                                new TimeSlot(day, start + offset);

                        if (!instructor.isAvailableSlot(slot)
                                || !room.isAvailableSlot(slot)) {
                            fits = false;
                            break;
                        }

                        for (Session old : scheduled) {

                            if (old == null) continue;

                            if (sameHour(old, day, start + offset)) {

                                boolean sameYear =
                                        old.getYearGroup()
                                                == session.getYearGroup();

                                boolean sameInstructor =
                                        Objects.equals(
                                                old.getInstructorId(),
                                                session.getInstructorId());

                                boolean sameRoom =
                                        old.getAssignedRoom() != null
                                                && Objects.equals(
                                                old.getAssignedRoom().getId(),
                                                room.getId());

                                if (sameYear || sameInstructor || sameRoom) {
                                    fits = false;
                                    break;
                                }
                            }
                        }
                    }

                    if (!fits) continue;

                    session.setAssignedSlot(new TimeSlot(day, start));
                    session.setAssignedRoom(room);

                    scheduled.add(session);

                    for (int offset = 0; offset < duration; offset++) {
                        timetable.assignSession(
                                new TimeSlot(day, start + offset), session);
                    }

                    return true;
                }
            }
        }

        return false;
    }

    // Günleri mevcut ders yüküne göre sırala.
    private List<String> getDaysByLoad(List<Session> scheduled) {

        List<String> ordered = new ArrayList<>();

        for (String day : days) {
            ordered.add(day);
        }

        ordered.sort((day1, day2) -> {
            int load1 = getDayLoad(day1, scheduled);
            int load2 = getDayLoad(day2, scheduled);
            return Integer.compare(load1, load2);
        });

        return ordered;
    }

    // Bir gündeki toplam ders saatini hesapla.
    private int getDayLoad(String day, List<Session> scheduled) {

        int total = 0;

        for (Session session : scheduled) {

            if (session == null || session.getAssignedSlot() == null) {
                continue;
            }

            if (day.equals(session.getAssignedSlot().getDay())) {
                total += session.getDuration();
            }
        }

        return total;
    }

    private boolean sameHour(
            Session session, String day, int hour) {

        TimeSlot slot = session.getAssignedSlot();

        return slot != null
                && slot.getDay().equals(day)
                && hour >= slot.getStartHour()
                && hour < slot.getStartHour() + session.getDuration();
    }

    private void recordUnassigned(Session session) {

        conflictManager.addConflict(
                "Could not schedule: " + session.getId());

        conflictManager.addUnassignedSession(
                "Unassigned " + session.getId()
                        + " (" + session.getSessionType()
                        + ", " + session.getDuration()
                        + " consecutive hour(s), "
                        + session.getStudents()
                        + " students): no suitable consecutive slot found.");
    }

    public void processFixedSessions(List<Session> sessions) {

        if (sessions == null) return;

        for (Session session : sessions) {

            if (session != null && session.getAssignedSlot() != null) {

                for (int i = 0;
                     i < Math.max(1, session.getDuration());
                     i++) {

                    timetable.assignSession(
                            new TimeSlot(
                                    session.getAssignedSlot().getDay(),
                                    session.getAssignedSlot().getStartHour() + i),
                            session);
                }
            }
        }
    }

    public void tryScheduleSession(Session session) {

        if (session == null) return;

        for (String day : days) {

            for (int hour = 9; hour < 17; hour++) {

                TimeSlot slot = new TimeSlot(day, hour);

                if (constraintChecker.checkYearGroupConflict(
                        session, slot)) {

                    session.setAssignedSlot(slot);
                    timetable.assignSession(slot, session);
                    return;
                }
            }
        }
    }

    public Timetable getTimetable() {
        return timetable;
    }

    public ConflictManager getConflictManager() {
        return conflictManager;
    }
}
