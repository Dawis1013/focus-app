package logic;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type", discriminatorType = DiscriminatorType.STRING)

@DiscriminatorValue("FREE")
public class RegisteredUser extends User {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
	protected Long id;

    @Column(name = "username")
	protected String username;

    @Column(name = "email")
	protected String email;

    @Column(name = "pwd_hash")
	protected String passwdHash;
    protected Statistics stats;

	public void manageTasks() {

	}

	public void manageFocusModes() {

	}

	public void viewStatistics() {

	}

    public String getPasswdHash() {
        return passwdHash;
    }
}
