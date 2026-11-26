import java.time.LocalDate;
import java.time.DayOfWeek;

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
	
	//a way to check if the password is correct without exposing it
	public boolean isPassword(String password) {
		return this.password.equals(password);
	}
	
	//checks whether the given day is a day the doctor works on where 1 is Monday and 7 is Sunday
	public boolean worksOnDay(LocalDate day) {
		return weeklySchedule[day.getDayOfWeek().getValue()-1];
	}
	
}
