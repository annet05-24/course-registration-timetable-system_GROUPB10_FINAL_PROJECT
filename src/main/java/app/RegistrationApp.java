package app;

import data.DataStore;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import manager.CourseManager;
import model.CoreCourse;
import model.Course;
import model.ElectiveCourse;
import model.LabCourse;
import model.Registration;
import model.Registration.RegistrationResult;
import model.Section;
import model.Student;
import model.TimeSlot;
import validation.ClashDetector;
import validation.CreditValidator;

public class RegistrationApp extends Application {

    private static final int MIN_WEEKLY_SESSIONS = 2;

    // Teaching days in calendar order, used for the day filter, the session table and the weekly grid
    private static final String[] WEEK_DAYS = {
        "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"
    };

    private static final String ROOT_BG_STYLE =
            "-fx-background-color: #f1f5f9; -fx-font-family: 'Segoe UI', sans-serif;";

    private static final String CARD_STYLE =
            "-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; "
            + "-fx-border-width: 1; -fx-border-radius: 8; -fx-background-radius: 8;";

    private static final String PRIMARY_BTN_STYLE =
            "-fx-background-color: #0f294a; -fx-text-fill: #ffffff; "
            + "-fx-font-weight: bold; -fx-padding: 7 12; -fx-background-radius: 6; -fx-cursor: hand;";

    private static final String ALT_SECTION_BTN_STYLE =
            "-fx-background-color: #0f766e; -fx-text-fill: #ffffff; "
            + "-fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 6; -fx-cursor: hand;";

    private static final String DROP_BTN_STYLE =
            "-fx-background-color: #be123c; -fx-text-fill: #ffffff; "
            + "-fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 6; -fx-cursor: hand;";

    private static final String SECONDARY_BTN_STYLE =
            "-fx-background-color: #e2e8f0; -fx-text-fill: #0f172a; "
            + "-fx-font-weight: bold; -fx-padding: 6 12; -fx-background-radius: 6; -fx-cursor: hand;";

    private CourseManager courseManager;
    private Registration registration;
    private ClashDetector clashDetector;
    private CreditValidator creditValidator;

    private Label studentSummaryLabel;
    private Label creditSummaryLabel;
    private ComboBox<Course> courseComboBox;
    private Label courseMetaLabel;
    private ComboBox<Section> sectionComboBox;
    private ListView<String> sectionSlotsListView;

    private ComboBox<String> dayFilterComboBox;
    private TableView<SessionRow> timetableTableView;
    private GridPane weeklyGridPane;
    private ListView<Section> registeredSectionsListView;

    private TextArea statusArea;
    private ComboBox<Section> alternativeSectionComboBox;
    private Button registerAlternativeButton;
    private ComboBox<Section> conflictingSectionComboBox;
    private Button dropClashAndRegisterButton;
    private Section pendingClashSection;

    @Override
    public void start(Stage primaryStage) {
        this.clashDetector = new ClashDetector();
        this.creditValidator = new CreditValidator();
        this.courseManager = buildSampleCatalog();

        Student student = new Student("S0001", "Sample Student", "Computer Engineering", 3, 18.0);
        this.registration = new Registration(student, "Semester 3");

        BorderPane contentRoot = new BorderPane();
        contentRoot.setPadding(new Insets(10));
        contentRoot.setStyle(ROOT_BG_STYLE);

        contentRoot.setTop(buildTopBar());

        HBox centerPane = new HBox(10);
        VBox leftPane = buildRegistrationPane();
        VBox rightPane = buildTimetablePane();
        leftPane.setMinWidth(340);
        leftPane.setPrefWidth(370);
        rightPane.setMinWidth(520);
        HBox.setHgrow(rightPane, Priority.ALWAYS);
        centerPane.getChildren().addAll(leftPane, rightPane);
        contentRoot.setCenter(centerPane);

        contentRoot.setBottom(buildStatusAndClashPane());

        ScrollPane scrollPane = new ScrollPane(contentRoot);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: transparent;");

        refreshAllViews();

        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        double initWidth = Math.min(1180, Math.max(900, bounds.getWidth() * 0.94));
        double initHeight = Math.min(820, Math.max(620, bounds.getHeight() * 0.92));

        Scene scene = new Scene(scrollPane, initWidth, initHeight);
        primaryStage.setTitle("Course Registration System and Timetable Management");
        primaryStage.setMinWidth(860);
        primaryStage.setMinHeight(580);
        primaryStage.setX(bounds.getMinX() + (bounds.getWidth() - initWidth) / 2.0);
        primaryStage.setY(bounds.getMinY() + (bounds.getHeight() - initHeight) / 2.0);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox buildTopBar() {
        VBox topBox = new VBox(5);
        topBox.setPadding(new Insets(0, 0, 8, 0));

        Label titleLabel = new Label("Course Registration System and Timetable Management");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f294a;");

        studentSummaryLabel = new Label();
        studentSummaryLabel.setStyle("-fx-text-fill: #334155; -fx-font-weight: bold;");

        creditSummaryLabel = new Label();
        creditSummaryLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f766e;");

        Button saveBtn = new Button("Save Timetable");
        saveBtn.setStyle(SECONDARY_BTN_STYLE);
        saveBtn.setOnAction(e -> handleSave());

        Button loadBtn = new Button("Load Saved");
        loadBtn.setStyle(SECONDARY_BTN_STYLE);
        loadBtn.setOnAction(e -> handleLoad());

        HBox infoRow = new HBox(14, studentSummaryLabel, creditSummaryLabel);
        infoRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(infoRow, Priority.ALWAYS);

        HBox topRow = new HBox(10, infoRow, saveBtn, loadBtn);
        topRow.setAlignment(Pos.CENTER_LEFT);

        topBox.getChildren().addAll(titleLabel, topRow, new Separator());
        return topBox;
    }

    private VBox buildRegistrationPane() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(10));
        box.setStyle(CARD_STYLE);

