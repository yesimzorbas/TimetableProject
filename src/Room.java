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

    public boolean isSuitableForSession(Session session) {
        return true;
    }

    public boolean isAvailableSlot(TimeSlot slot) {
        return true;
    }
}
