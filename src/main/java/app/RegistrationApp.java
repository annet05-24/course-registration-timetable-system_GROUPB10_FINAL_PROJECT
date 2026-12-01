package main.java.app;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import main.java.manager.CourseManager;
import main.java.manager.SampleData;
import main.java.model.*;

// Basic JavaFX screen. The student picks a section, registers or drops it, and sees the weekly timetable.
// All the rules live in Registration, so this class only passes on what was clicked and shows the result.
public class RegistrationApp extends Application {

    private static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri"};

    private CourseManager courseManager;
    private Registration registration;

    private ListView<Section> availableList = new ListView<>();
    private ListView<Section> registeredList = new ListView<>();
    private Label messageLabel = new Label("Select a section and press Register.");
    private TextArea timetableArea = new TextArea();

    @Override
    public void start(Stage stage) {
        courseManager = SampleData.createCourseManager();
        Student student = SampleData.createStudent();
        registration = new Registration(student, SampleData.SEMESTER);

        Button registerButton = new Button("Register");
        registerButton.setOnAction(e -> {
            Section chosen = availableList.getSelectionModel().getSelectedItem();
            showResult(registration.registerCourse(chosen));
        });

        Button dropButton = new Button("Drop");
        dropButton.setOnAction(e -> {
            Section chosen = registeredList.getSelectionModel().getSelectedItem();
            if (chosen == null) {
                displayMessage("Select one of your sections to drop.");
            } else {
                showResult(registration.dropCourse(chosen.getCourse()));
            }
        });

        timetableArea.setEditable(false);

        VBox left = new VBox(5, new Label("Available sections"), availableList, registerButton);
        VBox right = new VBox(5, new Label("My sections"), registeredList, dropButton);
        VBox root = new VBox(10,
                new Label(student.getName() + "  (credit limit " + student.getMaxUnits() + ")"),
                new HBox(10, left, right),
                messageLabel,
                new Label("Weekly timetable"),
                timetableArea);
        root.setPadding(new Insets(10));

        displaySections();
        displayTimetable();

        stage.setTitle("Course Registration (Group B10)");
        stage.setScene(new Scene(root, 800, 600));
        stage.show();
    }

    // Fills the left list with every section of every course, sorted by course code
    public void displaySections() {
        for (Course course : courseManager.getAvailableCourses()) {
            availableList.getItems().addAll(course.getSections());
        }
    }

    // Refreshes the right list and rewrites the timetable day by day
    public void displayTimetable() {
        Timetable timetable = registration.getTimetable();
        registeredList.getItems().setAll(timetable.getRegisteredSections());

        String text = "";
        for (String day : DAYS) {
            text += day + "\n";
            for (Section section : timetable.getRegisteredSections()) {
                for (TimeSlot session : section.getSessions()) {
                    if (session.getDay().equals(day)) {
                        text += "   " + section.getCourse().getCourseCode() + "  "
                                + session.getStartTime() + " to " + session.getEndTime()
                                + "  " + session.getVenue() + "\n";
                    }
                }
            }
        }
        text += "\nTotal credits: " + timetable.getTotalUnits();
        timetableArea.setText(text);
    }

    public void displayMessage(String message) {
        messageLabel.setText(message);
    }

    // Shows Registration's message and updates the screen whether it worked or not
    private void showResult(Registration.RegistrationResult result) {
        displayMessage(result.getMessage());
        displayTimetable();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
