import java.util.ArrayList;
import java.util.List;

public class Course {
    private String code;
    private String title;
    private int yearGroup;
    private int theoryHours;
    private List<Session> sessions;
    private boolean requiresLab;
    private String instructorId;
    private int labHours;
    private int students;

    public Course() {
        sessions = new ArrayList<>();
    }

    public Course(String code, String title, int yearGroup, String instructorId,
                  int theoryHours, int labHours, int students) {
        this.code = code;
        this.title = title;
        this.yearGroup = yearGroup;
        this.instructorId = instructorId;
        this.theoryHours = theoryHours;
        this.labHours = labHours;
        this.students = students;
        this.requiresLab = labHours > 0;
        this.sessions = new ArrayList<>();
    }

    public List<Session> getSessions() {
        return sessions;
    }

    public boolean requiresLab() {
        return requiresLab;
    }
}