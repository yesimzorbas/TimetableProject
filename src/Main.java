import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        DataLoader dataLoader = new DataLoader();

        List<Course> courses = dataLoader.loadCourses();
        List<Instructor> instructors = dataLoader.loadInstructors();

        System.out.println("Courses loaded: " + courses.size());
        System.out.println("Instructors loaded: " + instructors.size());

        // --------------------------------------------------
        // 1. Instructor Availability Test
        // --------------------------------------------------

        System.out.println();
        System.out.println("Instructor Availability Test:");

        Instructor instructor = instructors.get(0);

        ConstraintChecker checker = new ConstraintChecker();

        TimeSlot unavailableSlot =
                new TimeSlot("FRI", 9);

        TimeSlot availableSlot =
                new TimeSlot("MON", 9);

        boolean unavailableResult =
                checker.checkInstructorAvailability(
                        instructor,
                        unavailableSlot
                );

        boolean availableResult =
                checker.checkInstructorAvailability(
                        instructor,
                        availableSlot
                );

        System.out.println(
                "FRI 09 availability: "
                        + unavailableResult
        );

        System.out.println(
                "MON 09 availability: "
                        + availableResult
        );

        // --------------------------------------------------
        // 2. Scheduler Test
        // --------------------------------------------------

        System.out.println();
        System.out.println("Scheduler Test:");

        Scheduler scheduler = new Scheduler();

        boolean result =
                scheduler.generateTimetable(
                        courses,
                        instructors
                );

        System.out.println(
                "Timetable generated: "
                        + result
        );

        System.out.println();
        System.out.println("Scheduled Sessions:");

        for (Session session :
                scheduler.getTimetable()
                        .getAssignments()
                        .values()) {

            System.out.println(
                    session.getId()
                            + " | Year: "
                            + session.getYearGroup()
                            + " | Instructor: "
                            + session.getInstructorId()
                            + " | Slot: "
                            + session.getAssignedSlot().getDay()
                            + " "
                            + session.getAssignedSlot().getStartHour()
            );
        }

        // --------------------------------------------------
        // 3. Conflict Tests
        // --------------------------------------------------

        System.out.println();
        System.out.println("Conflict Tests:");

        // Instructor conflict test
        ConflictManager conflictManager =
                new ConflictManager();

        TimeSlot testSlot =
                new TimeSlot("MON", 9);

        boolean firstAssignment =
                conflictManager.checkInstructorConflict(
                        instructor,
                        testSlot
                );

        boolean secondAssignment =
                conflictManager.checkInstructorConflict(
                        instructor,
                        testSlot
                );

        System.out.println(
                "First instructor assignment: "
                        + (firstAssignment
                        ? "CONFLICT"
                        : "OK")
        );

        System.out.println(
                "Second instructor assignment: "
                        + (secondAssignment
                        ? "CONFLICT DETECTED"
                        : "OK")
        );

        // Year group conflict test
        List<Session> testSessions =
                new ArrayList<>();

        ConstraintChecker yearChecker =
                new ConstraintChecker();

        yearChecker.setScheduledSessions(
                testSessions
        );

        Session session1 = new Session();
        session1.setId("TEST-S1");
        session1.setYearGroup(2);
        session1.setAssignedSlot(testSlot);

        Session session2 = new Session();
        session2.setId("TEST-S2");
        session2.setYearGroup(2);

        testSessions.add(session1);

        boolean yearConflict =
                yearChecker.checkYearGroupConflict(
                        session2,
                        testSlot
                );

        System.out.println(
                "Same year group, same slot: "
                        + (yearConflict
                        ? "NO CONFLICT"
                        : "CONFLICT DETECTED")
        );

        // --------------------------------------------------
        // 4. Summary
        // --------------------------------------------------

        System.out.println();
        System.out.println("Test Summary:");

        System.out.println(
                "Instructor unavailable slot rejected: "
                        + (!unavailableResult)
        );

        System.out.println(
                "Instructor conflict detected: "
                        + secondAssignment
        );

        System.out.println(
                "Year group conflict detected: "
                        + (!yearConflict)
        );
    }
}