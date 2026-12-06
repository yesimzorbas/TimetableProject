import java.util.ArrayList;
import java.util.List;

public class Room {

    private String id;
    private String roomType;
    private int capacity;
    private List<TimeSlot> unavailableSlots;

    public Room() {
        unavailableSlots = new ArrayList<>();
    }

    public Room(String id, String roomType, int capacity) {
        this.id = id;
        this.roomType = roomType;
        this.capacity = capacity;
        this.unavailableSlots = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public List<TimeSlot> getUnavailableSlots() {
        return unavailableSlots;
    }

    public void setUnavailableSlots(List<TimeSlot> unavailableSlots) {
        this.unavailableSlots = unavailableSlots;
    }

    public boolean isSuitableForSession(Session session) {
        if (session == null) return false;

        if (capacity < session.getStudents()) {
            return false;
        }

        if (session.getSessionType().equalsIgnoreCase("LAB")) {
            return roomType.equalsIgnoreCase("LAB");
        }

        if (session.getSessionType().equalsIgnoreCase("THEORY")) {
            return roomType.equalsIgnoreCase("CLASSROOM");
        }

        return false;
    }

    public boolean isAvailableSlot(TimeSlot slot) {
        return slot != null && !unavailableSlots.contains(slot);
    }
}