        Label heading = new Label("1. Register for a Course");
        heading.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f294a;");

        courseComboBox = new ComboBox<>(FXCollections.observableArrayList(courseManager.getAvailableCourses()));
        courseComboBox.setMaxWidth(Double.MAX_VALUE);
        courseComboBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Course item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null
                        : item.getCourseCode() + " - " + item.getCourseName() + " [" + item.getCourseType() + "]");
            }
        });
        courseComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Course item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "Select a Course"
                        : item.getCourseCode() + " - " + item.getCourseName() + " [" + item.getCourseType() + "]");
            }
        });

        courseMetaLabel = new Label("Select a course to see type, units, and target year.");
        courseMetaLabel.setWrapText(true);
        courseMetaLabel.setStyle("-fx-text-fill: #475569; -fx-font-size: 12px;");

        sectionComboBox = new ComboBox<>();
        sectionComboBox.setMaxWidth(Double.MAX_VALUE);
        sectionComboBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Section sec, boolean empty) {
                super.updateItem(sec, empty);
                setText(empty || sec == null ? null
                        : "Section " + sec.getSectionId()
                        + " | Cohort " + sec.getCohort()
                        + " | " + sec.getLecturerName()
                        + " (" + sec.getSessions().size() + " sessions/wk)");
            }
        });
        sectionComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Section sec, boolean empty) {
                super.updateItem(sec, empty);
                setText(empty || sec == null ? "Select a Section"
                        : "Section " + sec.getSectionId()
                        + " | Cohort " + sec.getCohort()
                        + " | " + sec.getLecturerName()
                        + " (" + sec.getSessions().size() + " sessions/wk)");
            }
        });

        sectionSlotsListView = new ListView<>();
        sectionSlotsListView.setPrefHeight(88);
        sectionSlotsListView.setStyle("-fx-border-color: #e2e8f0; -fx-border-radius: 4;");

        Button registerButton = new Button("Register for Course");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setStyle(PRIMARY_BTN_STYLE);
        registerButton.setOnAction(e -> handleRegisterCourse());

        courseComboBox.valueProperty().addListener((obs, oldVal, newVal) -> updateSectionsForCourse(newVal));
        sectionComboBox.valueProperty().addListener((obs, oldVal, newVal) -> updateSectionSlotsPreview(newVal));

        if (!courseComboBox.getItems().isEmpty()) {
            Course first = courseComboBox.getItems().get(0);
            courseComboBox.getSelectionModel().select(first);
            updateSectionsForCourse(first);
        }

        box.getChildren().addAll(
                heading,
                new Label("Course:"),
                courseComboBox,
                courseMetaLabel,
                new Label("Section:"),
                sectionComboBox,
                new Label("Scheduled TimeSlots (Min " + MIN_WEEKLY_SESSIONS + " sessions/week):"),
                sectionSlotsListView,
                registerButton
        );
        return box;
    }

    private VBox buildTimetablePane() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(10));
        box.setStyle(CARD_STYLE);

        Label heading = new Label("2. Timetable & Registered Courses");
        heading.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f294a;");

        List<String> filterOptions = new ArrayList<>();
        filterOptions.add("All Days");
        filterOptions.addAll(Arrays.asList(WEEK_DAYS));

        HBox dayRow = new HBox(8);
        dayRow.setAlignment(Pos.CENTER_LEFT);
        dayFilterComboBox = new ComboBox<>(FXCollections.observableArrayList(filterOptions));
        dayFilterComboBox.getSelectionModel().selectFirst();
        dayFilterComboBox.valueProperty().addListener((obs, o, n) -> refreshTimetableTable());
        dayRow.getChildren().addAll(new Label("Filter Session Table by Day:"), dayFilterComboBox);

        timetableTableView = new TableView<>();
        timetableTableView.setPrefHeight(115);
        timetableTableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TableColumn<SessionRow, String> dayCol = new TableColumn<>("Day");
        dayCol.setCellValueFactory(new PropertyValueFactory<>("day"));

        TableColumn<SessionRow, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("timeRange"));

        TableColumn<SessionRow, String> courseCol = new TableColumn<>("Course");
        courseCol.setCellValueFactory(new PropertyValueFactory<>("courseSummary"));

        TableColumn<SessionRow, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("sessionType"));

        TableColumn<SessionRow, String> venueCol = new TableColumn<>("Venue");
        venueCol.setCellValueFactory(new PropertyValueFactory<>("venue"));

        timetableTableView.getColumns().addAll(dayCol, timeCol, courseCol, typeCol, venueCol);

        Label gridLabel = new Label("Weekly Grid (Monday to Friday):");
        gridLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");

        weeklyGridPane = new GridPane();
        weeklyGridPane.setHgap(5);
        weeklyGridPane.setVgap(4);
        weeklyGridPane.setPadding(new Insets(5));
        weeklyGridPane.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #cbd5e1; -fx-border-radius: 5;");
        for (int c = 0; c < WEEK_DAYS.length; c++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / WEEK_DAYS.length);
            cc.setHgrow(Priority.ALWAYS);
            weeklyGridPane.getColumnConstraints().add(cc);
        }

        Label regHeading = new Label("Registered Sections (Select to Drop):");
        regHeading.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");

        registeredSectionsListView = new ListView<>();
        registeredSectionsListView.setPrefHeight(82);
        registeredSectionsListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Section sec, boolean empty) {
                super.updateItem(sec, empty);
                if (empty || sec == null || sec.getCourse() == null) {
                    setText(null);
                } else {
                    setText(sec.getCourse().getCourseCode() + "-" + sec.getSectionId()
                            + "  " + sec.getCourse().getCourseName()
                            + "  (" + sec.getCourse().getUnits() + " cr, "
                            + sec.getCourse().getCourseType() + ", "
                            + sec.getSessions().size() + " sessions/wk)");
                }
            }
        });

        Button dropSelectedButton = new Button("Drop Selected Course");
        dropSelectedButton.setStyle(SECONDARY_BTN_STYLE);
        dropSelectedButton.setOnAction(e -> handleDropSelectedCourse());

        box.getChildren().addAll(
                heading,
                dayRow,
                timetableTableView,
                gridLabel,
                weeklyGridPane,
                regHeading,
                registeredSectionsListView,
                dropSelectedButton
        );
        return box;
    }

    private VBox buildStatusAndClashPane() {
        VBox box = new VBox(6);
        box.setPadding(new Insets(8, 0, 2, 0));

        Label clashTitle = new Label("3. Validation Messages & Clash Resolution (Switch Section or Drop Clashing Course)");
        clashTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f294a;");

        statusArea = new TextArea();
        statusArea.setEditable(false);
        statusArea.setPrefRowCount(2);
        statusArea.setWrapText(true);
        setStatusStyle("info");

        alternativeSectionComboBox = new ComboBox<>();
        alternativeSectionComboBox.setPromptText("Non-clashing section of same course");
        alternativeSectionComboBox.setPrefWidth(340);
        alternativeSectionComboBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Section sec, boolean empty) {
                super.updateItem(sec, empty);
                setText(empty || sec == null || sec.getCourse() == null ? null
                        : sec.getCourse().getCourseCode() + " - Section " + sec.getSectionId()
                        + " (" + formatSessionsSummary(sec) + ")");
            }
        });
        alternativeSectionComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Section sec, boolean empty) {
                super.updateItem(sec, empty);
                setText(empty || sec == null || sec.getCourse() == null ? "Select clash-free section of same course"
                        : sec.getCourse().getCourseCode() + " - Section " + sec.getSectionId()
                        + " (" + formatSessionsSummary(sec) + ")");
            }
        });

        registerAlternativeButton = new Button("Register Same Course at Different Time");
        registerAlternativeButton.setStyle(ALT_SECTION_BTN_STYLE);
        registerAlternativeButton.setDisable(true);
        registerAlternativeButton.setOnAction(e -> handleRegisterAlternativeSection());

        conflictingSectionComboBox = new ComboBox<>();
        conflictingSectionComboBox.setPromptText("Conflicting registered section");
        conflictingSectionComboBox.setPrefWidth(290);
        conflictingSectionComboBox.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Section sec, boolean empty) {
                super.updateItem(sec, empty);
                setText(empty || sec == null || sec.getCourse() == null ? null
                        : sec.getCourse().getCourseCode() + "-" + sec.getSectionId()
                        + " (" + sec.getCourse().getCourseName() + ")");
            }
        });
        conflictingSectionComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Section sec, boolean empty) {
                super.updateItem(sec, empty);
                setText(empty || sec == null || sec.getCourse() == null ? "Select clashing course to drop"
                        : sec.getCourse().getCourseCode() + "-" + sec.getSectionId()
                        + " (" + sec.getCourse().getCourseName() + ")");
            }
        });

        dropClashAndRegisterButton = new Button("Drop Clashing Course Instead");
        dropClashAndRegisterButton.setStyle(DROP_BTN_STYLE);
        dropClashAndRegisterButton.setDisable(true);
        dropClashAndRegisterButton.setOnAction(e -> handleDropClashAndRegister());

        HBox altRow = new HBox(8, alternativeSectionComboBox, registerAlternativeButton);
        altRow.setAlignment(Pos.CENTER_LEFT);

        HBox dropRow = new HBox(8, conflictingSectionComboBox, dropClashAndRegisterButton);
        dropRow.setAlignment(Pos.CENTER_LEFT);

        box.getChildren().addAll(new Separator(), clashTitle, statusArea, altRow, dropRow);
        return box;
    }

    private void updateSectionsForCourse(Course course) {
        sectionComboBox.getItems().clear();
        sectionSlotsListView.getItems().clear();
        clearPendingClash();

        if (course == null) {
            courseMetaLabel.setText("");
            return;
        }

        courseMetaLabel.setText("Type: " + course.getCourseType()
                + " | Units: " + course.getUnits()
                + " | Year: " + course.getRecommendedYear()
                + " | Required for CE? " + course.isRequiredFor("Computer Engineering"));

        sectionComboBox.getItems().addAll(course.getSections());
        if (!sectionComboBox.getItems().isEmpty()) {
            Section firstSec = sectionComboBox.getItems().get(0);
            sectionComboBox.getSelectionModel().select(firstSec);
            updateSectionSlotsPreview(firstSec);
        }
    }

    private void updateSectionSlotsPreview(Section section) {
        sectionSlotsListView.getItems().clear();
        clearPendingClash();
        if (section == null) {
            return;
        }
        for (TimeSlot slot : section.getSessions()) {
            sectionSlotsListView.getItems().add(
                    slot.getDay() + "  " + slot.getStartTime() + "-" + slot.getEndTime()
                            + "  | " + slot.getVenue() + " (" + slot.getSessionType() + ")"
            );
        }
    }

    private void handleRegisterCourse() {
        Section candidate = sectionComboBox.getValue();
        if (candidate == null || candidate.getCourse() == null) {
            setStatus("Please select a course and section first.", "warning");
            return;
        }

        Course course = candidate.getCourse();
        if (candidate.getSessions().size() < MIN_WEEKLY_SESSIONS) {
            setStatus("Validation failed: " + course.getCourseCode() + "-" + candidate.getSectionId()
                    + " has only " + candidate.getSessions().size()
                    + " session(s)/week; at least " + MIN_WEEKLY_SESSIONS + " sessions/week are required.", "warning");
            clearPendingClash();
            return;
        }

        if (!course.validateSection(candidate)) {
            setStatus("Validation failed: Section " + candidate.getSectionId()
                    + " does not satisfy rules for " + course.getCourseType() + " course " + course.getCourseCode() + ".", "warning");
            clearPendingClash();
            return;
        }

        List<Section> conflicts = clashDetector.findConflicts(candidate, registration.getTimetable());
        if (!conflicts.isEmpty()) {
            pendingClashSection = candidate;

            List<Section> alternatives = findNonClashingSections(course, candidate);
            if (!alternatives.isEmpty()) {
                alternativeSectionComboBox.setItems(FXCollections.observableArrayList(alternatives));
                alternativeSectionComboBox.getSelectionModel().selectFirst();
                registerAlternativeButton.setDisable(false);
            } else {
                alternativeSectionComboBox.getItems().clear();
                registerAlternativeButton.setDisable(true);
            }

            conflictingSectionComboBox.setItems(FXCollections.observableArrayList(conflicts));
            conflictingSectionComboBox.getSelectionModel().selectFirst();
            dropClashAndRegisterButton.setDisable(false);

            StringBuilder sb = new StringBuilder("Time clash detected for ")
                    .append(course.getCourseCode()).append("-").append(candidate.getSectionId())
                    .append(" against: ");
            for (int i = 0; i < conflicts.size(); i++) {
                Section cSec = conflicts.get(i);
                sb.append(cSec.getCourse().getCourseCode()).append("-").append(cSec.getSectionId());
                if (i < conflicts.size() - 1) {
                    sb.append(", ");
                }
            }
            if (!alternatives.isEmpty()) {
                sb.append(". Choose a non-clashing section of ").append(course.getCourseCode())
                        .append(" to register at a different time, or drop a clashing course below.");
            } else {
                sb.append(". No clash-free section of ").append(course.getCourseCode())
                        .append(" is available; drop a clashing course below if needed.");
            }
            setStatus(sb.toString(), "warning");
            return;
        }

        clearPendingClash();
        RegistrationResult result = registration.registerCourse(candidate);
        setStatus(result.getMessage(), result.isSuccess() ? "success" : "warning");
        refreshAllViews();
    }

    private List<Section> findNonClashingSections(Course course, Section excludedSection) {
        List<Section> freeSections = new ArrayList<>();
        if (course == null) {
            return freeSections;
        }
        for (Section sec : course.getSections()) {
            if (sec == null || sec == excludedSection) {
                continue;
            }
            if (sec.getSessions().size() >= MIN_WEEKLY_SESSIONS
                    && course.validateSection(sec)
                    && clashDetector.findConflicts(sec, registration.getTimetable()).isEmpty()) {
                freeSections.add(sec);
            }
        }
        return freeSections;
    }

    private void handleRegisterAlternativeSection() {
        Section altSection = alternativeSectionComboBox.getValue();
        if (altSection == null || altSection.getCourse() == null) {
            setStatus("Select a non-clashing section of the same course first.", "warning");
            return;
        }

        RegistrationResult result = registration.registerCourse(altSection);
        clearPendingClash();
        if (result.isSuccess()) {
            sectionComboBox.getSelectionModel().select(altSection);
            setStatus("Registered for " + altSection.getCourse().getCourseCode()
                    + " in Section " + altSection.getSectionId() + " at a non-clashing time.", "success");
        } else {
            setStatus(result.getMessage(), "warning");
        }
        refreshAllViews();
    }

    private void handleDropClashAndRegister() {
        Section clashingSection = conflictingSectionComboBox.getValue();
        if (pendingClashSection == null || clashingSection == null || clashingSection.getCourse() == null) {
            return;
        }

        Course toDrop = clashingSection.getCourse();
        RegistrationResult dropResult = registration.dropCourse(toDrop);
        if (!dropResult.isSuccess()) {
            setStatus("Could not drop " + toDrop.getCourseCode() + ": " + dropResult.getMessage(), "warning");
            return;
        }

        RegistrationResult regResult = registration.registerCourse(pendingClashSection);
        clearPendingClash();
        setStatus("Dropped " + toDrop.getCourseCode() + " due to time clash -> " + regResult.getMessage(),
                regResult.isSuccess() ? "success" : "warning");
        refreshAllViews();
    }

    private void handleDropSelectedCourse() {
        Section selected = registeredSectionsListView.getSelectionModel().getSelectedItem();
        if (selected == null || selected.getCourse() == null) {
            setStatus("Select a registered section in the list to drop its course.", "warning");
            return;
        }
        Course course = selected.getCourse();
        RegistrationResult result = registration.dropCourse(course);
        setStatus(result.getMessage(), result.isSuccess() ? "success" : "warning");
        refreshAllViews();
    }

    private void handleSave() {
        try {
            DataStore.save(registration);
            int count = registration.getTimetable().getRegisteredSections().size();
            setStatus("Saved " + count + " registered section(s) to registrations.txt.", "success");
        } catch (IOException ex) {
            setStatus("Error saving registrations.txt: " + ex.getMessage(), "warning");
        }
    }

    private void handleLoad() {
        try {
            Path saveFile = Path.of("registrations.txt");
            if (!Files.exists(saveFile)) {
                setStatus("No saved registrations.txt file found yet. Register courses and click Save Timetable first.", "warning");
                return;
            }
            Student currentStudent = registration.getStudent();
            String currentSemester = registration.getSemester();
            this.registration = new Registration(currentStudent, currentSemester);
            DataStore.load(this.registration, courseManager);
            clearPendingClash();
            refreshAllViews();
            int loadedCount = this.registration.getTimetable().getRegisteredSections().size();
            setStatus("Loaded " + loadedCount + " section(s) from registrations.txt.", "success");
        } catch (IOException ex) {
            setStatus("Error loading registrations.txt: " + ex.getMessage(), "warning");
        }
    }

    private void clearPendingClash() {
        pendingClashSection = null;
        if (alternativeSectionComboBox != null) {
            alternativeSectionComboBox.getItems().clear();
        }
        if (registerAlternativeButton != null) {
            registerAlternativeButton.setDisable(true);
        }
        if (conflictingSectionComboBox != null) {
            conflictingSectionComboBox.getItems().clear();
        }
        if (dropClashAndRegisterButton != null) {
            dropClashAndRegisterButton.setDisable(true);
        }
    }

    private void refreshAllViews() {
        Student s = registration.getStudent();
        double used = registration.getTimetable().getTotalUnits();
        double max = s.getMaxUnits();
        double remaining = creditValidator.getRemainingUnits(s, registration.getTimetable());

        studentSummaryLabel.setText(s.getName() + " (" + s.getStudentId() + ") | "
                + s.getMajor() + " | Year " + s.getYearGroup() + " | " + registration.getSemester());
        creditSummaryLabel.setText("Credits: " + used + " / " + max + " (Remaining: " + remaining + ")");

        registeredSectionsListView.setItems(
                FXCollections.observableArrayList(registration.getTimetable().getRegisteredSections()));
        refreshTimetableTable();
        refreshWeeklyGrid();
    }

    private void refreshTimetableTable() {
        String selectedDay = dayFilterComboBox.getValue();
        List<SessionRow> rows = new ArrayList<>();

        if (selectedDay == null || "All Days".equals(selectedDay)) {
            for (Section sec : registration.getTimetable().getRegisteredSections()) {
                for (TimeSlot slot : sec.getSessions()) {
                    rows.add(new SessionRow(
                            slot.getDay(),
                            slot.getStartTime() + " - " + slot.getEndTime(),
                            sec.getCourse().getCourseCode() + "-" + sec.getSectionId() + " " + sec.getCourse().getCourseName(),
                            slot.getSessionType(),
                            slot.getVenue()
                    ));
                }
            }
        } else {
            for (TimeSlot slot : registration.getTimetable().getSessionsForDay(selectedDay)) {
                Section owner = findSectionForSlot(slot);
                String matchingCourse = (owner != null && owner.getCourse() != null)
                        ? owner.getCourse().getCourseCode() + "-" + owner.getSectionId() + " " + owner.getCourse().getCourseName()
                        : "Registered Session";
                rows.add(new SessionRow(
                        slot.getDay(),
                        slot.getStartTime() + " - " + slot.getEndTime(),
                        matchingCourse,
                        slot.getSessionType(),
                        slot.getVenue()
                ));
            }
        }

        // Sort by day of the week (Monday first), then by start time
        List<String> dayOrder = Arrays.asList(WEEK_DAYS);
        rows.sort(Comparator.comparingInt((SessionRow row) -> dayOrder.indexOf(row.getDay()))
                .thenComparing(SessionRow::getTimeRange));

        timetableTableView.setItems(FXCollections.observableArrayList(rows));
    }

    private void refreshWeeklyGrid() {
        weeklyGridPane.getChildren().clear();

        for (int col = 0; col < WEEK_DAYS.length; col++) {
            String day = WEEK_DAYS[col];
            Label dayHeader = new Label(day);
            dayHeader.setStyle("-fx-font-weight: bold; -fx-padding: 3; -fx-text-fill: #0f294a;");
            weeklyGridPane.add(dayHeader, col, 0);

            VBox dayColumnBox = new VBox(4);
            dayColumnBox.setPadding(new Insets(4));
            dayColumnBox.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-radius: 4;");

            ArrayList<TimeSlot> slots = registration.getTimetable().getSessionsForDay(day);
            if (slots.isEmpty()) {
                Label emptyLbl = new Label("—");
                emptyLbl.setStyle("-fx-text-fill: #94a3b8;");
                dayColumnBox.getChildren().add(emptyLbl);
            } else {
                for (TimeSlot slot : slots) {
                    Section owner = findSectionForSlot(slot);
                    String courseType = (owner != null && owner.getCourse() != null)
                            ? owner.getCourse().getCourseType() : "";
                    String prefix = (owner != null && owner.getCourse() != null)
                            ? owner.getCourse().getCourseCode() + "-" + owner.getSectionId() : "Session";

                    Label card = new Label(prefix
                            + "\n" + slot.getStartTime() + "-" + slot.getEndTime()
                            + "\n" + slot.getVenue() + " (" + slot.getSessionType() + ")");
                    card.setWrapText(true);
                    card.setMaxWidth(Double.MAX_VALUE);
                    card.setStyle(getCardStyleForCourseType(courseType));
                    dayColumnBox.getChildren().add(card);
                }
            }
            weeklyGridPane.add(dayColumnBox, col, 1);
        }
    }

    private String getCardStyleForCourseType(String courseType) {
        if (courseType == null) {
            return "-fx-font-size: 10px; -fx-background-color: #e0f2fe; -fx-text-fill: #0c4a6e; "
                    + "-fx-border-color: #7dd3fc; -fx-border-radius: 4; -fx-background-radius: 4; -fx-padding: 4;";
        }
        return switch (courseType.toUpperCase()) {
            case "CORE" -> "-fx-font-size: 10px; -fx-background-color: #e0e7ff; -fx-text-fill: #1e3a8a; "
                    + "-fx-border-color: #a5b4fc; -fx-border-radius: 4; -fx-background-radius: 4; -fx-padding: 4;";
            case "ELECTIVE" -> "-fx-font-size: 10px; -fx-background-color: #fef3c7; -fx-text-fill: #92400e; "
                    + "-fx-border-color: #fcd34d; -fx-border-radius: 4; -fx-background-radius: 4; -fx-padding: 4;";
            case "LAB" -> "-fx-font-size: 10px; -fx-background-color: #ccfbf1; -fx-text-fill: #115e59; "
                    + "-fx-border-color: #5eead4; -fx-border-radius: 4; -fx-background-radius: 4; -fx-padding: 4;";
            default -> "-fx-font-size: 10px; -fx-background-color: #e0f2fe; -fx-text-fill: #0c4a6e; "
                    + "-fx-border-color: #7dd3fc; -fx-border-radius: 4; -fx-background-radius: 4; -fx-padding: 4;";
        };
    }

    private String formatSessionsSummary(Section sec) {
        List<String> parts = new ArrayList<>();
        for (TimeSlot slot : sec.getSessions()) {
            parts.add(slot.getDay().substring(0, Math.min(3, slot.getDay().length()))
                    + " " + slot.getStartTime() + "-" + slot.getEndTime());
        }
        return String.join(", ", parts);
    }

    private Section findSectionForSlot(TimeSlot targetSlot) {
        for (Section sec : registration.getTimetable().getRegisteredSections()) {
            if (sec.getSessions().contains(targetSlot)) {
                return sec;
            }
        }
        return null;
    }

    private void setStatus(String message, String tone) {
        statusArea.setText(message);
        setStatusStyle(tone);
    }

    private void setStatusStyle(String tone) {
        if (statusArea == null) {
            return;
        }
        if ("success".equals(tone)) {
            statusArea.setStyle("-fx-control-inner-background: #f0fdf4; -fx-text-fill: #14532d; -fx-border-color: #86efac;");
        } else if ("warning".equals(tone)) {
            statusArea.setStyle("-fx-control-inner-background: #fff1f2; -fx-text-fill: #881337; -fx-border-color: #fda4af;");
        } else {
            statusArea.setStyle("-fx-control-inner-background: #ffffff; -fx-text-fill: #1e293b; -fx-border-color: #cbd5e1;");
        }
    }

    private CourseManager buildSampleCatalog() {
        CourseManager manager = new CourseManager();

        CoreCourse cs213 = new CoreCourse("CS213", "Object-Oriented Programming", 3.0, 3);
        cs213.addRequiredMajor("Computer Engineering");
        Section cs213A = new Section("A", "2029", "Dr. Mensah", 3, cs213);
        cs213A.addSession(new TimeSlot("Monday", LocalTime.of(10, 0), LocalTime.of(11, 30), "FG 101", "Lecture"));
        cs213A.addSession(new TimeSlot("Wednesday", LocalTime.of(10, 0), LocalTime.of(11, 30), "FG 101", "Lecture"));
        Section cs213B = new Section("B", "2029", "Dr. Mensah", 3, cs213);
        cs213B.addSession(new TimeSlot("Tuesday", LocalTime.of(10, 0), LocalTime.of(11, 30), "FG 102", "Lecture"));
        cs213B.addSession(new TimeSlot("Thursday", LocalTime.of(10, 0), LocalTime.of(11, 30), "FG 102", "Lecture"));
        cs213.addSection(cs213A);
        cs213.addSection(cs213B);
        manager.addCourse(cs213);

        CoreCourse econ101 = new CoreCourse("ECON101", "Economics", 3.0, 1);
        Section econA = new Section("A", "2029", "Dr. Boateng", 3, econ101);
        econA.addSession(new TimeSlot("Tuesday", LocalTime.of(13, 0), LocalTime.of(14, 30), "FG 202", "Lecture"));
        econA.addSession(new TimeSlot("Thursday", LocalTime.of(13, 0), LocalTime.of(14, 30), "FG 202", "Lecture"));
        Section econB = new Section("B", "2029", "Dr. Boateng", 3, econ101);
        econB.addSession(new TimeSlot("Monday", LocalTime.of(14, 0), LocalTime.of(15, 30), "FG 203", "Lecture"));
        econB.addSession(new TimeSlot("Friday", LocalTime.of(14, 0), LocalTime.of(15, 30), "FG 203", "Lecture"));
        econ101.addSection(econA);
        econ101.addSection(econB);
        manager.addCourse(econ101);

        CoreCourse math101 = new CoreCourse("MATH101", "Mathematics", 3.0, 1);
        Section mathA = new Section("A", "2029", "Dr. Owusu", 3, math101);
        mathA.addSession(new TimeSlot("Monday", LocalTime.of(10, 0), LocalTime.of(11, 30), "FG 105", "Lecture"));
        mathA.addSession(new TimeSlot("Wednesday", LocalTime.of(10, 0), LocalTime.of(11, 30), "FG 105", "Lecture"));
        Section mathB = new Section("B", "2029", "Dr. Owusu", 3, math101);
        mathB.addSession(new TimeSlot("Tuesday", LocalTime.of(8, 0), LocalTime.of(9, 30), "FG 106", "Lecture"));
        mathB.addSession(new TimeSlot("Thursday", LocalTime.of(8, 0), LocalTime.of(9, 30), "FG 106", "Lecture"));
        math101.addSection(mathA);
        math101.addSection(mathB);
        manager.addCourse(math101);

        ElectiveCourse stat101 = new ElectiveCourse("STAT101", "Statistics", 3.0, 2);
        Section statA = new Section("A", "2029", "Dr. Appiah", 3, stat101);
        statA.addSession(new TimeSlot("Thursday", LocalTime.of(15, 0), LocalTime.of(16, 30), "FG 204", "Seminar"));
        statA.addSession(new TimeSlot("Friday", LocalTime.of(10, 0), LocalTime.of(11, 30), "FG 204", "Seminar"));
        stat101.addSection(statA);
        manager.addCourse(stat101);

        LabCourse phys202L = new LabCourse("PHYS202L", "Electromagnetism Lab", 1.5, 3);
        Section physL1 = new Section("L1", "2029", "Kofi Adu-Labhi", 3, phys202L);
        physL1.addSession(new TimeSlot("Wednesday", LocalTime.of(14, 0), LocalTime.of(16, 0), "Eng Lab", "Lab"));
        physL1.addSession(new TimeSlot("Friday", LocalTime.of(14, 0), LocalTime.of(16, 0), "Eng Lab", "Lab"));
        phys202L.addSection(physL1);
        manager.addCourse(phys202L);

        return manager;
    }

    public static class SessionRow {
        private final String day;
        private final String timeRange;
        private final String courseSummary;
        private final String sessionType;
        private final String venue;

        public SessionRow(String day, String timeRange, String courseSummary, String sessionType, String venue) {
            this.day = day;
            this.timeRange = timeRange;
            this.courseSummary = courseSummary;
            this.sessionType = sessionType;
            this.venue = venue;
        }

        public String getDay() { return day; }
        public String getTimeRange() { return timeRange; }
        public String getCourseSummary() { return courseSummary; }
        public String getSessionType() { return sessionType; }
        public String getVenue() { return venue; }
    }

    public static void main(String[] args) {
        launch(args);
    }
}