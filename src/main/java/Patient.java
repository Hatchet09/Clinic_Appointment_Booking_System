
public class Patient {
	private int patientId;
	private String patientName;
	private String password;
	
	
	public Patient(int patientId, String patientName, String password) {
		this.patientId = patientId;
		this.patientName = patientName;
		this.password = password;
		
	}
	
	
	public int getPatientId() {
		return patientId;
	}
	
	public String getPatientName() {
		return patientName;
	}
	
	public String getPassword() {
		return password;
	}
	
	public boolean isPassword(String password) {
		return this.password.equals(password);
	}

}
