public class SpecialRequest {
    private String courseCode;
    private String requestType;
    private boolean isMandatory;
    private TimeSlot preferredTimeSlot;

    public SpecialRequest() {
    }

    public boolean isMandatory() {
        return isMandatory;
    }
}
