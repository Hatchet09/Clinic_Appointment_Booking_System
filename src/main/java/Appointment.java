import java.time.LocalDate;

public class Appointment {
	int doctorId;
	private int patientId;
	private LocalDate appointmentDate;
	private String time;
	
	public Appointment(int doctorId, int patientId, LocalDate appointmentDate, String time) {
		this.doctorId = doctorId;
		this.patientId = patientId;
		this.appointmentDate = appointmentDate;
		this.time = time;
		
	}
}
