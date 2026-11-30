	import java.io.BufferedReader;
	import java.io.BufferedWriter;
	import java.io.FileReader;
	import java.io.IOException;
	import java.nio.file.FileSystems;
	import java.nio.file.Files;
	import java.nio.file.Path;
	import java.nio.file.StandardCopyOption;
	import java.nio.file.StandardOpenOption;
	import java.time.LocalDate;
	import java.util.function.Supplier;
	import java.util.stream.Stream;
	
	import javafx.event.EventHandler;
	import javafx.geometry.Insets;
	import javafx.geometry.Pos;
	import javafx.scene.Scene;
	import javafx.scene.control.Button;
	import javafx.scene.control.ChoiceBox;
	import javafx.scene.control.ComboBox;
	import javafx.scene.control.DateCell;
	import javafx.scene.control.DatePicker;
	import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TextField;
	import javafx.scene.input.MouseEvent;
	import javafx.scene.layout.GridPane;
	import javafx.scene.text.Text;
	import javafx.stage.Stage;
	
	public class AdminView {
		
		
		// ------------------------------------------------------
		//  DASHBOARD SCENE
		//------------------------------------------------------
		
		
		// creates the registration view for admin
		public static Scene registerView(Stage primaryStage, String Path, Supplier<Scene> logoutScene) {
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
			    	primaryStage.setScene(scheduleView(primaryStage, Path, logoutScene));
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
					   
					   
					   } else if (verify(userField.getText(),userType.getValue(),Path) == true){
						   passField.setText("");
						   userField.setText("");
						   text4.setText("Account Aleady Exists");
						   text4.setVisible(true);
					   
					   
					   } else {
						   Boolean maxHit = register(userField.getText(),passField.getText(),userType.getValue(),docType.getValue(),Path);
						   passField.setText("");
						   userField.setText("");
						     
						   if (maxHit) {
							   text4.setText("Cannot Exceed Max Number of Users of this Type ");
							   text4.setVisible(true);
						   }
					   }
				   }
			}));
			
			
			//adds a logout button to return to login screen
			Button logoutButton = new Button ("Logout");
			logoutButton.setOnMouseClicked((new EventHandler<MouseEvent>() {
	
				@Override
				public void handle(MouseEvent event) {
					primaryStage.setScene(logoutScene.get());
					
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
		
		
		
		//creates the admin view for schedule
		private static Scene scheduleView(Stage primaryStage, String Path, Supplier<Scene> logoutScene) {
			GridPane adminSetup = new GridPane();
			Scene scene = new Scene(adminSetup);
			ListView<String> appointments = new ListView<>();
			appointments.setMaxSize(200, 200);
			appointments.setDisable(true);
			appointments.setVisible(false);
			
			
			Text text6 = new Text("Change View");
			
			DatePicker datePicker = new DatePicker(LocalDate.now());
			datePicker.setDayCellFactory(_ -> new DateCell() {
				@Override
				public void updateItem(LocalDate item, boolean empty) {
					super.updateItem(item, empty);
					setDisable(empty || item.isBefore(LocalDate.now()));
				}
			});
			datePicker.setVisible(false);
			datePicker.setDisable(true);
			
			
			Button delete = new Button("Delete");
			delete.disableProperty().bind(appointments.getSelectionModel().selectedItemProperty().isNull());
			
			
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
			
			Button edit = new Button("Edit");
			edit.disableProperty().bind(appointments.getSelectionModel().selectedItemProperty().isNull());
			
			
			edit.setVisible(false);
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
		        
		        appointments.setVisible(true);
		        appointments.setDisable(false);
		        
		        edit.setVisible(true);
		        delete.setVisible(true);
		        
		        //refreshes the variables in appointments when doctor is changed
		        try (BufferedReader br = new BufferedReader(new FileReader(Path + "\\appointments.txt"))) {
		        	LocalDate selected = datePicker.getValue();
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
		        		
		        		
		        		} else {
		                		continue;
		        		
		        		}
		        	}
		        
		        } catch (IOException e) {
		            e.printStackTrace();
		        }
			});
			
			
			Text text = new Text("Admin View");
			Text spacer = new Text("  ");
			
			ChoiceBox<String> viewType = new ChoiceBox<>();
			viewType.getItems().addAll("Schedule", "Register");
			viewType.setValue("Schedule");
			
			viewType.setOnAction(_ -> {
			    String selected = viewType.getValue();
			    if (selected.equals("Register")) {
			    	primaryStage.setScene(registerView(primaryStage, Path, logoutScene));
			    }
			});
			
			edit.setOnMouseClicked((new EventHandler<MouseEvent>() {
				@Override
				public void handle(MouseEvent arg0) {
					int selectedIndex = appointments.getSelectionModel().getSelectedIndex();
					String selected= appointments.getSelectionModel().getSelectedItem();
					if (selectedIndex != -1) {
						primaryStage.setScene(editApp(primaryStage, Path, selected, logoutScene));
					}
					
				}
				}));
			//establishing the date that the appointments are pulled from
			
			datePicker.setOnAction(_ -> {
			    LocalDate selected = datePicker.getValue();
			    
		        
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
		        		
		        		
		        		} else {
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
					primaryStage.setScene(logoutScene.get());
					
				}
				
			}));
			
			adminSetup.setHgap(15);
			adminSetup.setVgap(10);
			adminSetup.setPadding(new Insets(20));	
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
		
		
		
		
		
		private static Scene editApp(Stage primaryStage, String Path, String Appointment, Supplier<Scene> logoutScene) {
			GridPane adminSetup = new GridPane();
			Scene scene = new Scene(adminSetup);
			
			Text text = new Text("Admin View");
			Text text4 = new Text("Edit Appointment");
			Text text2 = new Text("Date (YYYY-MM-DD)");
			Text text5 = new Text("Error: Please Try Agian");
			Text text3 = new Text("Time (HH:MM)(am/pm)");
			text5.setVisible(false);
			
			String[] oldApp = Appointment.split("\t");
			
			String[] times = {"8:00am", "8:30am", "9:00am", "9:30am", "10:00am", "10:30am", "11:00am", "11:30am", "12:00pm", "12:30pm", 
					"1:00pm", "1:30pm", "2:00pm", "2:30pm", "3:00pm", "3:30pm", "4:00pm"};
			
			ListView<String> timePicker = new ListView();
			timePicker.setMaxSize(200, 200);
			timePicker.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
			
			//sets appointment time options to always be the given times in array times
			timePicker.getItems().setAll(times);
			
			DatePicker datePicker = new DatePicker(LocalDate.now());
			
			//sets it so you can only select dates that are today or later
			datePicker.setDayCellFactory(_ -> new DateCell() {
				@Override
				public void updateItem(LocalDate item, boolean empty) {
					super.updateItem(item, empty);
					setDisable(empty || item.isBefore(LocalDate.now()));
				}
			});
			
			
			Text spacer = new Text("  ");
			
			Button backButton = new Button("Back");
			backButton.setOnMouseClicked((new EventHandler<MouseEvent>() {
				public void handle(MouseEvent event) {
					primaryStage.setScene(scheduleView(primaryStage, Path, logoutScene));
				}
			}));
			
			
			Button save = new Button("Save");
			save.setOnMouseClicked((new EventHandler<MouseEvent>() {
				@Override
				public void handle(MouseEvent arg0) {
					if (datePicker.getValue() != null && timePicker.getSelectionModel().selectedItemProperty() != null) {
						
						boolean found = false;
						Path filePath = FileSystems.getDefault().getPath(Path, "appointments.txt");
						
						String time = timePicker.getSelectionModel().getSelectedItem();
						String date = datePicker.getValue().toString();
						
						String newApp = oldApp[0] + '\t' + oldApp[1] + '\t' + datePicker +'\t'+timePicker;
						
						try (BufferedReader br = new BufferedReader(new FileReader(Path + "\\appointments.txt"))) {
				            
							String line;
				            
				            while ((line = br.readLine()) != null) {
				            	found = false;
				            	String[] columnA = line.split("\t");
				            	String[] columnB = newApp.split("\t");
				            	
				                if(columnB[0].equals(columnA[2]) && columnB[2].equals(columnA[2]) && columnB[3].equals(columnA[3])){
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
			            	
			            	primaryStage.setScene(scheduleView(primaryStage, Path, logoutScene));
			            }
						
						
					} else {
						text5.setText("Error: Please Try Again");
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
			adminSetup.add(datePicker, 3, 3);
			adminSetup.add(text2, 4, 3);
			adminSetup.add(timePicker, 3, 4);
			adminSetup.add(save, 3, 5);
			adminSetup.add(text3, 4, 4);
			adminSetup.add(backButton, 3, 7);
		    
			return scene;
		}
		
		
		
		
		
		// ------------------------------------------------------
		//  Helper Methods
		//------------------------------------------------------
		
		
		// confirms that when registering an account it has a distinct username
		private static boolean verify(String username ,String user,String Path){
			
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
		private static boolean register(String username, String password, String user, String specialty,String Path) {
			
			Path filePath = FileSystems.getDefault().getPath(Path, user.toLowerCase()+ "Details.txt");
			try (Stream<String> lines = Files.lines(filePath)) {
				
				int num = Math.toIntExact(lines.count())+1;
				
				if (user.equals("Doctor")){
					
					//checks to make sure there is less than 50 doctors before adding another doctor
					if (num < 50) {
						Files.writeString(filePath,"\n"+num+"\t"+username+"\t"+password+"\t"+specialty,StandardOpenOption.APPEND);
						return true;
						
					} else {
						return false;
					}
						
				} else {
					
					//checks to make sure there is less than 500 patients before adding another patient
					if (num < 500) {
						Files.writeString(filePath,"\n"+num+"\t"+username+"\t"+password ,StandardOpenOption.APPEND);
						return true;
						
					} else {
						return false;
					}
					
				}
				
			} catch (IOException e) {
	            e.printStackTrace();
	        }
			
			return true;
		}
	
		
	
		private static String docDetail(String Path, String docName) {
			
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
	
		
		private static void deleteFrom(Path filePath, String toBeRemoved) throws IOException {
			
			Path tempFile = Files.createTempFile("temp_", ".txt");
		    
			try (BufferedReader reader = Files.newBufferedReader(filePath);
		         
					BufferedWriter writer = Files.newBufferedWriter(tempFile)) {
	
				String currentLine;
				while ((currentLine = reader.readLine()) != null) {
					
					if (currentLine.trim().equals(toBeRemoved.trim())) {	
		    	 			
		    	 		} else {
		    	            writer.write(currentLine);
		    		        writer.newLine();
		                
		    	 		}
		    	 	}
			}
			
			Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING);
			
		}
		
		
		
		private static String editTo(Path filePath, String toBeEdited, String old) throws IOException {
			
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
					
					} else {
						writer.write(currentLine);
						writer.newLine();
					}
				}
			}
			
			Files.move(tempFile, filePath, StandardCopyOption.REPLACE_EXISTING);
			return editedLine;
			
		}
		
		
	}
