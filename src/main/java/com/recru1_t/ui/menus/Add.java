package com.recru1_t.ui.menus;

import com.recru1_t.logik.Absence;
import com.recru1_t.logik.DataSaver;
import com.recru1_t.logik.WorkDay;
import com.recru1_t.ui.helper.TimePickerDialog;
import com.recru1_t.ui.model.Menu;

import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Add implements Menu {

    private Stage stage;
    private BorderPane pane = new BorderPane();
    private DataSaver dataSaver;

    private Region setup() {

        DatePicker datePicker = new DatePicker();
        Label dateLabel = new Label("Select Date:");
        VBox dateBox = new VBox(10);
        dateBox.getChildren().addAll(dateLabel, datePicker);
        dateBox.setAlignment(Pos.CENTER);
        datePicker.setValue(java.time.LocalDate.now());

        Button startTimeButton = new Button("Set Start Time");
        TextField startTimeTextField = new TextField();
        HBox startBox = new HBox(10);
        Button endTimeButton = new Button("Set End Time");
        TextField endTimeTextField = new TextField();
        HBox endBox = new HBox(10);
        VBox timeBox = new VBox(20);
        Label timeLabel = new Label("Select start and end Time:");
        timeBox.setAlignment(Pos.CENTER);
        timeBox.getChildren().addAll(timeLabel, startBox, endBox);

        startBox.setAlignment(Pos.CENTER_LEFT);
        startBox.getChildren().addAll(startTimeTextField, startTimeButton);
        startTimeButton.setOnAction(e -> {
            TimePickerDialog timePicker = new TimePickerDialog();
            String time = timePicker.showAndWait(startTimeTextField.getText());
            startTimeTextField.setText(time);
        });
        endBox.setAlignment(Pos.CENTER_LEFT);
        endBox.getChildren().addAll(endTimeTextField, endTimeButton);
        endTimeButton.setOnAction(e -> {
            TimePickerDialog timePicker = new TimePickerDialog();
            String time = timePicker.showAndWait(endTimeTextField.getText());
            endTimeTextField.setText(time);
        });

        VBox absenceBox = new VBox(10);
        absenceBox.setAlignment(Pos.CENTER);
        Label absenceLabel = new Label("Select Absence:");
        absenceBox.getChildren().addAll(absenceLabel);

        ObservableList<Absence> absenceOptions = javafx.collections.FXCollections.observableArrayList();
        for (Absence abs : Absence.values()) {
            absenceOptions.add(abs);
        }

        ComboBox<Absence> absenceComboBox = new ComboBox<>(absenceOptions);
        absenceComboBox.setConverter(new javafx.util.StringConverter<Absence>() {
            @Override public String toString(Absence value) {
                return value == null ? "" : value.getDescription();
            }
            @Override public Absence fromString(String value) {
                throw new UnsupportedOperationException("The absence selector is not editable");
            }
        });
        absenceComboBox.getSelectionModel().select(Absence.NONE);
        absenceBox.getChildren().add(absenceComboBox);

        Label confirmLabel = new Label(datePicker.getValue() + " " + startTimeTextField.getText() + " - "
                + endTimeTextField.getText());
        Button confirmButton = new Button("Confirm");
        Runnable updateConfirmation = () -> {
            if (datePicker.getValue() == null) {
                confirmLabel.setText("Please select a date.");
                confirmButton.setDisable(true);
                return;
            }
            if (absenceComboBox.getValue() != Absence.NONE) {
                confirmLabel.setText(datePicker.getValue() + " " + absenceComboBox.getValue().getDescription());
                confirmButton.setDisable(false);
                return;
            }
            try {
                String start = startTimeTextField.getText();
                String end = endTimeTextField.getText();
                if (!start.matches("\\d{2}:\\d{2}") || !end.matches("\\d{2}:\\d{2}")) {
                    throw new IllegalArgumentException();
                }
                java.time.LocalTime startTime = java.time.LocalTime.parse(start);
                java.time.LocalTime endTime = java.time.LocalTime.parse(end);
                if (endTime.isBefore(startTime)) throw new IllegalArgumentException();
                confirmLabel.setText(datePicker.getValue() + " " + start + " - " + end);
                confirmButton.setDisable(false);
            } catch (java.time.DateTimeException | IllegalArgumentException ex) {
                confirmLabel.setText("Enter valid times as HH:mm; overnight shifts are not supported.");
                confirmButton.setDisable(true);
            }
        };
        startTimeTextField.textProperty().addListener((obs, oldVal, newVal) -> updateConfirmation.run());
        endTimeTextField.textProperty().addListener((obs, oldVal, newVal) -> updateConfirmation.run());
        absenceComboBox.valueProperty().addListener((obs, oldVal, newVal) -> updateConfirmation.run());
        datePicker.valueProperty().addListener((obs, oldVal, newVal) -> updateConfirmation.run());
        updateConfirmation.run();

        confirmButton.setOnAction(e -> {
            WorkDay workDay;
            if (absenceComboBox.getValue() != Absence.NONE) {
                workDay = new WorkDay(absenceComboBox.getValue(), datePicker.getValue());
            } else {
                java.time.LocalTime start = java.time.LocalTime.parse(startTimeTextField.getText());
                java.time.LocalTime end = java.time.LocalTime.parse(endTimeTextField.getText());
                workDay = new WorkDay(start.getHour(), start.getMinute(), end.getHour(), end.getMinute(), datePicker.getValue());
            }
            try {
                dataSaver.addWorkDay(workDay);
                absenceComboBox.getSelectionModel().select(Absence.NONE);
                startTimeTextField.clear();
                endTimeTextField.clear();
            } catch (IllegalStateException ex) {
                confirmLabel.setText("Could not save the entry. Check the data files and permissions.");
            }
        });

        HBox confirmBox = new HBox(10);
        confirmBox.setAlignment(Pos.CENTER);
        confirmBox.getChildren().addAll(confirmLabel, confirmButton);

        pane.setLeft(absenceBox);
        pane.setCenter(dateBox);
        pane.setRight(timeBox);
        pane.setBottom(confirmBox);
        pane.setStyle("-fx-padding: 20px;");

        return pane;
    }
    @Override
    public void setDataSaver(DataSaver dataSaver) {
        this.dataSaver = dataSaver;
    }

    @Override
    public Region build(Stage stage) {
        this.stage = stage;
        return setup();
    }
}
