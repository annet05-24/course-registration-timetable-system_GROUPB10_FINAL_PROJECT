import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.List;
import data.DataStore;
import manager.CourseManager;
import model.*;

// Tests for saving and loading (DataStore) and for each course type's own section rule.
// Plain Java, no JUnit needed.
public class DataStoreAndRulesTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        saveAndLoadGivesBackTheSameSections();
        loadSkipsBadLines();
        loadWithNoFileDoesNothing();
        coreRejectsEveningSection();
        electiveAcceptsEveningSection();
        labNeedsALabSession();

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
    }

    // DataStore

    // Every course here has a section called "A", which is exactly the case that used to load the wrong course
    static void saveAndLoadGivesBackTheSameSections() throws Exception {
        CourseManager manager = catalogue();
        Registration before = new Registration(student(), "Sem 1");
        before.registerCourse(manager.findCourse("ECON101").getSections().get(0));
        before.registerCourse(manager.findCourse("MATH101").getSections().get(1));

        Path file = Files.createTempFile("registrations", ".txt");
        DataStore.save(before, file);

        Registration after = new Registration(student(), "Sem 1");
        DataStore.load(after, manager, file);

        check("saved file stores course code and section", Files.readAllLines(file).contains("ECON101,A"));
        check("loading restores the same two sections",
                names(after).equals(names(before)) && names(after).size() == 2);
        Files.deleteIfExists(file);
    }

    static void loadSkipsBadLines() throws Exception {
        Path file = Files.createTempFile("registrations", ".txt");
        Files.write(file, List.of("ECON101,A", "", "nonsense", "XX999,A", "MATH101,Z"));

        Registration reg = new Registration(student(), "Sem 1");
        DataStore.load(reg, catalogue(), file);

        check("bad or unknown lines are skipped, good ones load", names(reg).equals(List.of("ECON101-A")));
        Files.deleteIfExists(file);
    }

    static void loadWithNoFileDoesNothing() throws Exception {
        Registration reg = new Registration(student(), "Sem 1");
        DataStore.load(reg, catalogue(), Path.of("does-not-exist-" + System.nanoTime() + ".txt"));
        check("loading a missing file leaves the timetable empty", reg.getTimetable().getRegisteredSections().isEmpty());
    }

    // Polymorphism: each course type applies its own rule through validateSection()

    static void coreRejectsEveningSection() {
        Course core = new CoreCourse("CS213", "OOP", 1.0, 2);
        check("core course rejects a 17:30 to 19:00 section", !core.validateSection(section(core, "A", "Tue", 17, 30, 19, 0, "Lecture")));
    }

    static void electiveAcceptsEveningSection() {
        Course elective = new ElectiveCourse("BUSA301", "Venture", 1.0, 3);
        check("elective accepts a 18:00 to 19:30 section", elective.validateSection(section(elective, "B", "Wed", 18, 0, 19, 30, "Lecture")));
    }

    static void labNeedsALabSession() {
        Course lab = new LabCourse("PHYS202L", "Lab", 0.5, 2);
        check("lab rejects a section with only a lecture", !lab.validateSection(section(lab, "L1", "Wed", 14, 0, 16, 0, "Lecture")));
        check("lab accepts a section with a lab session", lab.validateSection(section(lab, "L2", "Fri", 14, 0, 16, 0, "Lab")));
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

    static Student student() {
        return new Student("S0001", "Sample Student", "Computer Science", 3, 18.0);
    }

    static List<String> names(Registration reg) {
        return reg.getTimetable().getRegisteredSections().stream()
                .map(s -> s.getCourse().getCourseCode() + "-" + s.getSectionId())
                .sorted().toList();
    }

    static CourseManager catalogue() {
        CourseManager manager = new CourseManager();
        Course econ = new CoreCourse("ECON101", "Economics", 3.0, 1);
        section(econ, "A", "Tue", 13, 0, 14, 30, "Lecture");
        section(econ, "B", "Mon", 14, 0, 15, 30, "Lecture");
        Course math = new CoreCourse("MATH101", "Mathematics", 3.0, 1);
        section(math, "A", "Mon", 10, 0, 11, 30, "Lecture");
        section(math, "B", "Tue", 8, 0, 9, 30, "Lecture");
        Course oop = new CoreCourse("CS213", "OOP", 3.0, 3);
        section(oop, "A", "Mon", 10, 0, 11, 30, "Lecture");
        manager.addCourse(econ);
        manager.addCourse(math);
        manager.addCourse(oop);
        return manager;
    }

    static Section section(Course course, String id, String day, int sh, int sm, int eh, int em, String type) {
        Section s = new Section(id, "Cohort A", "Sample Lecturer", 1, course);
        s.addSession(new TimeSlot(day, LocalTime.of(sh, sm), LocalTime.of(eh, em), "Room 101", type));
        course.addSection(s);
        return s;
    }
}
