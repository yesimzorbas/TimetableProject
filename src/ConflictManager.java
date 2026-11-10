import java.util.ArrayList;
import java.util.List;

public class ConflictManager {
    private List<String> conflicts;
    private List<String> warnings;

    public ConflictManager() {
        conflicts = new ArrayList<>();
        warnings = new ArrayList<>();
    }

    public void addConflict(String conflict) {
        conflicts.add(conflict);
    }

    public void addWarning(String warning) {
        warnings.add(warning);
    }

    public List<String> getConflicts() {
        return conflicts;
    }
}
