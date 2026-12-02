import java.util.ArrayList;
import java.util.List;

public class Scheduler {

    private Timetable timetable;
    private ConstraintChecker constraintChecker;
    private ConflictManager conflictManager;

    public Scheduler() {
        timetable = new Timetable();
        constraintChecker = new ConstraintChecker();
        conflictManager = new ConflictManager();
    }

    public boolean generateTimetable(
            List<Course> courses,
            List<Instructor> instructors) {

        if (courses == null || instructors == null) {
            return false;
        }

        List<Session> scheduledSessions = new ArrayList<>();

        constraintChecker.setScheduledSessions(scheduledSessions);

        conflictManager.clearConflicts();
        conflictManager.clearWarnings();
        conflictManager.clearInstructorSchedule();

        for (Course course : courses) {

            Instructor instructor = findInstructor(
                    instructors,
                    course.getInstructorId()
            );

            if (instructor == null) {
                conflictManager.addWarning(
                        "Instructor not found for course: "
                                + course.getCode()
                );

                continue;
            }

            int totalHours =
                    course.getTheoryHours() + course.getLabHours();

            for (int i = 0; i < totalHours; i++) {

                Session session = createSession(
                        course,
                        i
                );

                if (!tryScheduleSession(
                        session,
                        instructor,
                        scheduledSessions)) {

                    conflictManager.addConflict(
                            "Could not schedule course: "
                                    + course.getCode()
                    );
                }
            }
        }

        return conflictManager.getConflicts().isEmpty();
    }

    private Instructor findInstructor(
            List<Instructor> instructors,
            String instructorId) {

        for (Instructor instructor : instructors) {

            if (instructor.getId().equals(instructorId)) {
                return instructor;
            }
        }

        return null;
    }

    private Session createSession(
            Course course,
            int sessionNumber) {

        Session session = new Session();

        session.setId(
                course.getCode() + "-S" + (sessionNumber + 1)
        );

        session.setYearGroup(
                course.getYearGroup()
        );

        session.setInstructorId(
                course.getInstructorId()
        );

        session.setDuration(1);

        if (sessionNumber < course.getTheoryHours()) {
            session.setSessionType("THEORY");
        } else {
            session.setSessionType("LAB");
        }

        return session;
    }

    private boolean tryScheduleSession(
            Session session,
            Instructor instructor,
            List<Session> scheduledSessions) {

        String[] days = {
                "MON",
                "TUE",
                "WED",
                "THU",
                "FRI"
        };

        for (String day : days) {

            for (int hour = 9; hour < 17; hour++) {

                TimeSlot slot =
                        new TimeSlot(day, hour);

                boolean hardConstraintsOK =
                        constraintChecker.checkHardConstraints(
                                session,
                                instructor,
                                slot,
                                null
                        );

                if (!hardConstraintsOK) {
                    continue;
                }

                boolean instructorConflict =
                        conflictManager.checkInstructorConflict(
                                instructor,
                                slot
                        );

                if (instructorConflict) {
                    continue;
                }

                session.setAssignedSlot(slot);

                timetable.assignSession(
                        slot,
                        session
                );

                scheduledSessions.add(session);

                return true;
            }
        }

        return false;
    }

    public void processFixedSessions(List<Session> sessions) {

        if (sessions == null) {
            return;
        }

        for (Session session : sessions) {

            if (session.getAssignedSlot() != null) {

                timetable.assignSession(
                        session.getAssignedSlot(),
                        session
                );
            }
        }
    }

    public void tryScheduleSession(Session session) {

        if (session == null) {
            return;
        }

        String[] days = {
                "MON",
                "TUE",
                "WED",
                "THU",
                "FRI"
        };

        for (String day : days) {

            for (int hour = 9; hour < 17; hour++) {

                TimeSlot slot =
                        new TimeSlot(day, hour);

                if (constraintChecker.checkYearGroupConflict(
                        session,
                        slot)) {

                    session.setAssignedSlot(slot);

                    timetable.assignSession(
                            slot,
                            session
                    );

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