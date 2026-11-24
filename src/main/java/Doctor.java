
public class Doctor {
	private int doctorId;
	private String doctorName;
	private String specialty;	//note add structure for max of 10 later
	private String password;
	private boolean weeklySchedule[];	//determines whether doctor works on given day
	
	public Doctor(int doctorId, String doctorName, String password, String specialty, boolean workDays[]) {
		this.doctorId = doctorId;
		this.doctorName = doctorName;
		this.specialty = specialty;
		this.password = password;
		this.weeklySchedule = workDays.clone();  //clones the memory values from the boolean array
	}
	
	
	public int getDoctorId() {
		return doctorId;
	}
	
	public String getDoctorName() {
		return doctorName;
	}
	
	public String getSpecialty() {
		return specialty;
	}
	
	public String getPassword() {
		return password;
	}
	
}
