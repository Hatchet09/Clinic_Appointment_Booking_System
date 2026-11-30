
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.time.LocalDate;
import java.time.chrono.Chronology;
import java.util.stream.Stream;
import javafx.application.Application;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.event.EventHandler;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.SelectionMode;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;


public class Main extends Application {
	@Override
	public void start(Stage primaryStage) {
		String Path = "C:\\Users\\ahh\\eclipse\\workspace\\3220\\src\\application\\";
		try {
			Scene scene = initializeLog(primaryStage,Path);
			scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
			primaryStage.setScene(scene);
			primaryStage.show();
		} catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	public static void main(String[] args) {
		
		launch(args);
	}
	
	
	//creates the admin view for schedule
	private Scene scheduleView(Stage primaryStage,String Path) {
		GridPane adminSetup = new GridPane();
		Scene scene = new Scene(adminSetup);
		ListView<String> appointments = new ListView<>();
		appointments.setDisable(true);
		appointments.setVisible(false);
		appointments.setMaxSize(200, 75);
		Text text6 = new Text("Change View");
		DatePicker datePicker = new DatePicker(LocalDate.now());
		datePicker.setVisible(false);
		datePicker.setDisable(true);
		Button delete =new Button("Delete");
		delete.setOnMouseClicked((new EventHandler<MouseEvent>() {
			@Override
			public void handle(MouseEvent arg0) {
				Path filePath = FileSystems.getDefault().getPath(Path, "appointments.txt");
				int selectedIndex = appointments.getSelectionModel().getSelectedIndex();
				String selected= appointments.getSelectionModel().getSelectedItem();
				if (selectedIndex != -1) {
					appointments.getItems().remove(selectedIndex);
				}
				try {
					deleteFrom(filePath, selected);
				} catch (IOException e) {
					e.printStackTrace();
				}
				
			}
			}));
		
		Button edit =new Button("Edit");
		
		edit.setDisable(true);
		edit.setVisible(false);
		delete.setDisable(true);
		delete.setVisible(false);
		ComboBox<String> docNames = new ComboBox<>();
		try (BufferedReader br = new BufferedReader(new FileReader(Path + "\\doctorDetails.txt"))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] columns = line.split("\\t", -1);
                	docNames.getItems().addAll(columns[1]);
                }
        } catch (IOException e) {
            e.printStackTrace();
        }
		docNames.setPromptText("Choose a Doctor");
		docNames.setOnAction(_ -> {
	        datePicker.setVisible(true);
	        datePicker.setDisable(false);
	        
	        
		});
		Text text = new Text("Admin View");
		Text spacer = new Text("  ");
		
		ChoiceBox<String> viewType = new ChoiceBox<>();
		viewType.getItems().addAll("Schedule", "Register");
		viewType.setValue("Schedule");
		
		viewType.setOnAction(_ -> {
		    String selected = viewType.getValue();
		    if (selected.equals("Register")) {
		    	primaryStage.setScene(registerView(primaryStage,Path));
		    }
		});
		
		edit.setOnMouseClicked((new EventHandler<MouseEvent>() {
			@Override
			public void handle(MouseEvent arg0) {
				int selectedIndex = appointments.getSelectionModel().getSelectedIndex();
				String selected= appointments.getSelectionModel().getSelectedItem();
				if (selectedIndex != -1) {
					primaryStage.setScene(editApp(primaryStage,Path,selected));
				}
				
			}
			}));
		//establishing the date that the appointments are pulled from
		
