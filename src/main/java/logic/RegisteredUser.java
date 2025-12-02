package logic;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class RegisteredUser extends User {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
	private long id;

	private String username;
	private String email;
	private String passwdHash;
    private Statistics stats;

	public void manageTasks() {

	}

	public void manageFocusModes() {

	}

	public void viewStatistics() {

	}

}
