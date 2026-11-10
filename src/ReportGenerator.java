public class ReportGenerator {

    private Timetable timetable;
    private ConflictManager conflictManager;

    public ReportGenerator(Timetable timetable, ConflictManager conflictManager) {
        this.timetable = timetable;
        this.conflictManager = conflictManager;
    }

    public void exportTimetables() {
        // TODO: implement timetable export
    }

    public void exportUnscheduledReport() {
        // TODO: implement unscheduled-session report
    }
}
