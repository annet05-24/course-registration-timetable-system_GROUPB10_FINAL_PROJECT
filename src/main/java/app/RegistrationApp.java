package main.java.app;

import main.java.model.Course;
import main.java.data.DataStore;
import main.java.manager.CourseManager;
import main.java.model.Registration;
import main.java.model.Section;

public class RegistrationApp {
    private CourseManager courseManager;
    private Registration registration;
    private DataStore dataStore;

    public RegistrationApp(CourseManager courseManager, Registration registration, DataStore dataStore) {
        this.courseManager = courseManager;
        this.registration = registration;
        this.dataStore = dataStore;
    }

    public void displayCourses() {
        System.out.println("=== Available Courses ===");
        for (Course course : courseManager.getAvailableCourses()) {
            System.out.println(course.getCourseCode() + " - " + course.getCourseName()
                    + " (" + course.getUnits() + " units, " + course.getCourseType() + ")");
        }
    }

    public void displaySections(main.java.model.Course course) {
        if (course == null) {
            return;
        }
        System.out.println("=== Sections for " + course.getCourseCode() + " ===");
        for (Section section : course.getSections()) {
            System.out.println("Section " + section.getSectionId()
                    + " | Cohort: " + section.getCohort()
                    + " | Lecturer: " + section.getLecturerName());
        }
    }

    public void displayTimetable() {
        System.out.println("=== Registered Sections (" + registration.getTimetable().getTotalUnits() + " units) ===");
        for (Section section : registration.getTimetable().getRegisteredSections()) {
            System.out.println(section.getCourse().getCourseCode() + " - " + section.getSectionId());
        }
    }

    public void displayMessage(String message) {
        System.out.println(message);
    }
}