import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DataLoader {

    private List<Course> courses;
    private List<Instructor> instructors;
    private List<Room> rooms;

    public DataLoader() {
        courses = new ArrayList<>();
        instructors = new ArrayList<>();
        rooms = new ArrayList<>();
    }

    public List<Course> loadCourses() {
        String fileName = "data/courses.csv";
        courses.clear();

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {

            String line = br.readLine(); // header

            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",");

                if (parts.length != 7) {
                    System.out.println("Warning: Invalid course record skipped.");
                    continue;
                }

                try {
                    String code = parts[0].trim();
                    String title = parts[1].trim();
                    int yearGroup = Integer.parseInt(parts[2].trim());
                    String instructorId = parts[3].trim();
                    int theoryHours = Integer.parseInt(parts[4].trim());
                    int labHours = Integer.parseInt(parts[5].trim());
                    int students = Integer.parseInt(parts[6].trim());

                    if (yearGroup < 1 || yearGroup > 4 ||
                            theoryHours < 0 ||
                            labHours < 0 ||
                            students <= 0) {

                        System.out.println("Warning: Invalid course record skipped.");
                        continue;
                    }

                    courses.add(new Course(
                            code,
                            title,
                            yearGroup,
                            instructorId,
                            theoryHours,
                            labHours,
                            students
                    ));

                } catch (NumberFormatException e) {
                    System.out.println("Warning: Invalid course record skipped.");
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading courses file.");
        }

        return courses;
    }

    public List<Instructor> loadInstructors() {
        String fileName = "data/instructors.txt";
        instructors.clear();

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {

            String line;

            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(";");

                if (parts.length < 2) {
                    System.out.println("Warning: Invalid instructor record skipped.");
                    continue;
                }

                String id = parts[0].trim();
                String name = parts[1].trim();

                Instructor instructor = new Instructor(id, name);

                // parts[2] = unavailable slots
                // parts[3] = preferred/available slots

                if (parts.length >= 3 && !parts[2].trim().isEmpty()) {
                    addTimeSlots(
                            instructor.getUnavailableSlots(),
                            parts[2].trim()
                    );
                }

                if (parts.length >= 4 && !parts[3].trim().isEmpty()) {
                    addTimeSlots(
                            instructor.getAvailableSlots(),
                            parts[3].trim()
                    );
                }

                instructors.add(instructor);
            }

        } catch (IOException e) {
            System.out.println("Error reading instructors file.");
        }

        return instructors;
    }

    private void addTimeSlots(List<TimeSlot> slotList, String slotText) {

        String[] slots = slotText.split(",");

        for (String slot : slots) {

            slot = slot.trim();

            // Example: FRI09-12
            // Length = 8
            if (slot.length() < 8) {
                continue;
            }

            try {
                String day = slot.substring(0, 3);

                int startHour = Integer.parseInt(
                        slot.substring(3, 5)
                );

                int endHour = Integer.parseInt(
                        slot.substring(6, 8)
                );

                for (int hour = startHour; hour < endHour; hour++) {
                    slotList.add(new TimeSlot(day, hour));
                }

            } catch (NumberFormatException e) {
                System.out.println(
                        "Warning: Invalid time slot skipped: " + slot
                );
            }
        }
    }
}