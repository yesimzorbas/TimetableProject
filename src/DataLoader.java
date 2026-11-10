import java.util.ArrayList;
import java.util.List;

public class DataLoader {
    private String filePath;
    private List<Course> courses;
    private List<Room> rooms;

    public DataLoader() {
        courses = new ArrayList<>();
        rooms = new ArrayList<>();
    }

    public List<Course> loadCourses() {
        return courses;
    }

    public List<Room> loadRooms() {
        return rooms;
    }

    public void loadData() {
        // TODO: implement input loading
    }

    public boolean validateData() {
        return true;
    }
}
