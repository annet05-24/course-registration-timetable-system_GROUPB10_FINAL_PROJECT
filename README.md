# Course Registration and Timetable Management System

**Course:** CS 213 – Object-Oriented Programming  
**Group:** B10  
**Institution:** Ashesi University  
**Submission Date:** Friday, 4th December 2026  
**Project Status:** Completed — Final Submission

---

## 1. Project Overview

The **Course Registration and Timetable Management System** is a Java 21 and JavaFX desktop application managed with Apache Maven, designed to help Ashesi University students manage their course registration and organise their academic timetables.

The application allows students to view available courses, select course sections, register for or drop courses, enforce credit limits and minimum weekly session requirements, detect scheduling clashes and resolve them either by registering for a non-clashing section of the same course or dropping a conflicting course, inspect an alphabetically organised weekly timetable (`Friday`, `Monday`, `Thursday`, `Tuesday`, `Wednesday`), and persist registration records to disk (`registrations.txt`, one `COURSECODE,SECTION` line per registered section).

---

## 2. Problem Statement

Students often need to consider several factors when registering for courses, including course availability, section allocation, lecturers, venues, meeting times, session frequency, and credit limits.

Managing these requirements manually can result in timetable clashes, registration errors, and difficulties organising weekly academic schedules.

This project provides a system that automates key parts of the course registration process through course and section selection, registration and credit validation, clash detection and resolution, timetable generation, and file-based persistence.

---

## 3. Project Objectives

The main objectives of the project are to:

- Simplify the course selection and registration process.
- Improve the management of courses and their respective sections.
- Enforce credit limits and section rules during registration.
- Detect time conflicts and support clash resolution (section switching or dropping a clashing course).
- Generate organised weekly timetables.
- Persist saved registration state across sessions.
- Provide an accessible JavaFX graphical user interface.

---

## 4. System Features

The application includes:

1. **Student Management:** Maintain student profile details (`Student`) and credit capacity (`maxUnits`).
2. **Course Management:** Display and manage `CoreCourse`, `ElectiveCourse`, and `LabCourse` offerings via `CourseManager`.
3. **Section Selection:** Allow students to inspect sections, lecturers, cohorts, and weekly `TimeSlot` schedules.
4. **Course Registration & Dropping:** Support registering for courses, dropping registered courses, and switching to a non-clashing section of the same course or dropping a conflicting course when a time conflict occurs.
5. **Credit Validation:** Ensure students remain within the permitted credit limit (`CreditValidator`).
6. **Clash Detection & Resolution:** Identify overlapping meeting times before registration (`ClashDetector`) and offer resolution options.
7. **Timetable Generation:** Display registered sessions in both a filterable session table and an alphabetically sorted weekly timetable grid.
8. **Data Storage:** Save and load registered sections via `DataStore` (`registrations.txt`).
9. **Graphical User Interface:** Provide an interactive JavaFX desktop interface (`RegistrationApp`).

---

## 5. Project Scope

### Included in the project

- Student management.
- Course and section management.
- Course registration, section switching, and dropping.
- Credit limit validation.
- Timetable clash detection and resolution.
- Weekly timetable generation.
- JavaFX graphical user interface.
- Saving and loading registration data (`DataStore`).

### Excluded from the project

- Direct integration with Ashesi University's official registration platform.
- Tuition and course payment processing.
- Access to confidential student records or official university databases.
- Official university registration approval or confirmation.
- Examination management, grades, transcripts, and GPA calculations.

---

## 6. System Design

The system is developed using Object-Oriented Programming principles across 15 Java classes organised into `app`, `data`, `manager`, `model`, and `validation` packages.

### Student and Course Management

- `Student`
- `Course` (Abstract Class)
- `CoreCourse`
- `ElectiveCourse`
- `LabCourse`
- `Section`
- `CourseManager`

### Registration and Validation

- `Registration`
- `CreditValidator`
- `ClashDetector`
- `SystemTestRunner`

### Timetable Management

- `Timetable`
- `TimeSlot`

### Application and Data Storage

- `RegistrationApp`
- `DataStore`

### Object-Oriented Programming Concepts

The design demonstrates:

