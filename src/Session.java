public class Session {
    private String id;
    private int duration;
    private String sessionType;
    private TimeSlot assignedSlot;
    private Room assignedRoom;
    private boolean isTheory;
    private boolean isLab;

    public Session() {
    }

    public boolean isTheory() {
        return isTheory;
    }

    public boolean isLab() {
        return isLab;
    }
}
