import java.util.List;

public class InputValidator {
    public boolean validateRoom(String id, String type, String capacityText) {
        if (id == null || id.trim().isEmpty() || type == null) return false;
        String normalized = type.trim().toUpperCase();
        if (!normalized.equals("CLASSROOM") && !normalized.equals("LECTURE")
                && !normalized.equals("LAB") && !normalized.equals("LABORATORY")) return false;
        try { return Integer.parseInt(capacityText.trim()) > 0; }
        catch (Exception e) { return false; }
    }

    public boolean validateCourse(String code, String title, String yearText, String instructorId,
                                  String theoryText, String labText, String studentsText,
                                  List<Instructor> instructors) {
        if (code == null || code.trim().isEmpty() || title == null || title.trim().isEmpty()) return false;
        try {
            int year = Integer.parseInt(yearText.trim());
            int theory = Integer.parseInt(theoryText.trim());
            int lab = Integer.parseInt(labText.trim());
            int students = Integer.parseInt(studentsText.trim());
            if (year < 1 || year > 4 || theory < 0 || lab < 0 || students <= 0) return false;
        } catch (Exception e) { return false; }
        if (instructors == null) return false;
        for (Instructor instructor : instructors)
            if (instructor.getId().equalsIgnoreCase(instructorId.trim())) return true;
        return false;
    }

    public boolean validateTime(String day, String hourText) {
        try {
            String d = normalizeDay(day);
            int h = Integer.parseInt(hourText.trim());
            return isWeekday(d) && h >= 9 && h <= 16;
        } catch (Exception e) { return false; }
    }

    static String normalizeDay(String value) {
        String d = value.trim().toUpperCase();
        if (d.startsWith("MON")) return "MON";
        if (d.startsWith("TUE")) return "TUE";
        if (d.startsWith("WED")) return "WED";
        if (d.startsWith("THU")) return "THU";
        if (d.startsWith("FRI")) return "FRI";
        return d;
    }

    static boolean isWeekday(String d) {
        return d.equals("MON") || d.equals("TUE") || d.equals("WED")
                || d.equals("THU") || d.equals("FRI");
    }
}
