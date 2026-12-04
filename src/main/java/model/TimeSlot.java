package main.java.model;

import java.time.LocalTime;

// One weekly meeting of a section, for example Monday 9:00 to 10:30 in Room 101.
public class TimeSlot {

    private String day;
    private LocalTime startTime;
    private LocalTime endTime;
    private String venue;
    private String sessionType;

    public TimeSlot(String day, LocalTime startTime, LocalTime endTime, String venue, String sessionType) {
        // A session that ends before it starts would break clash detection, so it is refused here
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("A session must end after it starts.");
        }
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
        this.venue = venue;
        this.sessionType = sessionType;
    }

    public String getDay() {
        return day;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getVenue() {
        return venue;
    }

    public String getSessionType() {
        return sessionType;
    }

    // Two slots clash when they are on the same day and each one starts before the other ends.
    // This means back to back sessions (one ends at 10:30, the next starts at 10:30) do not clash.
    public boolean overlapsWith(TimeSlot other) {
        if (other == null || !day.equalsIgnoreCase(other.getDay())) {
            return false;
        }
        return startTime.isBefore(other.getEndTime()) && other.getStartTime().isBefore(endTime);
    }

    @Override
    public String toString() {
        return day + " " + startTime + " to " + endTime + ", " + venue + " (" + sessionType + ")";
    }
}
