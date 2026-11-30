import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.MouseEvent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.scene.text.Text;

/**
 * Patient section of the clinic booking system.
 *
 * Covers the patient requirements from Main.initializePatient:
 *  - manage their personal profile (username / password)
 *  - go to browse doctors by specialty and book an appointment
 *  - view upcoming and past appointments
 *  - cancel an upcoming appointment
 *
 * Data is stored in the tab separated files in /data:
 *  patientDetails.txt : id  name  password
 *  doctorDetails.txt  : id  name  password  specialty
 *  appointments.txt   : doctorId  patientId  yyyy-MM-dd  time (e.g. 10:00am)
 *
 * Path is the data folder path and must end with a file separator,
 * the same way Main uses it.
 */
public class PatientView {

	private static final String PATIENT_FILE = "patientDetails.txt";
	private static final String DOCTOR_FILE = "doctorDetails.txt";
	private static final String APPOINTMENT_FILE = "appointments.txt";

	private static final DateTimeFormatter TIME_FORMAT = new DateTimeFormatterBuilder()
			.parseCaseInsensitive()
			.appendPattern("h:mma")
			.toFormatter(Locale.ENGLISH);

	private PatientView() {
	}

	// ------------------------------------------------------------------
	// Scenes
	// ------------------------------------------------------------------

	/**
	 * The patient home screen shown after a patient logs in.
	 *
	 * @param bookScene   gives the first booking screen (doctor select)
	 * @param logoutScene gives the login screen
	 */
	public static Scene dashboard(Stage primaryStage, String Path, int patientId, Supplier<Scene> logoutScene) {

		GridPane grid = new GridPane();
		grid.setHgap(15);
		grid.setVgap(10);
		grid.setPadding(new Insets(20));
		grid.setMinSize(400, 200);
		grid.setAlignment(Pos.TOP_CENTER);
		Scene scene = new Scene(grid);

		Map<Integer, String> doctors = loadDoctors(Path);

		Text welcome = new Text("Patient View - Welcome, " + getPatientName(Path, patientId));
		Text upcomingLabel = new Text("Upcoming Appointments");
		Text pastLabel = new Text("Past Appointments");
		Text message = new Text("");

		ListView<Appointment> upcoming = new ListView<>();
		upcoming.setPrefSize(330, 150);
		upcoming.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		upcoming.setCellFactory(_ -> appointmentCell(doctors));

		ListView<Appointment> past = new ListView<>();
		past.setPrefSize(330, 150);
		past.setCellFactory(_ -> appointmentCell(doctors));
		past.setPlaceholder(new Text("No past appointments"));
		upcoming.setPlaceholder(new Text("No upcoming appointments"));

		// reloads both lists from the file
		Runnable refresh = () -> {
			LocalDate today = LocalDate.now();
			List<Appointment> mine = loadAppointments(Path, patientId);
			List<Appointment> up = new ArrayList<>();
			List<Appointment> old = new ArrayList<>();
			for (Appointment a : mine) {
				if (a.getAppointmentDate().isBefore(today)) {
					old.add(a);
				} else {
					up.add(a);
				}
			}
			Comparator<Appointment> soonestFirst = Comparator
					.comparing(Appointment::getAppointmentDate)
					.thenComparing(a -> parseTime(a.getTime()));
			up.sort(soonestFirst);
			old.sort(soonestFirst.reversed());
			upcoming.getItems().setAll(up);
			past.getItems().setAll(old);
		};
		refresh.run();

		Button bookButton = new Button("Book Appointment");
		bookButton.setOnAction(_ -> primaryStage.setScene(doctorSelect(primaryStage, Path, patientId, 
									() -> dashboard(primaryStage, Path, patientId, logoutScene))));

		Button cancelButton = new Button("Cancel Selected Appointment");
		cancelButton.disableProperty().bind(upcoming.getSelectionModel().selectedItemProperty().isNull());
		cancelButton.setOnAction(_ -> {
			Appointment selected = upcoming.getSelectionModel().getSelectedItem();
			if (selected == null) {
				return;
			}
			Alert confirm = new Alert(AlertType.CONFIRMATION,
					"Cancel your appointment on " + selected.getAppointmentDate() + " at " + selected.getTime() + "?",
					ButtonType.YES, ButtonType.NO);
			confirm.setHeaderText(null);
			confirm.showAndWait();
			if (confirm.getResult() == ButtonType.YES) {
				if (cancelAppointment(Path, selected)) {
					message.setText("Appointment cancelled");
				} else {
					message.setText("Could not cancel that appointment");
				}
				refresh.run();
			}
		});

		Button profileButton = new Button("My Profile");
		profileButton.setOnAction(_ -> primaryStage.setScene(profileScene(primaryStage, Path, patientId,
				() -> dashboard(primaryStage, Path, patientId, logoutScene))));

		Button logoutButton = new Button("Logout");
		logoutButton.setOnAction(_ -> primaryStage.setScene(logoutScene.get()));

		grid.add(welcome, 0, 0, 2, 1);
		grid.add(upcomingLabel, 0, 1);
		grid.add(upcoming, 0, 2, 2, 1);
		grid.add(cancelButton, 0, 3);
		grid.add(pastLabel, 0, 4);
		grid.add(past, 0, 5, 2, 1);
		grid.add(bookButton, 1, 1);
		grid.add(profileButton, 1, 3);
		grid.add(message, 0, 6, 2, 1);
		grid.add(logoutButton, 0, 7);

		return scene;
	}