		datePicker.setOnAction(_ -> {
		    LocalDate selected = datePicker.getValue();
		    delete.setVisible(true);
	        delete.setDisable(false);
	        edit.setVisible(true);
	        edit.setDisable(false);
			appointments.setVisible(true);
	        appointments.setDisable(false);
		    try (BufferedReader br = new BufferedReader(new FileReader(Path + "\\appointments.txt"))) {
	            String line;
	            appointments.getItems().clear();
	            String docName = docNames.getValue();
	            while ((line = br.readLine()) != null) {
	                String[] columns = line.split("\\t", -1);
	                	  String docID = docDetail(Path, docName);
	                	if(selected.toString().equals(columns[2])&& docID.equals(columns[0])){
	                		String temp = "";
	                		for(int i=0; i < columns.length; i++) {
	                			temp+=(columns[i] +'\t');
	                		}
	                		appointments.getItems().add(temp);
	                	}
	                	else {
	                		continue;
	                	}
	            }
	        } catch (IOException e) {
	            e.printStackTrace();
	        }
		});
		
		
		//logs out of admin
		Button logoutButton = new Button("Logout");
		logoutButton.setOnMouseClicked((new EventHandler<MouseEvent>() {

			@Override
			public void handle(MouseEvent event) {
				primaryStage.setScene(initializeLog(primaryStage,Path));
				
			}
			
		}));
		
			
		adminSetup.setMinSize(400, 200); 
		adminSetup.setAlignment(Pos.CENTER);
		adminSetup.add(text, 1, 0);
		adminSetup.add(text6, 3, 1);
		adminSetup.add(spacer, 3, 2);
	    adminSetup.add(docNames, 2, 2);
	    adminSetup.add(appointments, 2, 4);
	    adminSetup.add(delete, 2, 5);
	    adminSetup.add(edit, 3, 5);
	    adminSetup.add(datePicker, 2,3);
	    adminSetup.add(viewType, 3, 2);
	    adminSetup.add(logoutButton, 0, 6);
	    
