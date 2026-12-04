
package main.java.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import main.java.manager.CourseManager;
import main.java.model.Registration;
import main.java.model.Section;

public class DataStore {

    private static final Path FILE = Path.of("registrations.txt");

    // Save registered section IDs
    public static void save(Registration registration) throws IOException {
        List<String> sectionIDs = new ArrayList<>();

        for (Section section : registration.getTimetable().getRegisteredSections()) {
            sectionIDs.add(section.getSectionID());
        }

        Files.write(FILE, sectionIDs);
    }

    // Load saved sections
    public static void load(Registration registration, CourseManager courseManager)
            throws IOException {

        if (!Files.exists(FILE)) {
            return;
        }

        for (String sectionID : Files.readAllLines(FILE)) {
            Section section = courseManager.findSection(sectionID.trim());

            if (section != null) {
                registration.registerCourse(section);
            }
        }
    }
}