	/** Lets the patient change their username and / or password. */
	private static Scene profileScene(Stage primaryStage, String Path, int patientId, Supplier<Scene> backScene) {
		GridPane grid = new GridPane();
		grid.setHgap(10);
		grid.setVgap(10);
		grid.setPadding(new Insets(20));
		grid.setMinSize(400, 200);
		grid.setAlignment(Pos.CENTER);
		Scene scene = new Scene(grid);

		Text title = new Text("My Profile");
		Text nameLabel = new Text("Username");
		Text passLabel = new Text("New Password");
		Text confirmLabel = new Text("Confirm Password");
		Text hint = new Text("Leave the password blank to keep your current one");
		Text message = new Text("");

		TextField nameField = new TextField(getPatientName(Path, patientId));
		PasswordField passField = new PasswordField();
		PasswordField confirmField = new PasswordField();

		Button saveButton = new Button("Save");
		saveButton.setOnAction(_ -> {
			String error = updateProfile(Path, patientId, nameField.getText().trim(), passField.getText(),
					confirmField.getText());
			if (error == null) {
				message.setText("Profile updated");
				passField.setText("");
				confirmField.setText("");
			} else {
				message.setText(error);
			}
		});

		Button backButton = new Button("Back");
		backButton.setOnAction(_ -> primaryStage.setScene(backScene.get()));

		grid.add(title, 0, 0, 2, 1);
		grid.add(nameLabel, 0, 1);
		grid.add(nameField, 1, 1);
		grid.add(passLabel, 0, 2);
		grid.add(passField, 1, 2);
		grid.add(confirmLabel, 0, 3);
		grid.add(confirmField, 1, 3);
		grid.add(hint, 0, 4, 2, 1);
		grid.add(saveButton, 1, 5);
		grid.add(message, 0, 6, 2, 1);
		grid.add(backButton, 0, 7);

		return scene;
	}
	
	
	private static Scene doctorSelect(Stage primaryStage, String Path, int patientId, Supplier<Scene> backScene) {
		GridPane viewDoctors = new GridPane();
		Scene scene = new Scene(viewDoctors);
		Text docLabel = new Text("Specialty");
		Text validDoctor = new Text("No Doctor Selected");
		validDoctor.setVisible(false);
		
		ChoiceBox<String> docType = new ChoiceBox<>();
		docType.getItems().addAll("Family Medicine", "Internal Medicine", "Pediatrics", "Gynecology", "Emergency Medicine", "Surgery", "Psychiatry", "Cardiology", "Dermatology", "Radiology");
		docType.setValue("Family Medicine");
		//creates a string object that can be changed in lambda functions unlike a normal variable
		StringProperty curType = new SimpleStringProperty("Family Medicine");
		
		ListView<String> doctors = new ListView<>();
		doctors.setMaxSize(200, 200);
		//sets it so that only one item can be selected from the list view at a time
		doctors.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		
		try (BufferedReader reader = new BufferedReader(new FileReader(Path + "doctorDetails.txt"))) {
			doctors.getItems().clear();
			
	        String line;
	        String type = docType.getValue();

	        while ((line = reader.readLine()) != null) {

	        	//-1 in line.split() sets the size of the array to be positive
	            String[] columns = line.split("\t", -1);

	            String docId = columns[0];
	            String docName = columns[1];
	            String docSpecialty = columns[3];
	            
	            if (docSpecialty.equals(type)) {
	            	doctors.getItems().add(docId + "\t" + docName);
	            }
	        }
	        
		} catch (IOException e) {
			 e.printStackTrace();
		}
		
		
		//resets names in doctors when docType is changed
		docType.setOnAction(_ -> {
			String newType = docType.getValue();
			
			if (!newType.equals(curType.get())) {
				
				try (BufferedReader reader = new BufferedReader(new FileReader(Path + "doctorDetails.txt"))) {
					doctors.getItems().clear();
					
			        String line;
			        String type = docType.getValue();
	
			        while ((line = reader.readLine()) != null) {
	
			        	//-1 in line.split() sets the size of the array to be positive
			            String[] columns = line.split("\t", -1);
	
			            String docId = columns[0];
			            String docName = columns[1];
			            String docSpecialty = columns[3];
			            
			            if (docSpecialty.equals(type)) {
			            	doctors.getItems().add(docId + "\t" + docName);
			            }
			            
			        }
			        curType.set(newType);
			        
				} catch (IOException e) {
						e.printStackTrace();
				}
				
			}
		});
		
		
		Button selectDoc = new Button("Confirm");
		selectDoc.setOnMouseClicked((new EventHandler<MouseEvent>() {
			public void handle (MouseEvent event) {
				String selected = doctors.getSelectionModel().getSelectedItem();
				
				if(selected == null) {
					validDoctor.setVisible(true);
				
				} else {
					int docId = Integer.parseInt(selected.split("\t", -1)[0].trim());
					primaryStage.setScene(appointmentSelect(primaryStage, Path, docId, patientId, backScene));
					
				}
			}
		}));
		
		//returns to the patient home screen
		Button backButton = new Button("Back");
		backButton.setOnMouseClicked((new EventHandler<MouseEvent>() {
			public void handle (MouseEvent event) {
				primaryStage.setScene(backScene.get());
			}
		}));
		
		
		
		viewDoctors.add(docType, 1, 1);
		viewDoctors.add(doctors, 2, 2);
		viewDoctors.add(docLabel,0, 1);
		viewDoctors.add(selectDoc, 3, 6);
		viewDoctors.add(validDoctor, 4, 6);
		viewDoctors.add(backButton, 0, 6);
		
		
		return scene;
		
	}
	
			
	private static Scene appointmentSelect(Stage primaryStage, String Path, int docId, int patientId, Supplier<Scene> backScene) {
		GridPane viewTimes = new GridPane();
		Scene scene = new Scene(viewTimes);
		DatePicker datePicker = new DatePicker(LocalDate.now());
		//dates in the past cannot be picked
		datePicker.setDayCellFactory(_ -> new DateCell() {
			@Override
			public void updateItem(LocalDate item, boolean empty) {
				super.updateItem(item, empty);
				setDisable(empty || item.isBefore(LocalDate.now()));
			}
		});
		String[] times = {"8:00am", "8:30am", "9:00am", "9:30am", "10:00am", "10:30am", "11:00am", "11:30am", "12:00pm", "12:30pm", "1:00pm", "1:30pm", "2:00pm", "2:30pm", "3:00pm", "3:30pm", "4:00pm"};
		Text message = new Text("");
		
		ListView<String> appointments = new ListView<>();
		appointments.setMaxSize(200, 200);
		//sets it so that only one item can be selected from the list view at a time
		appointments.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
		
		//shows every time slot except the ones this doctor already has booked on the chosen date
		Runnable refresh = () -> {
			LocalDate date = datePicker.getValue();
			appointments.getItems().setAll(times);
			if (date != null) {
				appointments.getItems().removeAll(bookedTimes(Path, docId, date));
			}
		};
		refresh.run();
		datePicker.setOnAction(_ -> refresh.run());
		
		
		Button selectTime = new Button("Confirm");
		selectTime.setOnMouseClicked((new EventHandler<MouseEvent>() {
			public void handle (MouseEvent event) {
				String time = appointments.getSelectionModel().getSelectedItem();
				LocalDate date = datePicker.getValue();
				
				if (time == null || date == null) {
					message.setText("Please choose a date and a time");
				}
				else if (bookAppointment(Path, docId, patientId, date, time)) {
					//booked, go back to the patient home screen where it now shows up
					primaryStage.setScene(backScene.get());
				}
				else {
					message.setText("That time is no longer available");
					refresh.run();
				}
			}
		}));
		
		//returns to the doctor list
		Button backButton = new Button("Back");
		backButton.setOnMouseClicked((new EventHandler<MouseEvent>() {
			public void handle (MouseEvent event) {
				primaryStage.setScene(doctorSelect(primaryStage, Path, patientId, backScene));
			}
		}));
		

		viewTimes.add(datePicker, 0, 0);
		viewTimes.add(appointments, 2, 2);
		viewTimes.add(selectTime, 3, 6);
		viewTimes.add(message, 2, 6);
		viewTimes.add(backButton, 0, 6);
		
		return scene;
	}
	

