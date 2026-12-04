package main.java.app;

import javafx.application.Application;
import javafx.scene. Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.control.ListView;

import main.java.manager.CourseManager;
import main.java.model.Course;
import main.java.model.Section;
import main.java.model.CoreCourse;
import javafx.scene.control.Alert;
import main.java.model.Student;
import main.java.model.Registration;
import java.time.LocalTime;
import main.java.model.TimeSlot;
import javafx.geometry.Insets;
import java.io.IOException;
import main.java.data.DataStore;



public class RegistrationApp extends Application {
    private CourseManager courseManager = new CourseManager();



    @Override 
    public void start(Stage stage) {
        Label title = new Label("Course Registration System");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-test-fill: #17365D");


        Button registerButton = new Button("Register for Courses");
        
     
        Button dropButton = new Button("Drop Courses");
        


        Button timetableButton = new Button("View Timetable");
        registerButton.setStyle("-fx-background-color: #17365D; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10px 20px;");

        dropButton.setStyle("-fx-background-color: #DCE6F1; -fx-text-fill: #17365D; -fx-font-size: 14px; -fx-padding: 10px 20px;");

        timetableButton.setStyle("-fx-background-color: #DCE6F1; -fx-text-fill: #17365D; -fx-font-size: 14px; -fx-padding: 10px 20px;");

        ListView<Section> sectionList = new ListView<>();
        
        
        CoreCourse oop = new CoreCourse("CS213", "Object-Oriented Programming", 3, 2); 
        Section oopSection1 = new Section("CS213-A","A", "Sample Lecturer", 1, oop);
        oop.addSection(oopSection1);
        TimeSlot oopTime = new TimeSlot(
            "Monday",
            LocalTime.of(9, 0),
            LocalTime.of(10, 30),
            "Room A",
            "Lecture"
        );

        oopSection1.addSession(oopTime);

        // Add the section to the course
        oop.addSection(oopSection1);
        // Add the course to the course manager
        courseManager.addCourse(oop);
        // Statistics - clashes with OOP
        CoreCourse stats = new CoreCourse("STAT101", "Statistics", 3, 2);
        Section statsSection = new Section("STAT101-A", "A", "Sample Lecturer", 1, stats);

        statsSection.addSession(new TimeSlot(
            "Monday", LocalTime.of(10, 0), LocalTime.of(11, 30),
            "Room B", "Lecture"
        ));

        stats.addSection(statsSection);
        courseManager.addCourse(stats);


        // Economics - does not clash with OOP
        CoreCourse econ = new CoreCourse("ECON101", "Economics", 3, 2);
        Section econSection = new Section("ECON101-A", "A", "Sample Lecturer", 1, econ);

        econSection.addSession(new TimeSlot(
            "Tuesday", LocalTime.of(11, 0), LocalTime.of(12, 30),
            "Room C", "Lecture"
        ));

        econ.addSection(econSection);
        courseManager.addCourse(econ);


        // Mathematics - for testing the credit limit
        CoreCourse math = new CoreCourse("MATH101", "Mathematics", 3, 2);
        Section mathSection = new Section("MATH101-A", "A", "Sample Lecturer", 1, math);

        mathSection.addSession(new TimeSlot(
            "Wednesday", LocalTime.of(13, 0), LocalTime.of(14, 30),
            "Room D", "Lecture"
        ));

        math.addSection(mathSection);
        courseManager.addCourse(math);

        Student student = new Student("S001", "Demo Student", "MIS", 2, 6);
        Registration registration = new Registration(student, "Semester 1");

        try {
            DataStore.load(registration, courseManager);
        } catch(IOException ex) {
            new Alert(Alert.AlertType.WARNING, "Could not laod registrations: " + ex.getMessage()). showAndWait();


        }

        dropButton.setOnAction(e -> {
            
            Section selected = sectionList.getSelectionModel().getSelectedItem();

            Registration.RegistrationResult result =
                    registration.dropCourse(selected == null ? null : selected.getCourse());
                    if(result.isSuccess()) {
                        saveRegistration(registration);
                    }

            Alert alert = new Alert(
                    result.isSuccess() ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING,
                    result.getMessage()
            );

            alert.showAndWait();
        });

        timetableButton.setOnAction(e -> {

            StringBuilder timetableText = new StringBuilder();

            for (Section section : registration.getTimetable().getRegisteredSections()) {
                timetableText.append(section.toString()).append("\n");

                for(TimeSlot session : section.getSessions()){
                    timetableText.append(session.getDay()).append(": ").append(session.getStartTime()).append(" - ").append(session.getEndTime());
                    
                }

                timetableText.append("\n");

            }
            

            if (timetableText.length() == 0) {
                timetableText.append("No courses registered yet.");
            }

            Alert alert = new Alert(
                    Alert.AlertType.INFORMATION,
                    timetableText.toString()
            );

            alert.setTitle("My Timetable");
            alert.setHeaderText("Registered Sections");
            alert.showAndWait();
        });

        for(Course course : courseManager.getAvailableCourses()) {
            sectionList.getItems(). addAll(course.getSections());

        }


        
        registerButton.setOnAction(e -> {
            Section selected = sectionList.getSelectionModel().getSelectedItem();
            Registration.RegistrationResult result = registration.registerCourse(selected);
            if(result.isSuccess()) {
                saveRegistration(registration);
            }
            Alert alert = new Alert( result.isSuccess() ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING, result.getMessage());

            alert.showAndWait();
        });

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(25));
        layout.setStyle(" -fx-background-color: #F4F7FB;");

        layout.getChildren().addAll(title, registerButton, dropButton, timetableButton, sectionList);

        
        Scene scene = new Scene(layout, 650, 500);
        stage.setTitle("Course Registration System and Timetable Management");
        stage.setScene(scene);
        stage.show();
        
        

        
    }

    public void saveRegistration(Registration registration) {
        try{
            
            DataStore.save(registration);
        } catch(IOException ex) {
            new Alert(Alert.AlertType.ERROR, "Could not save registrations: " + ex.getMessage()).showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }

    
}