- **Encapsulation:** Organising data and related methods within classes while controlling access to internal state.
- **Abstraction:** Using the abstract `Course` class to define common course characteristics and behaviours.
- **Inheritance:** Using `CoreCourse`, `ElectiveCourse`, and `LabCourse` as subclasses of `Course`.
- **Polymorphism:** `Registration` calls `course.validateSection(section)` on a `Course` reference, and each subclass runs its own rule: `CoreCourse` only accepts sessions between 08:00 and 17:00, `ElectiveCourse` also allows evening sessions up to 20:00, and `LabCourse` requires at least one Lab session.
- **Relationships between classes:** Applying association, aggregation, composition, and dependency across model, manager, validation, persistence, and UI classes.

---

## 7. Technologies and Tools

- **Java 21:** Main programming language.
- **JavaFX 21:** Graphical user interface development.
- **Apache Maven:** Project build, dependency management, and execution (`javafx:run`, `exec:java`).
- **Java Collections Framework & `java.time`:** Managing courses, sections, and time slots.
- **File Handling (`java.nio.file`):** Saving and retrieving registration state in `registrations.txt`.
- **UML Diagramming:** Documenting class structure and relationships.

---

## 8. Project Directory Structure

The repository is organised as follows:

```text
course-registration-timetable-system_GROUPB10_FINAL_PROJECT/
├── pom.xml
├── README.md
├── registrations.txt
└── src/
    └── main/
        └── java/
            ├── app/
            │   └── RegistrationApp.java
            ├── data/
            │   └── DataStore.java
            ├── manager/
            │   └── CourseManager.java
            ├── model/
            │   ├── Course.java
            │   ├── CoreCourse.java
            │   ├── ElectiveCourse.java
            │   ├── LabCourse.java
            │   ├── Registration.java
            │   ├── Section.java
            │   ├── Student.java
            │   ├── TimeSlot.java
            │   └── Timetable.java
            └── validation/
                ├── ClashDetector.java
                ├── CreditValidator.java
                └── SystemTestRunner.java
    └── test/
        └── java/
            ├── RegistrationTest.java
            ├── TimetableClashTest.java
            └── DataStoreAndRulesTest.java
```

---

## 9. How to Run the Application

Requirements: JDK 21 and Apache Maven. JavaFX is downloaded by Maven, so no separate install is needed.

From the project folder:

```bash
mvn clean javafx:run
```

The app opens with a sample student (credit limit 18.0) and a sample catalogue of 5 courses and 8 sections. All data is made up for demonstration; none of it is a real student record.

Typical use:

1. Choose a course and one of its sections, then click **Register for Course**.
2. If the section clashes with one you already hold, either register a clash free section of the same course or drop the clashing course.
3. Drop a course from **Registered Sections**.
4. Click **Save Timetable** to write `registrations.txt`, and **Load Saved** to restore it later.

---

## 10. How to Run the Tests

The tests are plain Java classes with a `main` method, so no testing library is needed. From the project folder:

```bash
javac -d out $(find src/main/java -name "*.java" ! -name RegistrationApp.java) src/test/java/*.java
java -cp out RegistrationTest
java -cp out TimetableClashTest
java -cp out DataStoreAndRulesTest
```

| Test class | Checks | What it covers |
| --- | --- | --- |
| `RegistrationTest` | 18 | Valid registration, duplicate course, over the credit limit, exactly at the limit, half credit lab, lab rule, clash, back to back sections, dropping, nothing selected |
| `TimetableClashTest` | 11 | Overlap, back to back, different days, one slot inside another, invalid time slot, timetable encapsulation, duplicates, time order, course code in the day view, `ClashDetector` finding every conflict or none |
| `DataStoreAndRulesTest` | 8 | Save and load round trip, damaged or missing save file, and each course type's own `validateSection` rule |

A console walkthrough of the main features is also available:

```bash
mvn compile exec:java -Dexec.mainClass="validation.SystemTestRunner"
```

---

## 11. Save File Format

`registrations.txt` stores one registered section per line as `COURSECODE,SECTION`, for example:

```text
CS213,A
MATH101,B
PHYS202L,L1
```

The course code is needed because section IDs such as `A` repeat across courses. Blank, badly formatted or unknown lines are skipped when loading, so a damaged file cannot crash the app.

---

## 12. Team

| Member | Roles across the three weeks |
| --- | --- |
| Annet Nassuuna | Registration and Validation, Timetable and Clash Detection, GUI clash resolution and integration, DataStore, documentation |
| Ronald Selasie Ocloo | Course Management, Registration and Validation, Timetable and Clash Detection |
| Abigeal Seifu Admassu | Timetable and Clash Detection, GUI and Integration |
| Josiah Oguntona | GUI and Integration, Course Management, Registration and Validation |

