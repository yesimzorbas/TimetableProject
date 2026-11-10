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

    public boolean generateTimetable() {
        // TODO: implement scheduling algorithm
        return true;
    }

    public void processFixedSessions(List<Session> sessions) {
        // TODO: process mandatory fixed-time sessions
    }

    public void tryScheduleSession(Session session) {
        // TODO: try valid time slots and rooms
    }
}
