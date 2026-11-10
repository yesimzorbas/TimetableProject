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

    public boolean isAvailableSlot(TimeSlot slot) {
        return true;
    }

    public boolean isAvailable(TimeSlot slot) {
        return isAvailableSlot(slot);
    }
}
