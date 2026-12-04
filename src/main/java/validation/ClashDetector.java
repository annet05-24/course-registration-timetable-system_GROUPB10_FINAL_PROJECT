package main.java.validation;

import java.util.ArrayList;
import java.util.List;
import main.java.model.Section;
import main.java.model.TimeSlot;
import main.java.model.Timetable;

public class ClashDetector {

    public List<Section> findConflicts(Section section, Timetable timetable) {
        List<Section> conflicts = new ArrayList<>();
        if (section == null || timetable == null) {
            return conflicts;
        }

        List<TimeSlot> candidateSlots = section.getSessions();
        List<Section> registeredSections = timetable.getRegisteredSections();
        if (candidateSlots == null || candidateSlots.isEmpty()
                || registeredSections == null || registeredSections.isEmpty()) {
            return conflicts;
        }

        for (Section existing : registeredSections) {
            if (existing != null && hasOverlap(existing.getSessions(), candidateSlots)) {
                conflicts.add(existing);
            }
        }
        return conflicts;
    }

    public List<Section> findConflicts(Timetable timetable, Section section) {
        return findConflicts(section, timetable);
    }

    public boolean detectClash(Timetable timetable, Section section) {
        return !findConflicts(section, timetable).isEmpty();
    }

    public boolean detectClash(Section section, Timetable timetable) {
        return !findConflicts(section, timetable).isEmpty();
    }

    private boolean hasOverlap(List<TimeSlot> existingSlots, List<TimeSlot> candidateSlots) {
        if (existingSlots == null || existingSlots.isEmpty()) {
            return false;
        }
        for (TimeSlot existingSlot : existingSlots) {
            if (existingSlot == null) {
                continue;
            }
            for (TimeSlot candidateSlot : candidateSlots) {
                if (candidateSlot != null && existingSlot.overlapsWith(candidateSlot)) {
                    return true;
                }
            }
        }
        return false;
    }
}