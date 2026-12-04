package main.java.validation;

import java.time.LocalTime;
import java.util.List;
import main.java.model.CoreCourse;
import main.java.model.Course;
import main.java.model.ElectiveCourse;
import main.java.model.LabCourse;
import main.java.model.Registration;
import main.java.model.Section;
import main.java.model.Student;
import main.java.model.TimeSlot;

public class SystemTestRunner {

    public static void main(String[] args) {
        System.out.println("=== 1. INHERITANCE & POLYMORPHISM CHECK ===");
        Course cs213 = new CoreCourse("CS 213", "Object-Oriented Programming", 3.0, 2);
        Course graphics = new ElectiveCourse("CS 340", "Computer Graphics", 3.0, 3);
        Course physLab = new LabCourse("PHYS 202L", "Electromagnetism Lab", 1.5, 2);

        System.out.println("Course 1: " + cs213.getCourseCode() + " (" + cs213.getCourseName()
                + ") | Type: " + cs213.getCourseType() + " | Units: " + cs213.getUnits());
        System.out.println("Course 2: " + graphics.getCourseCode() + " (" + graphics.getCourseName()
                + ") | Type: " + graphics.getCourseType() + " | Units: " + graphics.getUnits());
        System.out.println("Course 3: " + physLab.getCourseCode() + " (" + physLab.getCourseName()
                + ") | Type: " + physLab.getCourseType() + " | Units: " + physLab.getUnits());

        // Section expects (String, String, String, int, Course)
        Section emptyLabSec = new Section("L1", "2029", "Kofi Adu-Labhi", 1, physLab);
        System.out.println("Lab section with NO sessions valid? " + physLab.validateSection(emptyLabSec));

        emptyLabSec.addSession(new TimeSlot("Thursday", LocalTime.of(14, 0), LocalTime.of(16, 0), "Eng Lab", "Lab"));
        physLab.addSection(emptyLabSec);
        System.out.println("Lab section WITH a session valid? " + physLab.validateSection(emptyLabSec));

        System.out.println("\n=== 2. TIMESLOT OVERLAP & BACK-TO-BACK CHECK ===");
        TimeSlot tueMorning = new TimeSlot("Tuesday", LocalTime.of(9, 0), LocalTime.of(10, 30), "FG 101", "Lecture");
        TimeSlot tueOverlap = new TimeSlot("Tuesday", LocalTime.of(10, 0), LocalTime.of(11, 30), "FG 102", "Lecture");
        TimeSlot tueBackToBack = new TimeSlot("Tuesday", LocalTime.of(10, 30), LocalTime.of(12, 0), "FG 103", "Lecture");
        TimeSlot thuSameTime = new TimeSlot("Thursday", LocalTime.of(9, 0), LocalTime.of(10, 30), "FG 101", "Lecture");

        System.out.println("Tue 09:00-10:30 overlaps Tue 10:00-11:30? " + tueMorning.overlapsWith(tueOverlap));
        System.out.println("Tue 09:00-10:30 overlaps Tue 10:30-12:00 (back-to-back)? " + tueMorning.overlapsWith(tueBackToBack));
        System.out.println("Tue 09:00-10:30 overlaps Thu 09:00-10:30 (different day)? " + tueMorning.overlapsWith(thuSameTime));

        System.out.println("\n=== 3. CLASH DETECTOR & REGISTRATION FLOW ===");
        Student student = new Student("77162029", "Annet", "Computer Engineering", 2, 6.0);
        Registration registration = new Registration(student, "Sem 1");
        ClashDetector detector = new ClashDetector();

        Section cs213SecA = new Section("A", "2029", "Dr. Ado", 1, cs213);
        cs213SecA.addSession(tueMorning);
        cs213.addSection(cs213SecA);

        Section cs213SecB = new Section("B", "2029", "Dr. Ado", 1, cs213);
        cs213SecB.addSession(tueOverlap);
        cs213.addSection(cs213SecB);

        Course math152 = new CoreCourse("MATH 152", "Statistics for Engineers", 3.0, 2);
        Section mathSecA = new Section("A", "2029", "Dr. Mensah", 1, math152);
        mathSecA.addSession(tueBackToBack);
        math152.addSection(mathSecA);

        Course signals = new CoreCourse("ENGR 201", "Signals and Systems", 3.0, 2);
        Section signalsSecA = new Section("A", "2029", "Dr. Boateng", 1, signals);
        signalsSecA.addSession(tueOverlap);
        signals.addSection(signalsSecA);

        System.out.println("Register CS 213 Sec A -> " + registration.registerCourse(cs213SecA));
        System.out.println("Current timetable units: " + registration.getTimetable().getTotalUnits());

        List<Section> conflicts = detector.findConflicts(signalsSecA, registration.getTimetable());
        System.out.println("Conflicts found for ENGR 201 Sec A: " + conflicts.size());

        System.out.println("Register duplicate CS 213 Sec B -> " + registration.registerCourse(cs213SecB));
        System.out.println("Register overlapping ENGR 201 Sec A -> " + registration.registerCourse(signalsSecA));
        System.out.println("Register back-to-back MATH 152 Sec A (hits 6.0 credit cap) -> " + registration.registerCourse(mathSecA));
        System.out.println("Current timetable units: " + registration.getTimetable().getTotalUnits());

        System.out.println("Register over-limit PHYS 202L L1 (6.0 + 1.5 > 6.0) -> " + registration.registerCourse(emptyLabSec));

        // dropCourse takes Course (math152) in your Registration class
        System.out.println("Drop MATH 152 -> " + registration.dropCourse(math152));
        System.out.println("Units after drop: " + registration.getTimetable().getTotalUnits());
        System.out.println("Register PHYS 202L L1 after drop -> " + registration.registerCourse(emptyLabSec));
        System.out.println("Final timetable units: " + registration.getTimetable().getTotalUnits());
    }
}