	/** One row of the appointment lists, e.g. "2026-08-01  10:00am  -  Dr. Sam Forst (Family Medicine)". */
	private static ListCell<Appointment> appointmentCell(Map<Integer, String> doctors) {
		return new ListCell<>() {
			@Override
			protected void updateItem(Appointment a, boolean empty) {
				super.updateItem(a, empty);
				if (empty || a == null) {
					setText(null);
				} else {
					setText(a.getAppointmentDate() + "  " + a.getTime() + "  -  "
							+ doctors.getOrDefault(a.getDoctorId(), "Unknown doctor"));
				}
			}
		};
	}

	// ------------------------------------------------------------------
	// Data access (shared with Main's booking screens)
	// ------------------------------------------------------------------

	/** Time slots already taken for this doctor on this date. */
	public static List<String> bookedTimes(String Path, int doctorId, LocalDate date) {
		List<String> taken = new ArrayList<>();
		for (String[] row : readRows(Path + APPOINTMENT_FILE)) {
			if (row.length >= 4 && row[0].trim().equals(String.valueOf(doctorId))
					&& row[2].trim().equals(date.toString())) {
				taken.add(row[3].trim());
			}
		}
		return taken;
	}

	/**
	 * Saves a new appointment.
	 *
	 * @return false if the doctor already has that slot (nothing is saved)
	 */
	public static boolean bookAppointment(String Path, int doctorId, int patientId, LocalDate date, String time) {
		if (bookedTimes(Path, doctorId, date).contains(time)) {
			return false;
		}
		List<String[]> rows = readRows(Path + APPOINTMENT_FILE);
		rows.add(new String[] { String.valueOf(doctorId), String.valueOf(patientId), date.toString(), time });
		return writeRows(Path + APPOINTMENT_FILE, rows);
	}

