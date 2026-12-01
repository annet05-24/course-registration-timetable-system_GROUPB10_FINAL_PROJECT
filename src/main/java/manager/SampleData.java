package main.java.manager;

import java.time.LocalTime;
import main.java.model.*;

// Sample courses, sections and a student for running the app. These are made up, not real Ashesi records.
public class SampleData {

    public static final String SEMESTER = "2026 Semester 1";

    public static Student createStudent() {
        return new Student("S001", "Sample Student", "Computer Science", 3, 5.0);
    }

    public static CourseManager createCourseManager() {
        CourseManager manager = new CourseManager();

        Course oop = new CoreCourse("CS213", "Object Oriented Programming", 1.0, 2);
        Course hardware = new CoreCourse("CS330", "Hardware and Systems Fundamentals", 1.0, 3);
        Course web = new CoreCourse("CS341", "Web Technologies", 1.0, 3);
        Course stats = new CoreCourse("MATH221", "Statistics", 1.0, 2);
        Course oopLab = new LabCourse("CS213L", "OOP Lab", 0.5, 2);
        Course venture = new ElectiveCourse("BUSA301", "New Venture Creation", 1.0, 3);

        Section s = newSection("CS213-A", oop);
        s.addSession(slot("Mon", 9, 0, 10, 30, "Room 101", "Lecture"));
        s.addSession(slot("Wed", 9, 0, 10, 30, "Room 101", "Lecture"));

        s = newSection("CS213-B", oop);
        s.addSession(slot("Tue", 13, 30, 15, 0, "Room 102", "Lecture"));
        s.addSession(slot("Thu", 13, 30, 15, 0, "Room 102", "Lecture"));

        // CS330-A overlaps CS213-A, and CS330-B starts exactly when CS213-A ends
        s = newSection("CS330-A", hardware);
        s.addSession(slot("Mon", 10, 0, 11, 30, "Room 204", "Lecture"));
        s.addSession(slot("Wed", 10, 0, 11, 30, "Room 204", "Lecture"));

        s = newSection("CS330-B", hardware);
        s.addSession(slot("Mon", 10, 30, 12, 0, "Room 204", "Lecture"));
        s.addSession(slot("Wed", 10, 30, 12, 0, "Room 204", "Lecture"));

        // An evening section, which a core course should not accept
        s = newSection("CS330-C", hardware);
        s.addSession(slot("Tue", 17, 30, 19, 0, "Room 204", "Lecture"));
        s.addSession(slot("Thu", 17, 30, 19, 0, "Room 204", "Lecture"));

        s = newSection("CS341-A", web);
        s.addSession(slot("Tue", 13, 30, 15, 0, "Room 210", "Lecture"));
        s.addSession(slot("Thu", 13, 30, 15, 0, "Room 210", "Lecture"));

        s = newSection("MATH221-A", stats);
        s.addSession(slot("Mon", 13, 30, 15, 0, "Room 301", "Lecture"));
        s.addSession(slot("Wed", 13, 30, 15, 0, "Room 301", "Lecture"));

        // CS213L-1 has no lab session, so LabCourse turns it down
        s = newSection("CS213L-1", oopLab);
        s.addSession(slot("Wed", 14, 0, 16, 0, "Room 101", "Lecture"));

        s = newSection("CS213L-2", oopLab);
        s.addSession(slot("Fri", 14, 0, 16, 0, "Lab 2", "Lab"));

        s = newSection("BUSA301-A", venture);
        s.addSession(slot("Tue", 9, 0, 10, 30, "Room 305", "Lecture"));
        s.addSession(slot("Thu", 9, 0, 10, 30, "Room 305", "Lecture"));

        // Evening elective: fine for an elective, unlike CS330-C
        s = newSection("BUSA301-B", venture);
        s.addSession(slot("Wed", 18, 0, 19, 30, "Room 305", "Lecture"));

        manager.addCourse(oop);
        manager.addCourse(hardware);
        manager.addCourse(web);
        manager.addCourse(stats);
        manager.addCourse(oopLab);
        manager.addCourse(venture);
        return manager;
    }

    private static Section newSection(String id, Course course) {
        Section section = new Section(id, "Cohort A", "Sample Lecturer", 1, course);
        course.addSection(section);
        return section;
    }

    private static TimeSlot slot(String day, int startH, int startM, int endH, int endM,
                                 String venue, String type) {
        return new TimeSlot(day, LocalTime.of(startH, startM), LocalTime.of(endH, endM), venue, type);
    }
}
