
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DataLoader {

    private List<Course> courses;
    private List<Instructor> instructors;
    private List<Room> rooms;
    private List<SpecialRequest> specialRequests = new ArrayList<>();

    public DataLoader() {
        courses = new ArrayList<>();
        instructors = new ArrayList<>();
        rooms = new ArrayList<>();
    }

    // ==================== LOAD COURSES ====================

    public List<Course> loadCourses() {
        String fileName = "data/courses.csv";
        courses.clear();

        if (instructors.isEmpty()) {
            loadInstructors();
        }

        try (BufferedReader br =
                     new BufferedReader(new FileReader(fileName))) {

            String line;
            int lineNumber = 0;

            while ((line = br.readLine()) != null) {
                lineNumber++;

                line = line.replace("\uFEFF", "").trim();

                if (line.isEmpty()) {
                    continue;
                }

                if (line.toLowerCase().startsWith("code,")) {
                    continue;
                }

                String[] parts = line.split(",", -1);

                if (parts.length != 7) {
                    System.out.println(
                            "Invalid course at line " + lineNumber
                                    + ": " + line
                    );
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

                    if (code.isEmpty() || title.isEmpty()
                            || yearGroup < 1 || yearGroup > 4
                            || theoryHours < 0 || labHours < 0
                            || students <= 0) {

                        System.out.println(
                                "Invalid course at line " + lineNumber
                                        + ": " + line
                        );
                        continue;
                    }

                    if (!instructorExists(instructorId)) {
                        System.out.println(
                                "Instructor not found: " + instructorId
                        );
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
                    System.out.println(
                            "Invalid number at line " + lineNumber
                                    + ": " + line
                    );
                }
            }

        } catch (IOException e) {
            System.out.println(
                    "Error reading courses file: " + e.getMessage()
            );
        }

        return courses;
    }

    private boolean instructorExists(String instructorId) {
        if (instructorId == null) {
            return false;
        }

        for (Instructor instructor : instructors) {
            if (instructor != null
                    && instructor.getId() != null
                    && instructorId.equalsIgnoreCase(instructor.getId())) {
                return true;
            }
        }

        return false;
    }

    // ==================== LOAD INSTRUCTORS ====================

    public List<Instructor> loadInstructors() {
        String fileName = "data/instructors.txt";
        instructors.clear();

        try (BufferedReader br =
                     new BufferedReader(new FileReader(fileName))) {

            String line;

            while ((line = br.readLine()) != null) {

                line = line.replace("\uFEFF", "").trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split(";", -1);

                if (parts.length < 2) {
                    System.out.println(
                            "Warning: Invalid instructor record skipped."
                    );
                    continue;
                }

                String id = parts[0].trim();
                String name = parts[1].trim();

                if (id.isEmpty() || name.isEmpty()) {
                    continue;
                }

                Instructor instructor = new Instructor(id, name);

                if (parts.length >= 3 && !parts[2].trim().isEmpty()) {
                    String[] unavailableSlots =
                            parts[2].trim().split(",");

                    for (String slot : unavailableSlots) {
                        addTimeRange(
                                instructor.getUnavailableSlots(),
                                slot.trim()
                        );
                    }
                }

                if (parts.length >= 4 && !parts[3].trim().isEmpty()) {
                    String[] availableSlots =
                            parts[3].trim().split(",");

                    for (String slot : availableSlots) {
                        addTimeRange(
                                instructor.getAvailableSlots(),
                                slot.trim()
                        );
                    }
                }

                instructors.add(instructor);
            }

        } catch (IOException e) {
            System.out.println(
                    "Error reading instructors file: " + e.getMessage()
            );
        }

        return instructors;
    }

    // ==================== LOAD ROOMS ====================

    public List<Room> loadRooms() {
        String fileName = "data/rooms.csv";
        rooms.clear();

        try (BufferedReader br =
                     new BufferedReader(new FileReader(fileName))) {

            String line;
            boolean firstLine = true;

            while ((line = br.readLine()) != null) {

                line = line.replace("\uFEFF", "").trim();

                if (line.isEmpty()) {
                    continue;
                }

                if (firstLine) {
                    firstLine = false;

                    if (line.toLowerCase().startsWith("id,")) {
                        continue;
                    }
                }

                String[] parts = line.split(",", -1);

                if (parts.length < 3) {
                    System.out.println(
                            "Warning: Invalid room record skipped."
                    );
                    continue;
                }

                try {
                    String id = parts[0].trim();
                    String type = parts[1].trim();
                    int capacity = Integer.parseInt(parts[2].trim());

                    if (id.isEmpty() || type.isEmpty() || capacity <= 0) {
                        continue;
                    }

                    Room room = new Room(id, type, capacity);

                    if (parts.length >= 4
                            && !parts[3].trim().isEmpty()) {

                        String[] unavailableSlots =
                                parts[3].trim().split(";");

                        for (String slot : unavailableSlots) {
                            addTimeRange(
                                    room.getUnavailableSlots(),
                                    slot.trim()
                            );
                        }
                    }

                    rooms.add(room);

                } catch (NumberFormatException e) {
                    System.out.println(
                            "Warning: Invalid room capacity skipped."
                    );
                }
            }

        } catch (IOException e) {
            System.out.println(
                    "Error reading rooms file: " + e.getMessage()
            );
        }

        return rooms;
    }


    public List<SpecialRequest> loadSpecialRequests() {
        specialRequests.clear();
        try (BufferedReader br = new BufferedReader(new FileReader("data/constraints.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#") || line.toLowerCase().startsWith("coursecode,")) continue;
                String[] p = line.split(",", -1);
                if (p.length < 4) { System.out.println("Invalid special request skipped: " + line); continue; }
                String code = p[0].trim();
                String type = p[1].trim().toUpperCase();
                String value = p[2].trim();
                boolean mandatory = p[3].trim().equalsIgnoreCase("MANDATORY") || p[3].trim().equalsIgnoreCase("TRUE");
                if (!code.isEmpty() && !type.isEmpty() && !value.isEmpty())
                    specialRequests.add(new SpecialRequest(code, type, value, mandatory));
            }
        } catch (IOException e) {
            System.out.println("Could not read constraints.txt: " + e.getMessage());
        }
        return specialRequests;
    }

    public List<SpecialRequest> getSpecialRequests() { return specialRequests; }

    // ==================== TIME RANGE HELPER ====================

    private void addTimeRange(List<TimeSlot> list, String slot) {

        if (slot == null || slot.length() < 8) {
            return;
        }

        try {
            String day = slot.substring(0, 3).toUpperCase();

            int startHour = Integer.parseInt(
                    slot.substring(3, 5)
            );

            int endHour = Integer.parseInt(
                    slot.substring(6, 8)
            );

            if (startHour < 0 || endHour > 24
                    || startHour >= endHour) {
                return;
            }

            for (int hour = startHour; hour < endHour; hour++) {
                list.add(new TimeSlot(day, hour));
            }

        } catch (Exception e) {
            System.out.println(
                    "Warning: Invalid time slot skipped: " + slot
            );
        }
    }
}