	/** Removes one appointment from the file. */
	private static boolean cancelAppointment(String Path, Appointment target) {
		List<String[]> rows = readRows(Path + APPOINTMENT_FILE);
		for (int i = 0; i < rows.size(); i++) {
			String[] r = rows.get(i);
			if (r.length >= 4 && r[0].trim().equals(String.valueOf(target.getDoctorId()))
					&& r[1].trim().equals(String.valueOf(target.getPatientId()))
					&& r[2].trim().equals(target.getAppointmentDate().toString())
					&& r[3].trim().equals(target.getTime())) {
				rows.remove(i);
				return writeRows(Path + APPOINTMENT_FILE, rows);
			}
		}
		return false;
	}

	/** Every appointment that belongs to this patient. */
	private static List<Appointment> loadAppointments(String Path, int patientId) {
		List<Appointment> result = new ArrayList<>();
		for (String[] r : readRows(Path + APPOINTMENT_FILE)) {
			if (r.length < 4) {
				continue;
			}
			try {
				if (Integer.parseInt(r[1].trim()) == patientId) {
					result.add(new Appointment(Integer.parseInt(r[0].trim()), patientId,
							LocalDate.parse(r[2].trim()), r[3].trim()));
				}
			} catch (NumberFormatException | DateTimeParseException e) {
				// skip a bad line rather than crash the whole screen
				System.err.println("Skipping bad appointment line: " + String.join("\t", r));
			}
		}
		return result;
	}

