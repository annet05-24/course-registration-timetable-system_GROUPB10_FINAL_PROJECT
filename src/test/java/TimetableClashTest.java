import java.time.LocalTime;
import java.util.List;
import model.*;
import validation.ClashDetector;

// Tests for Role C: TimeSlot, Timetable and ClashDetector. Plain Java, no JUnit needed.
public class TimetableClashTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        overlappingSlotsClash();
        backToBackSlotsDoNotClash();
        differentDaysDoNotClash();
        slotInsideAnotherClashes();
        badTimeSlotIsRefused();
        timetableListCannotBeChangedFromOutside();
        sameSectionIsNotAddedTwice();
        sessionsForADayAreInTimeOrder();
        scheduleShowsTheCourseCode();
        clashDetectorFindsEveryConflict();
        clashDetectorReturnsEmptyWhenNothingClashes();

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
    }

    // TimeSlot

    static void overlappingSlotsClash() {
        TimeSlot a = slot("Mon", 9, 0, 10, 30);
        TimeSlot b = slot("Mon", 10, 0, 11, 30);
        check("9:00-10:30 and 10:00-11:30 on Monday clash", a.overlapsWith(b) && b.overlapsWith(a));
    }

    static void backToBackSlotsDoNotClash() {
        TimeSlot a = slot("Mon", 9, 0, 10, 30);
        TimeSlot b = slot("Mon", 10, 30, 12, 0);
        check("a slot starting as another ends does not clash", !a.overlapsWith(b));
    }

    static void differentDaysDoNotClash() {
        TimeSlot a = slot("Mon", 9, 0, 10, 30);
        TimeSlot b = slot("Tue", 9, 0, 10, 30);
        check("same time on different days does not clash", !a.overlapsWith(b));
    }

    static void slotInsideAnotherClashes() {
        TimeSlot a = slot("Wed", 8, 0, 12, 0);
        TimeSlot b = slot("Wed", 9, 0, 10, 0);
        check("a slot fully inside another clashes", a.overlapsWith(b));
    }

    static void badTimeSlotIsRefused() {
        boolean refused = false;
        try {
            slot("Mon", 11, 0, 10, 0);
        } catch (IllegalArgumentException e) {
            refused = true;
        }
        check("a slot that ends before it starts is refused", refused);
    }

    // Timetable

    static void timetableListCannotBeChangedFromOutside() {
        Timetable t = new Timetable();
        t.addSection(section("A-1", "AAA", "Mon", 9, 0, 10, 30));
        t.getRegisteredSections().clear();
        check("clearing the returned list leaves the timetable alone", t.getRegisteredSections().size() == 1);
    }

    static void sameSectionIsNotAddedTwice() {
        Timetable t = new Timetable();
        Section s = section("A-1", "AAA", "Mon", 9, 0, 10, 30);
        t.addSection(s);
        t.addSection(s);
        check("adding the same section twice keeps one copy", t.getRegisteredSections().size() == 1);
    }

    static void sessionsForADayAreInTimeOrder() {
        Timetable t = new Timetable();
        t.addSection(section("B-1", "BBB", "Mon", 13, 0, 14, 0));
        t.addSection(section("A-1", "AAA", "Mon", 9, 0, 10, 0));
        List<TimeSlot> monday = t.getSessionsForDay("Mon");
        check("Monday sessions come back earliest first",
                monday.size() == 2 && monday.get(0).getStartTime().equals(LocalTime.of(9, 0)));
    }

    static void scheduleShowsTheCourseCode() {
        Timetable t = new Timetable();
        t.addSection(section("A-1", "CS213", "Mon", 9, 0, 10, 30));
        List<String> lines = t.getScheduleForDay("Mon");
        check("weekly view line includes the course code", lines.size() == 1 && lines.get(0).startsWith("CS213"));
    }

    // ClashDetector

    static void clashDetectorFindsEveryConflict() {
        Timetable t = new Timetable();
        t.addSection(section("A-1", "AAA", "Mon", 9, 0, 10, 30));
        t.addSection(section("B-1", "BBB", "Mon", 11, 0, 12, 0));
        t.addSection(section("C-1", "CCC", "Tue", 9, 0, 10, 30));

        Section wide = section("D-1", "DDD", "Mon", 10, 0, 11, 30);
        List<Section> conflicts = new ClashDetector().findConflicts(wide, t);

        check("a section overlapping two others reports both", conflicts.size() == 2);
    }

    static void clashDetectorReturnsEmptyWhenNothingClashes() {
        Timetable t = new Timetable();
        t.addSection(section("A-1", "AAA", "Mon", 9, 0, 10, 30));

        Section free = section("B-1", "BBB", "Fri", 9, 0, 10, 30);
        check("no clash gives an empty list", new ClashDetector().findConflicts(free, t).isEmpty());
    }

    // Helpers that keep the tests short

    static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    static TimeSlot slot(String day, int startH, int startM, int endH, int endM) {
        return new TimeSlot(day, LocalTime.of(startH, startM), LocalTime.of(endH, endM), "Room 101", "Lecture");
    }

    static Section section(String id, String code, String day, int startH, int startM, int endH, int endM) {
        Course course = new CoreCourse(code, code + " sample course", 1.0, 2);
        Section s = new Section(id, "Cohort A", "Sample Lecturer", 1, course);
        s.addSession(slot(day, startH, startM, endH, endM));
        course.addSection(s);
        return s;
    }
}
