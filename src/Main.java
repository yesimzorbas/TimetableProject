import java.util.List;

public class Main {

    public static void main(String[] args) {

        DataLoader dataLoader = new DataLoader();

        List<Course> courses = dataLoader.loadCourses();
        System.out.println("Courses loaded: " + courses.size());

        List<Instructor> instructors = dataLoader.loadInstructors();
        System.out.println("Instructors loaded: " + instructors.size());

        for (Instructor instructor : instructors) {
            System.out.println(
                    instructor.getId() + " - " +
                            instructor.getName() +
                            " | Unavailable: " +
                            instructor.getUnavailableSlots().size() +
                            " | Available: " +
                            instructor.getAvailableSlots().size()
            );
        }

        // Availability test
        Instructor instructor = instructors.get(0);

        TimeSlot unavailableSlot = new TimeSlot("FRI", 9);
        TimeSlot availableSlot = new TimeSlot("MON", 9);

        System.out.println();
        System.out.println("Availability test for " + instructor.getId());

        System.out.println(
                "FRI 09 available: " +
                        instructor.isAvailable(unavailableSlot)
        );

        System.out.println(
                "MON 09 available: " +
                        instructor.isAvailable(availableSlot)
        );
    }
}