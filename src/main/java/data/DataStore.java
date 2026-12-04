package data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import manager.CourseManager;
import model.Course;
import model.Registration;
import model.Section;

// Saves the student's registered sections to registrations.txt and loads them back.
// Section IDs like "A" repeat across courses, so each line stores the course code too, e.g. "CS213,A".
public class DataStore {

    private static final Path FILE = Path.of("registrations.txt");

    public static void save(Registration registration) throws IOException {
        save(registration, FILE);
    }

    public static void load(Registration registration, CourseManager courseManager) throws IOException {
        load(registration, courseManager, FILE);
    }

    // One line per section: course code, a comma, then the section ID
    public static void save(Registration registration, Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Section section : registration.getTimetable().getRegisteredSections()) {
            lines.add(section.getCourse().getCourseCode() + "," + section.getSectionId());
        }
        Files.write(file, lines);
    }

    // Lines that are blank, badly formatted or point to a course or section that no longer
    // exists are skipped, so a damaged file cannot crash the app
    public static void load(Registration registration, CourseManager courseManager, Path file) throws IOException {
        if (!Files.exists(file)) {
            return;
        }
        for (String line : Files.readAllLines(file)) {
            String[] parts = line.split(",");
            if (parts.length != 2) {
                continue;
            }
            Section section = findSection(courseManager, parts[0].trim(), parts[1].trim());
            if (section != null) {
                registration.registerCourse(section);
            }
        }
    }

    private static Section findSection(CourseManager courseManager, String courseCode, String sectionId) {
        Course course = courseManager.findCourse(courseCode);
        if (course == null) {
            return null;
        }
        for (Section section : course.getSections()) {
            if (section.getSectionId().equals(sectionId)) {
                return section;
            }
        }
        return null;
    }
}
