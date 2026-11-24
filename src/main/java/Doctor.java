
public class Doctor {
	int doctorID;
	private String doctorName;
	private String department;
	private String password;
	private boolean weeklySchedule[];	//determines whether doctor works on given day
	
	public Doctor(int docID, String docName, String password, String depart, boolean workDays[]) {
		this.doctorID = docID;
		this.doctorName = docName;
		this.department = depart;
		this.password = password;
		this.weeklySchedule = workDays.clone();  //clones the memory values for the boolean array
	}
	
	
	
}
