public class SpecialRequest {
    private String courseCode;
    private String requestType;
    private String value;
    private boolean mandatory;

    public SpecialRequest() { }

    public SpecialRequest(String courseCode, String requestType, String value, boolean mandatory) {
        this.courseCode = courseCode;
        this.requestType = requestType == null ? "" : requestType.trim().toUpperCase();
        this.value = value == null ? "" : value.trim();
        this.mandatory = mandatory;
    }

    public String getCourseCode() { return courseCode; }
    public String getRequestType() { return requestType; }
    public String getValue() { return value; }
    public boolean isMandatory() { return mandatory; }

    public String getSessionId() {
        if (courseCode == null) return "";
        String c = courseCode.trim();
        if (c.endsWith("-T") || c.endsWith("-L")) return c;
        return c;
    }
}
