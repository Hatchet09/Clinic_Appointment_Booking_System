

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.time.LocalDate;
import java.io.*;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;

public class DoctorDashboard {

	public static Scene create(String Path, String username, Runnable logout) {

        Label title = new Label("Doctor Dashboard");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Label welcome = new Label("Welcome, Dr. " + username);

        DatePicker datePicker = new DatePicker(LocalDate.now());

        Button daily = new Button("Daily Schedule");
        Button weekly = new Button("Weekly Schedule");
        Button patient = new Button("Patient Details");
        Button logoutButton = new Button("Logout");

        ListView<String> appointments = new ListView<>();
        daily.setOnAction(e -> {
            LocalDate date = datePicker.getValue();
            if (date != null) {
                loadSchedule(Path, username, date, date, appointments);
            }
        });

        weekly.setOnAction(e -> {
            LocalDate date = datePicker.getValue();

            if (date != null) {
                LocalDate monday = date.with(
                    TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)
                );

                loadSchedule(Path, username, monday,
                             monday.plusDays(6), appointments);
            }
        });

        patient.setOnAction(e -> {
            showPatientDetails(Path, appointments);
        });

        logoutButton.setOnAction(e -> logout.run());

        //Claude AI model used to generate following code for visual setup
        HBox buttons = new HBox(10, daily, weekly, patient);
        buttons.setAlignment(Pos.CENTER);

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.CENTER);

        layout.getChildren().addAll(
            title, welcome, datePicker,
            buttons, appointments, logoutButton
        );

        return new Scene(layout, 650, 450);
        //end of ai generated code
        
    }

private static void loadSchedule(String Path, String username,
        LocalDate start, LocalDate end,
        ListView<String> appointments) {

    appointments.getItems().clear();

    String doctorId = "";

    try {
        // Find the logged-in doctor's ID
        try (BufferedReader br = new BufferedReader(
                new FileReader(Path + "doctorDetails.txt"))) {

            String line;

            while ((line = br.readLine()) != null) {
                String[] columns = line.trim().split("\\t+| {2,}");

                if (columns.length >= 3 &&
                        columns[1].trim().equals(username)) {

                    doctorId = columns[0].trim();
                    break;
                }
            }
        }

        if (doctorId.isEmpty()) {
            appointments.getItems().add("Doctor account not found.");
            return;
        }

        // Read the doctor's appointments
        try (BufferedReader br = new BufferedReader(
                new FileReader(Path + "appointments.txt"))) {

            String line;

            while ((line = br.readLine()) != null) {
                String[] columns = line.split("\\t", -1);

                if (columns.length < 4) {
                    continue;
                }

                if (!columns[0].trim().equals(doctorId)) {
                    continue;
                }

                LocalDate date;

                try {
                    date = LocalDate.parse(columns[2].trim());
                } catch (java.time.format.DateTimeParseException ex) {
                    continue;
                }

                if (!date.isBefore(start) && !date.isAfter(end)) {
                    appointments.getItems().add(
                        date + " | " + columns[3].trim()
                        + " | Patient ID: " + columns[1].trim()
                    );
                }
            }
        }

        if (appointments.getItems().isEmpty()) {
            appointments.getItems().add("No appointments scheduled.");
        }

    } catch (IOException e) {
        appointments.getItems().add("Unable to load appointments.");
        e.printStackTrace();
    }
}

private static void showPatientDetails(String Path,
        ListView<String> appointments) {

    String selected = appointments.getSelectionModel()
                                  .getSelectedItem();

    if (selected == null || !selected.contains("Patient ID: ")) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setHeaderText("No appointment selected");
        alert.setContentText("Please select an appointment first.");
        alert.showAndWait();
        return;
    }

    String patientId = selected.substring(
        selected.indexOf("Patient ID: ") + 12
    ).trim();

    try (BufferedReader br = new BufferedReader(
            new FileReader(Path + "patientDetails.txt"))) {

        String line;

        while ((line = br.readLine()) != null) {
            String[] columns = line.trim().split("\\t+| {2,}");

            if (columns.length >= 3 &&
                    columns[0].trim().equals(patientId)) {

                Alert alert = new Alert(Alert.AlertType.INFORMATION);

                alert.setTitle("Patient Details");
                alert.setHeaderText("Patient Information");

                alert.setContentText(
                    "Patient ID: " + columns[0].trim()
                    + "\nPatient Name: " + columns[1].trim()
                    + "\n\nAppointment:\n" + selected
                );

                alert.showAndWait();
                return;
            }
        }

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setContentText("Patient record not found.");
        alert.showAndWait();

    } catch (IOException e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText("Unable to read patient details.");
        alert.showAndWait();
        e.printStackTrace();
    }
}

}
