import java.util.ArrayList;
import java.util.List;

public class Course {
    private String code;
    private String title;
    private int yearGroup;
    private int theoryHours;
    private List<Session> sessions;
    private boolean requiresLab;

    public Course() {
        sessions = new ArrayList<>();
    }

    public List<Session> getSessions() {
        return sessions;
    }

    public boolean requiresLab() {
        return requiresLab;
    }
}
