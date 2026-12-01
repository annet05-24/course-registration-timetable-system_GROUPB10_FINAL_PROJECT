package main.java.model;

import java.time.LocalTime;

// A course the student chooses outside their required courses
public class ElectiveCourse extends Course {

    // Electives can also run in the evening, so they are allowed until 20:00 (sample rule)
    private static final LocalTime EARLIEST_START = LocalTime.of(8, 0);
    private static final LocalTime LATEST_END = LocalTime.of(20, 0);

    public ElectiveCourse(String courseCode, String courseName, double units, int recommendedYear) {
        super(courseCode, courseName, units, recommendedYear);
    }

    @Override
    public String getCourseType() {
        return "Elective";
    }

    // Same idea as CoreCourse but with a later cut off, so an evening elective is accepted
    @Override
    public boolean validateSection(Section section) {
        if (!super.validateSection(section)) {
            return false;
        }
        for (TimeSlot session : section.getSessions()) {
            if (session.getStartTime().isBefore(EARLIEST_START) || session.getEndTime().isAfter(LATEST_END)) {
                return false;
            }
        }
        return true;
    }
}