	/** doctor id -> "Dr. Name (Specialty)" */
	private static Map<Integer, String> loadDoctors(String Path) {
		Map<Integer, String> map = new HashMap<>();
		for (String[] r : readRows(Path + DOCTOR_FILE)) {
			if (r.length < 4) {
				continue;
			}
			try {
				map.put(Integer.parseInt(r[0].trim()), "Dr. " + r[1] + " (" + r[3] + ")");
			} catch (NumberFormatException e) {
				// ignore bad line
			}
		}
		return map;
	}

	private static String getPatientName(String Path, int patientId) {
		for (String[] r : readRows(Path + PATIENT_FILE)) {
			if (r.length >= 3 && r[0].trim().equals(String.valueOf(patientId))) {
				return r[1];
			}
		}
		return "Patient";
	}

	/**
	 * Changes the patient's username and optionally password.
	 *
	 * @return an error message, or null if it worked
	 */
	private static String updateProfile(String Path, int patientId, String newName, String newPass,
			String confirmPass) {
		if (newName.isEmpty()) {
			return "Username cannot be empty";
		}
		if (newName.contains("\t") || newName.contains("\n") || newPass.contains("\t") || newPass.contains("\n")) {
			return "Tabs and new lines are not allowed";
		}
		if (!newPass.isEmpty() && !newPass.equals(confirmPass)) {
			return "Passwords do not match";
		}

		List<String[]> rows = readRows(Path + PATIENT_FILE);
		int mine = -1;
		for (int i = 0; i < rows.size(); i++) {
			String[] r = rows.get(i);
			if (r.length < 3) {
				continue;
			}
			if (r[0].trim().equals(String.valueOf(patientId))) {
				mine = i;
			} else if (r[1].equals(newName)) {
				return "That username is already taken";
			}
		}
		if (mine == -1) {
			return "Could not find your account";
		}

		String[] row = rows.get(mine);
		row[1] = newName;
		if (!newPass.isEmpty()) {
			row[2] = newPass;
		}
		return writeRows(Path + PATIENT_FILE, rows) ? null : "Could not save changes";
	}

	// ------------------------------------------------------------------
	// File helpers
	// ------------------------------------------------------------------

	private static List<String[]> readRows(String file) {
		List<String[]> rows = new ArrayList<>();
		try {
			for (String line : Files.readAllLines(Paths.get(file))) {
				if (!line.isBlank()) {
					rows.add(line.split("\t", -1));
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return rows;
	}

	/** Writes rows back in the same format the rest of the app uses (no trailing new line). */
	private static boolean writeRows(String file, List<String[]> rows) {
		List<String> lines = new ArrayList<>();
		for (String[] r : rows) {
			lines.add(String.join("\t", r));
		}
		try {
			Files.writeString(Paths.get(file), String.join("\n", lines));
			return true;
		} catch (IOException e) {
			e.printStackTrace();
			return false;
		}
	}

	private static LocalTime parseTime(String time) {
		try {
			return LocalTime.parse(time, TIME_FORMAT);
		} catch (DateTimeParseException e) {
			return LocalTime.MIN;
		}
	}
}
