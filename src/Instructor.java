import java.util.ArrayList;
import java.util.List;

public class Instructor {
    private String id;
    private String name;
    private List<TimeSlot> unavailableSlots = new ArrayList<>();
    private List<TimeSlot> availableSlots = new ArrayList<>();

    public Instructor() { }
    public Instructor(String id, String name) { this.id = id; this.name = name; }
    public String getId() { return id; }
    public String getName() { return name; }
    public List<TimeSlot> getUnavailableSlots() { return unavailableSlots; }
    public List<TimeSlot> getAvailableSlots() { return availableSlots; }

    public boolean isAvailableSlot(TimeSlot slot) {
        if (slot == null || unavailableSlots.contains(slot)) return false;
        return true;
    }
    public boolean isAvailable(TimeSlot slot) { return isAvailableSlot(slot); }
}
