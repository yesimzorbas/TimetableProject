import java.util.ArrayList;
import java.util.List;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class DataLoader {
    private String filePath;
    private List<Course> courses;
    private List<Room> rooms;

    public DataLoader() {
        courses = new ArrayList<>();
        rooms = new ArrayList<>();
    }

    public List<Course> loadCourses() {
        String fileName = "data/courses.csv";

        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;

            // İlk satır başlık olduğu için atlıyoruz
            br.readLine();

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");

                if (data.length != 7) {
                    System.out.println("Warning: Invalid course record skipped.");
                    continue;
                }

                try {
                    String code = data[0].trim();
                    String title = data[1].trim();
                    int yearGroup = Integer.parseInt(data[2].trim());
                    String instructorId = data[3].trim();
                    int theoryHours = Integer.parseInt(data[4].trim());
                    int labHours = Integer.parseInt(data[5].trim());
                    int students = Integer.parseInt(data[6].trim());

                    if (yearGroup < 1 || yearGroup > 4 ||
                            theoryHours < 0 ||
                            labHours < 0 ||
                            students <= 0) {

                        System.out.println("Warning: Invalid course record skipped.");
                        continue;
                    }

                    Course course = new Course(
                            code,
                            title,
                            yearGroup,
                            instructorId,
                            theoryHours,
                            labHours,
                            students
                    );

                    courses.add(course);

                } catch (NumberFormatException e) {
                    System.out.println("Warning: Invalid course record skipped.");
                }
            }

        } catch (IOException e) {
            System.out.println("Error: Could not read courses.csv");
        }

        return courses;
    }

    public List<Room> loadRooms() {
        return rooms;
    }

    public void loadData() {
        loadCourses();
    }

    public boolean validateData() {
        return true;
    }
}