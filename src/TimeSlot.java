public class TimeSlot {
    private String day;
    private int startHour;

    public TimeSlot() {
    }

    public boolean overlapsWithOther(TimeSlot other) {
        return false;
    }
}
