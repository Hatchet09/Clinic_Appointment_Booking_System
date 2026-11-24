package application;
	
import java.io.FileReader;
import java.io.IOException;
import java.io.BufferedReader;
import java.time.LocalDate;
import java.time.chrono.Chronology;
import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.text.Text;


public class Main extends Application {
	@Override
	public void start(Stage primaryStage) {
		try {

			Scene scene = new Scene(initializeLog(primaryStage));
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
private Scene initializeAdmin(){
		
		GridPane mainSetup = new GridPane();
		Scene scene = new Scene(mainSetup);
		DatePicker datePicker = new DatePicker(LocalDate.now());
		Chronology date = datePicker.getChronology();
		mainSetup.setMinSize(400, 200); 
		mainSetup.setAlignment(Pos.CENTER);
		mainSetup.add(datePicker, 1,1);
		return scene;
	}
	private Scene initializeDoctor(){
	
		GridPane mainSetup = new GridPane();
		Scene scene = new Scene(mainSetup);
		DatePicker datePicker = new DatePicker(LocalDate.now());
		Chronology date = datePicker.getChronology();
		mainSetup.setMinSize(400, 200); 
		mainSetup.setAlignment(Pos.CENTER);
		mainSetup.add(datePicker, 1,1);
		return scene;
}
	private Scene initializePatient(){
		
		GridPane mainSetup = new GridPane();
		Scene scene = new Scene(mainSetup);
		DatePicker datePicker = new DatePicker(LocalDate.now());
		Chronology date = datePicker.getChronology();
		mainSetup.setMinSize(400, 200); 
		mainSetup.setAlignment(Pos.CENTER);
		mainSetup.add(datePicker, 1,1);
		return scene;
	}
	
	private GridPane initializeLog(Stage primaryStage) {
		GridPane logSetup = new GridPane();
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
				   if (login(userField.getText(),passField1.getText(), userType.getValue()) == true){
					   String user = userType.getValue();
					   switch(user){
					   		case("Patient"):
					   			primaryStage.setScene(initializePatient());
					   		case("Doctor"):
					   			primaryStage.setScene(initializeDoctor());
					   		case("admin"):
					   			primaryStage.setScene(initializeAdmin());
						   
					   }
					   
				   }
				   else {
					   passField2.setText(null);
					   passField1.setText(null);
					   userField.setText(null);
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
		return logSetup;  
	    
		
	}
	private boolean login(String username, String password, String User) {
		String path = "C:\\Users\\ahh\\eclipse\\workspace\\3220\\src\\application\\" + User.toLowerCase()+ "Details.txt";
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
	
}


