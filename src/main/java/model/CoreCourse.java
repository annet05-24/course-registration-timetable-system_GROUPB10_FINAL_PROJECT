package main.java.model;

import java.time.LocalTime;

// A required course for the student's major
public class CoreCourse extends Course {

    // Core courses are only taught within normal teaching hours (sample rule)
    private static final LocalTime EARLIEST_START = LocalTime.of(8, 0);
    private static final LocalTime LATEST_END = LocalTime.of(17, 0);

    public CoreCourse(String courseCode, String courseName, double units, int recommendedYear) {
        super(courseCode, courseName, units, recommendedYear);
    }

    @Override
    public String getCourseType() {
        return "Core";
    }

    // Keeps the basic rule from Course, then rejects any session outside 8:00 to 17:00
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
