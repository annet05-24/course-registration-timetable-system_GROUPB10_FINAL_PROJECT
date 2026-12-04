package main.java.data;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import main.java.manager.CourseManager;
import main.java.model.Course;
import main.java.model.Registration;
import main.java.model.Section;
import main.java.model.Student;

public class DataStore {
    private String filePath;

    public DataStore(String filePath) {
        this.filePath = filePath;
    }

    public void saveData(CourseManager courseManager, Registration registration) throws IOException {
        if (filePath == null || registration == null) {
            return;
        }
        Path path = Path.of(filePath);
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            writer.write("STUDENT:" + registration.getStudent().getStudentId());
            writer.newLine();
            for (Section section : registration.getTimetable().getRegisteredSections()) {
                writer.write("SECTION:" + section.getCourse().getCourseCode() + ":" + section.getSectionId());
                writer.newLine();
            }
        }
    }

    public CourseManager loadCourses() {
        return new CourseManager();
    }

    public Registration loadRegistration(Student student, CourseManager courseManager, int semester)
            throws IOException {
        Registration registration = new Registration(student, String.valueOf(semester));
        if (filePath == null || courseManager == null) {
            return registration;
        }
        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            return registration;
        }
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("SECTION:")) {
                    String[] parts = line.split(":", 3);
                    if (parts.length == 3) {
                        Course course = courseManager.findCourse(parts[1]);
                        if (course != null) {
                            for (Section sec : course.getSections()) {
                                if (sec.getSectionId().equals(parts[2])) {
                                    registration.getTimetable().addSection(sec);
                                }
                            }
                        }
                    }
                }
            }
        }
        return registration;
    }
}