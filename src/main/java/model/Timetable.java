package main.java.model;

import java.util.ArrayList;

// The sections a student is registered for in one semester. Registration owns one of these.
public class Timetable {

    private ArrayList<Section> registeredSections;

    public Timetable() {
        registeredSections = new ArrayList<>();
    }

    // Returns a copy so other classes can read the timetable but can only change it through addSection and removeSection
    public ArrayList<Section> getRegisteredSections() {
        return new ArrayList<>(registeredSections);
    }

    // Ignores a null section or one that is already in the timetable
    public void addSection(Section section) {
        if (section != null && !registeredSections.contains(section)) {
            registeredSections.add(section);
        }
    }

    public void removeSection(Section section) {
        registeredSections.remove(section);
    }

    // Courses are compared by code, so a student cannot hold two sections of the same course
    public boolean hasCourse(Course course) {
        for (Section section : registeredSections) {
            if (section.getCourse().getCourseCode().equals(course.getCourseCode())) {
                return true;
            }
        }
        return false;
    }

    public double getTotalUnits() {
        double total = 0;
        for (Section section : registeredSections) {
            total += section.getCourse().getUnits();
        }
        return total;
    }

    // All sessions on one day, earliest first
    public ArrayList<TimeSlot> getSessionsForDay(String day) {
        ArrayList<TimeSlot> dailySessions = new ArrayList<>();
        for (Section section : registeredSections) {
            for (TimeSlot session : section.getSessions()) {
                if (session.getDay().equalsIgnoreCase(day)) {
                    dailySessions.add(session);
                }
            }
        }
        dailySessions.sort((a, b) -> a.getStartTime().compareTo(b.getStartTime()));
        return dailySessions;
    }

    // Same as getSessionsForDay but keeps the course code with each session, which the weekly view needs.
    // Each line reads like "CS213  09:00 to 10:30  Room 101".
    public ArrayList<String> getScheduleForDay(String day) {
        ArrayList<String> lines = new ArrayList<>();
        for (TimeSlot session : getSessionsForDay(day)) {
            for (Section section : registeredSections) {
                if (section.getSessions().contains(session)) {
                    lines.add(section.getCourse().getCourseCode() + "  " + session.getStartTime()
                            + " to " + session.getEndTime() + "  " + session.getVenue());
                }
            }
        }
        return lines;
    }
}