		return scene;
	}
	
	private Scene editApp(Stage primaryStage,String Path, String Appointment) {
		GridPane adminSetup = new GridPane();
		Scene scene = new Scene(adminSetup);
		Text text = new Text("Admin View");
		Text text4 = new Text("Edit Appointment");
		Text text2 = new Text("Date (YYYY-MM-DD)");
		Text text5 = new Text("Error: Please Try Agian");
		Text text3 = new Text("Time (HH:MM)");
		text5.setVisible(false);
		String[] oldApp = Appointment.split("\t");
		TextField textField1 = new TextField(oldApp[2]);
		TextField textField2 = new TextField(oldApp[3]);
		Text spacer = new Text("  ");
		Button save =new Button("Save");
		save.setOnMouseClicked((new EventHandler<MouseEvent>() {
			@Override
			public void handle(MouseEvent arg0) {
				if (textField1.getText().matches("\\d{4}-\\d{2}-\\d{2}")&& textField2.getText().matches("([01]\\d|2[0-3]):[0-5]\\d")) {
					
					boolean found = false;
					Path filePath = FileSystems.getDefault().getPath(Path, "appointments.txt");
					String newApp = oldApp[0] + '\t' + oldApp[1] +'\t'+textField1.getText()+'\t'+textField2.getText();
					try (BufferedReader br = new BufferedReader(new FileReader(Path + "\\appointments.txt"))) {
			            String line;
			            while ((line = br.readLine()) != null) {
			            	found = false;
			                if(newApp == line){
			                		textField1.clear();
			                		textField2.clear();
			                		text5.setText("Appointment Exists: Try Again");
			                		found = true;
			                		break;
			                }
			            }
			            
			        } catch (IOException e) {
			            e.printStackTrace();
			        }
					if(found == false){
		            	try {
							editTo(filePath, newApp, Appointment);
						} catch (IOException e) {
							e.printStackTrace();
						}
		            	primaryStage.setScene(scheduleView(primaryStage,Path));
		            }
					
				}
				else {
					textField1.clear();
					textField2.clear();
					text5.setVisible(true);
				}
			}
			}));
		
		adminSetup.setMinSize(400, 200); 
		adminSetup.setAlignment(Pos.CENTER);
		adminSetup.add(text, 1, 0);
		adminSetup.add(spacer, 2, 0);
		adminSetup.add(text4, 3, 0);
		adminSetup.add(text5, 3, 6);
		adminSetup.add(textField1, 3, 3);
		adminSetup.add(text2, 4, 3);
		adminSetup.add(textField2, 3, 4);
		adminSetup.add(save, 3, 5);
		adminSetup.add(text3, 4, 4);
		
	    
		return scene;
	}
	// creates the registration view for admin
	private Scene registerView(Stage primaryStage,String Path) {
		GridPane adminSetup = new GridPane();
		Scene scene = new Scene(adminSetup);
		Text text1 = new Text("Username");
		Text text2 = new Text("Password");
		Text text3 = new Text("User");
		TextField userField = new TextField();
		TextField passField = new TextField();
		Text text4 = new Text("Account Already Exsits");
		Text text5 = new Text("Admin View");
		Text text6 = new Text("Change View");
		
		text4.setVisible(false);
		
		ComboBox<String> docType = new ComboBox<>();
		docType.getItems().addAll("Family Medicine", "Internal Medicine", "Pediatrics", "Gynecology", "Emergency Medicine", "Surgery", "Psychiatry", "Cardiology", "Dermatology", "Radiology");
		docType.setPromptText("Choose a Specialty");
		docType.setVisible(false);
		docType.setDisable(true);
		
		ChoiceBox<String> userType = new ChoiceBox<>();
		userType.getItems().addAll("Doctor", "Patient");
		userType.setValue("Patient");
		userType.setOnAction(_ -> {
		    String selected = userType.getValue();
		    if (selected.equals("Doctor")) {
		    	docType.setVisible(true);
		        docType.setDisable(false);
		    } 
		    else if (selected.equals("Patient")) {
		    	docType.setVisible(false);
		        docType.setDisable(true);
		    }
		});
		
		ChoiceBox<String> viewType = new ChoiceBox<>();
		viewType.getItems().addAll("Schedule", "Register");
		viewType.setValue("Register");
		viewType.setOnAction(_ -> {
		    String selected = viewType.getValue();
		    if (selected.equals("Schedule")) {
		    	primaryStage.setScene(scheduleView(primaryStage,Path));
		    }
		});
		
		Button button1 = new Button ("Register");
		button1.setOnMouseClicked((new EventHandler<MouseEvent>() { 
			   public void handle(MouseEvent event) {
				   if(userField.getText().equals("") || passField.getText().equals("")) {
					   passField.setText("");
					   userField.setText("");
					   text4.setText("Please Enter Details");
					   text4.setVisible(true);
				   }
				   else if (verify(userField.getText(),userType.getValue(),Path) == true){
					   passField.setText("");
					   userField.setText("");
					   text4.setText("Account Aleady Exsits");
					   text4.setVisible(true);
				   }
				   else {
					   register(userField.getText(),passField.getText(),userType.getValue(),docType.getValue(),Path );
					   passField.setText("");
					   userField.setText("");
					   
					   
				   }
			   }
		}));
		
		
		//adds a logout button to return to login screen
		Button logoutButton = new Button ("Logout");
		logoutButton.setOnMouseClicked((new EventHandler<MouseEvent>() {

			@Override
			public void handle(MouseEvent event) {
				primaryStage.setScene(initializeLog(primaryStage,Path));
				
			}
			
			
		}));
		
		adminSetup.setMinSize(400, 200); 
		adminSetup.setAlignment(Pos.CENTER);
		adminSetup.add(viewType, 3, 1);
		adminSetup.add(text5, 1, 0);
		adminSetup.add(userType, 2, 1);
		adminSetup.add(text1, 1, 2); 
	    adminSetup.add(userField, 2, 2); 
	    adminSetup.add(text2, 1, 3);
	    adminSetup.add(text3, 1, 1);
	    adminSetup.add(text4, 2, 5);
	    adminSetup.add(text6, 3, 0);
	    adminSetup.add(docType, 3, 2);
	    adminSetup.add(passField, 2, 3);
	    adminSetup.add(button1, 2, 4);
	    adminSetup.add(logoutButton, 0, 6);
	    return(scene);
	}
	
	
	//creates initial doctor view
	//View their daily and weekly schedule and Consult patient details for an upcoming appointment
	private Scene initializeDoctor(Stage primaryStage,String Path){
		GridPane docSetup = new GridPane();
		Scene scene = new Scene(docSetup);
		DatePicker datePicker = new DatePicker(LocalDate.now());
		Chronology date = datePicker.getChronology();
		docSetup.setMinSize(400, 200); 
		docSetup.setAlignment(Pos.TOP_CENTER);
		docSetup.add(datePicker, 0,6);
		return scene;
	}
	//creates initial patient view
	//Register and manage their personal profile.
	//Browse available doctors by specialty
	//Book an appointment at an available time slot
	//View upcoming and past appointments
	//Cancel an upcoming appointment
	
	private Scene initializePatient(Stage primaryStage,String Path,int patientId){
		//the patient screen itself lives in PatientView.java
		return PatientView.dashboard(primaryStage, Path, patientId,
				() -> doctorSelect(primaryStage, Path, patientId),
				() -> initializeLog(primaryStage, Path));
	}
	
	
	private Scene doctorSelect(Stage primaryStage, String Path, int patientId) {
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
					primaryStage.setScene(appointmentSelect(primaryStage, Path, docId, patientId));
					
				}
			}
		}));
		
		//returns to the patient home screen
		Button backButton = new Button("Back");
		backButton.setOnMouseClicked((new EventHandler<MouseEvent>() {
			public void handle (MouseEvent event) {
				primaryStage.setScene(initializePatient(primaryStage, Path, patientId));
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
	
			
	private Scene appointmentSelect(Stage primaryStage, String Path, int docId, int patientId) {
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
				appointments.getItems().removeAll(PatientView.bookedTimes(Path, docId, date));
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
				else if (PatientView.bookAppointment(Path, docId, patientId, date, time)) {
					//booked, go back to the patient home screen where it now shows up
					primaryStage.setScene(initializePatient(primaryStage, Path, patientId));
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
				primaryStage.setScene(doctorSelect(primaryStage, Path, patientId));
			}
		}));
		

		viewTimes.add(datePicker, 0, 0);
		viewTimes.add(appointments, 2, 2);
		viewTimes.add(selectTime, 3, 6);
		viewTimes.add(message, 2, 6);
		viewTimes.add(backButton, 0, 6);
		
		return scene;
	}
	
	
	//Initial login screen
	private Scene initializeLog(Stage primaryStage,String Path) {
		GridPane logSetup = new GridPane();
		Scene scene = new Scene(logSetup);
		Text text1 = new Text("Username");
		Text text2 = new Text("Password");
		Text text3 = new Text("User");
		TextField userField = new TextField();
		TextField passField1 = new PasswordField();
		TextField passField2 = new TextField();
		Text text4 = new Text("No Account Found, Please Try Again");
		text4.setVisible(false);
		ChoiceBox<String> userType = new ChoiceBox<>();
		userType.getItems().addAll("Doctor", "Admin", "Patient");
		userType.setValue("Patient");
		passField2.setDisable(true);
		passField2.setVisible(false);
		
		
		Button button1 = new Button ("Login");
		button1.setOnMouseClicked((new EventHandler<MouseEvent>() { 
			   public void handle(MouseEvent event) {
				   if(userField.getText().equals("") || passField1.getText().equals("")) {
					   passField2.setText("");
					   passField1.setText("");
					   userField.setText("");
					   text4.setVisible(true);
				   }
					   
				   else if (login(userField.getText(),passField1.getText(), userType.getValue(),Path) == true){
					   String user = userType.getValue();
					   switch(user){
					   		case("Patient"):
					   			primaryStage.setScene(initializePatient(primaryStage,Path,getUserId(userField.getText(),"Patient",Path)));
					   			break;
					   		case("Doctor"):
					   			primaryStage.setScene(initializeDoctor(primaryStage,Path));
					   			break;
					   		case("Admin"):
					   			primaryStage.setScene(registerView(primaryStage,Path));
					   			break;
					   }
				   }
				   else {
					   passField2.setText("");
					   passField1.setText("");
					   userField.setText("");
					   text4.setVisible(true);
				   }
			   }
			}));
		
		
		Button button2 = new Button("Show Password");
		button2.setOnMousePressed((new EventHandler<MouseEvent>() { 
			   public void handle(MouseEvent event) {
				   passField2.setText(passField1.getText());
				   passField2.setVisible(true);
				   passField2.setDisable(false);
				   passField1.setVisible(false);
			   }
		}));
		button2.setOnMouseReleased((new EventHandler<MouseEvent>() { 
			   public void handle(MouseEvent event) {
				   passField2.setVisible(false);
				   passField1.setVisible(true);
				   passField2.setDisable(true);
			   }
		}));
		logSetup.setMinSize(400, 200); 
		logSetup.setAlignment(Pos.CENTER);
		logSetup.add(text1, 1, 1); 
	    logSetup.add(userField, 2, 1); 
	    logSetup.add(text2, 1, 2);     
	    logSetup.add(userType,2, 0);
	    logSetup.add(text3, 1, 0);
	    logSetup.add(text4, 2, 4);
	    logSetup.add(passField1, 2, 2); 
	    logSetup.add(passField2, 2, 2); 
	    logSetup.add(button2, 3, 2);
	    logSetup.add(button1, 2, 3);
		return scene;  
	}
	
	
	//finds the id (first column) of the account with this username, -1 if there is none
	private int getUserId(String username, String user, String Path) {
		String path = Path + user.toLowerCase()+ "Details.txt";
		try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] columns = line.split("\\t", -1);
                if(username.equals(columns[1])) {
                	return Integer.parseInt(columns[0].trim());
                }
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
		return -1;
	}
	
	
	//verifies the login information
	private boolean login(String username, String password, String User,String Path) {
		String path = Path + User.toLowerCase()+ "Details.txt";
		try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] columns = line.split("\\t", -1);
                if(username.equals(columns[1]) && password.equals(columns[2])) {
                	return true;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
		return false;
	}
	
	
	// confirms that when registering an account it has a distinct username
	private boolean verify(String username ,String user,String Path){
		String path = Path + user.toLowerCase()+ "Details.txt";
		try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] columns = line.split("\\t", -1);
                if(username.equals(columns[1])) {
                	return true;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
		return false;
	}
	
	
	//prints to the file to save the information given when registering
	private void register(String username, String password, String user, String specialty,String Path) {
		Path filePath = FileSystems.getDefault().getPath(Path, user.toLowerCase()+ "Details.txt");
		try (Stream<String> lines = Files.lines(filePath)) {
			int num = Math.toIntExact(lines.count())+1;
			if (user.equals("Doctor")){
			Files.writeString(filePath,"\n"+num+"\t"+username+"\t"+password+"\t"+specialty,StandardOpenOption.APPEND);
			}
			else {
				Files.writeString(filePath,"\n"+num+"\t"+username+"\t"+password ,StandardOpenOption.APPEND);
			}
		} catch (IOException e) {
            e.printStackTrace();
        }
		
	}


	private String docDetail(String Path, String docName) {
		try (BufferedReader reader = new BufferedReader(new FileReader(Path + "doctorDetails.txt"))) {
			String line;
			String docId = "";
	        while ((line = reader.readLine()) != null) {

	        	//-1 in line.split() sets the size of the array to be positive
	            String[] columns = line.split("\t", -1);
	            if(columns[1].equals(docName)) {
	            	docId = columns[0];
	            }
	            
	            
	        }   
	        return docId;
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
		
		
	}

	
	private void deleteFrom(Path filePath, String toBeRemoved) throws IOException {
		Path tempFile = Files.createTempFile("temp_", ".txt");
	     try (BufferedReader reader = Files.newBufferedReader(filePath);
	         BufferedWriter writer = Files.newBufferedWriter(tempFile)) {

	    	 String currentLine;
	            while ((currentLine = reader.readLine()) != null) {
	                if (currentLine.trim().equals(toBeRemoved.trim())) {
	                }
	                else {
	    	            writer.write(currentLine);
	    		        writer.newLine();
	                }
	            }
	        }
	     Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING);
	}
	
	private String editTo(Path filePath, String toBeEdited, String old) throws IOException {
		Path tempFile = Files.createTempFile("temp_", ".txt");
		String editedLine = "";
	     try (BufferedReader reader = Files.newBufferedReader(filePath);
	         BufferedWriter writer = Files.newBufferedWriter(tempFile)) {

	    	 String currentLine;
	            while ((currentLine = reader.readLine()) != null) {
	                if (currentLine.trim().equals(old.trim())) {
	                	editedLine = toBeEdited;
	                    writer.write(editedLine);
	                    writer.newLine();
	                }
	                else {
	    	            writer.write(currentLine);
	    		        writer.newLine();
	                }
	            }
	        }
	     Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING);
		 return editedLine;
	}
}
