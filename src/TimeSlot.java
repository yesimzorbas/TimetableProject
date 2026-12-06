
public class TimeSlot {

    private String day;
    private int startHour;

    public TimeSlot() {
    }

    public TimeSlot(String day, int startHour) {
        this.day = day;
        this.startHour = startHour;
    }

    public String getDay() {
        return day;
    }

    public int getStartHour() {
        return startHour;
    }

    public boolean overlapsWithOther(TimeSlot other) {
        if (other == null) {
            return false;
        }

        return this.day.equals(other.day)
                && this.startHour == other.startHour;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof TimeSlot)) {
            return false;
        }

        TimeSlot other = (TimeSlot) obj;

        return this.day.equals(other.day)
                && this.startHour == other.startHour;
    }

    @Override
    public int hashCode() {
        return 31 * day.hashCode() + startHour;
    }

    @Override
    public String toString() {
        return day + " " + String.format("%02d:00 - %02d:00",
                startHour, startHour + 1);
    }
}
