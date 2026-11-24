
public class Admin {
	private int adminId;
	private String adminName;
	private String password;
	
	public Admin(int adminId, String adminName, String password) {
		this.adminId = adminId;
		this.adminName = adminName;
		this.password = password;
		
	}
	
	public int getAdminId() {
		return adminId;
	}
	
	public String getAdminName() {
		return adminName;
	}
	
	public String getPassword() {
		return password;
	}
	
	public boolean isPassword(String password) {
		return this.password.equals(password);
	}
	
}
