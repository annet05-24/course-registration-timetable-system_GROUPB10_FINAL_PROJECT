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
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.scene.control.ScrollPane;




public class RegistrationApp extends Application {
    private CourseManager courseManager = new CourseManager();



    @Override 
    public void start(Stage stage) {
        Label title = new Label("Course Registration System");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #17365D");


        Button registerButton = new Button("Register for Courses");
        
     
        Button dropButton = new Button("Drop Courses");
        


        registerButton.setStyle("-fx-background-color: #17365D; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10px 20px;");

        dropButton.setStyle("-fx-background-color: #DCE6F1; -fx-text-fill: #17365D; -fx-font-size: 14px; -fx-padding: 10px 20px;");


        ListView<Section> sectionList = new ListView<>();
        
        
        CoreCourse oop = new CoreCourse("CS213", "Object-Oriented Programming", 3, 2); 
        Section oopSection1 = new Section("CS213-A","A", "Sample Lecturer", 1, oop);
        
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

        
        // PAGE 1: AVAILABLE COURSES
        ListView<Course> catalogList = new ListView<>();
        catalogList.getItems().addAll(courseManager.getAvailableCourses());

        Label courseDetails = new Label("Select a course to see its details.");
        courseDetails.setWrapText(true);

        catalogList.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldCourse, selectedCourse) -> {

                if (selectedCourse == null) {
                    courseDetails.setText("Select a course.");
                    return;
                }

                StringBuilder details = new StringBuilder();
                details.append(selectedCourse.getCourseName()).append("\n");
                details.append("Credits: ").append(selectedCourse.getUnits()).append("\n");

                for (Section section : selectedCourse.getSections()) {
                    details.append("\nSection: ").append(section.getSectionID());
                    details.append("\nLecturer: ").append(section.getLecturerName());

                    for (TimeSlot time : section.getSessions()) {
                        details.append("\n")
                               .append(time.getDay()).append("  ")
                               .append(time.getStartTime()).append(" - ")
                               .append(time.getEndTime())
                               .append("  |  ").append(time.getVenue());
                    }
                }

                courseDetails.setText(details.toString());
            }
        );

        Label coursesHeading = new Label("Available Courses");
        coursesHeading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        VBox coursesPage = new VBox(15, coursesHeading, catalogList, courseDetails);


        // PAGE 2: COURSE REGISTRATION
        Label registrationHeading = new Label("Course Registration");
        registrationHeading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Label instructions = new Label("Select a section, then register or drop it.");

        HBox actions = new HBox(12, registerButton, dropButton);

        VBox registrationPage = new VBox(
            15, registrationHeading, instructions, sectionList, actions
        );


        // SIDEBAR NAVIGATION
        Button coursesNav = new Button("Available Courses");
        Button registrationNav = new Button("Registration");
        Button timetableNav = new Button("My Timetable");

        String navStyle =
            "-fx-background-color: transparent;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-alignment: CENTER_LEFT;" +
            "-fx-padding: 14px;";

        coursesNav.setStyle(navStyle);
        registrationNav.setStyle(navStyle);
        timetableNav.setStyle(navStyle);

        coursesNav.setMaxWidth(Double.MAX_VALUE);
        registrationNav.setMaxWidth(Double.MAX_VALUE);
        timetableNav.setMaxWidth(Double.MAX_VALUE);

        VBox sidebar = new VBox(15,
            coursesNav,
            registrationNav,
            timetableNav
        );

        sidebar.setPrefWidth(190);
        sidebar.setPadding(new Insets(20));
        sidebar.setStyle("-fx-background-color: #17365D;");


        // MAIN WINDOW
        BorderPane root = new BorderPane();

        root.setTop(title);
        root.setLeft(sidebar);
        root.setCenter(coursesPage);

        root.setStyle("-fx-background-color: #F4F7FB;");
        BorderPane.setMargin(title, new Insets(25));

        coursesPage.setPadding(new Insets(25));
        registrationPage.setPadding(new Insets(25));


        // CHANGE PAGES WHEN THE SIDEBAR BUTTONS ARE CLICKED
        coursesNav.setOnAction(e -> root.setCenter(coursesPage));

        registrationNav.setOnAction(e -> root.setCenter(registrationPage));

        timetableNav.setOnAction(e ->
            root.setCenter(createTimetablePage(registration))
        );


        Scene scene = new Scene(root, 1050, 650);

        stage.setTitle("Course Registration Portal");
        stage.setScene(scene);
        stage.show();

        
        

        
    }

    private VBox createTimetablePage(Registration registration) {
        Label heading = new Label("My Timetable");
        heading.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        for (int i = 0; i < days.length; i++) {
            VBox column = new VBox(12);
            column.setPrefWidth(155);
            column.setMinHeight(350);
            column.setPadding(new Insets(12));
            column.setStyle("-fx-background-color: #E8EEF6; -fx-border-color: #17365D; -fx-border-width: 1px;");
            Label dayLabel = new Label(days[i]);
            dayLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;" + "-fx-text-fill: #17365D;");
            column.getChildren().add(dayLabel);

            boolean hasClass = false;
            for(Section section : registration.getTimetable().getRegisteredSections()) {
                for (TimeSlot time : section.getSessions()) {
                    if (time.getDay().equalsIgnoreCase(days[i])) {
                        Label classLabel = new Label(section.getCourse().getCourseCode() + "\n" + time.getStartTime() + "-" + time.getEndTime() + "\n" + time.getVenue());
                        classLabel.setWrapText(true);
                        classLabel.setMaxWidth(Double.MAX_VALUE);
                        classLabel.setStyle(
                            "-fx-background-color: #DCE6F1;" +
                            "-fx-text-fill: #17365D;" +
                            "-fx-padding: 12px;" +
                            "-fx-background-radius: 6px;"
                        );

                        column.getChildren().add(classLabel);
                        hasClass = true;
                    }
                }
            }

            if (!hasClass) {
                column.getChildren().add(new Label("No classes"));
            }

            grid.add(column, i, 0);
        }

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);

        VBox page = new VBox(20, heading, scroll);
        page.setPadding(new Insets(25));

        return page;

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
