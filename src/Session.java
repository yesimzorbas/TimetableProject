
public class Session {

    private String id;
    private int duration;
    private String sessionType;
    private TimeSlot assignedSlot;
    private Room assignedRoom;
    private boolean isTheory;
    private boolean isLab;
    private int yearGroup;
    private String instructorId;
    private int students;

    public Session() {
    }

    public boolean isTheory() {
        return isTheory;
    }

    public boolean isLab() {
        return isLab;
    }

    public int getYearGroup() {
        return yearGroup;
    }

    public void setYearGroup(int yearGroup) {
        this.yearGroup = yearGroup;
    }

    public String getInstructorId() {
        return instructorId;
    }

    public void setInstructorId(String instructorId) {
        this.instructorId = instructorId;
    }

    public TimeSlot getAssignedSlot() {
        return assignedSlot;
    }

    public void setAssignedSlot(TimeSlot assignedSlot) {
        this.assignedSlot = assignedSlot;
    }

    public Room getAssignedRoom() {
        return assignedRoom;
    }

    public void setAssignedRoom(Room assignedRoom) {
        this.assignedRoom = assignedRoom;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getSessionType() {
        return sessionType;
    }

    public void setSessionType(String sessionType) {
        this.sessionType = sessionType;
        this.isLab = "LAB".equalsIgnoreCase(sessionType);
        this.isTheory = "THEORY".equalsIgnoreCase(sessionType);
    }

    public int getStudents() {
        return students;
    }

    public void setStudents(int students) {
        this.students = students;
    }
}
