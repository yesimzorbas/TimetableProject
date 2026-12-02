import java.util.ArrayList;
import java.util.List;

public class Instructor {

    private String id;
    private String name;
    private List<TimeSlot> unavailableSlots;
    private List<TimeSlot> availableSlots;

    public Instructor() {
        unavailableSlots = new ArrayList<>();
        availableSlots = new ArrayList<>();
    }

    public Instructor(String id, String name) {
        this.id = id;
        this.name = name;
        this.unavailableSlots = new ArrayList<>();
        this.availableSlots = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<TimeSlot> getUnavailableSlots() {
        return unavailableSlots;
    }

    public List<TimeSlot> getAvailableSlots() {
        return availableSlots;
    }

    public boolean isAvailableSlot(TimeSlot slot) {
        return !unavailableSlots.contains(slot);
    }

    public boolean isAvailable(TimeSlot slot) {
        return isAvailableSlot(slot);
    }
}