package logic;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type", discriminatorType = DiscriminatorType.STRING)

@DiscriminatorValue("FREE")
public class RegisteredUser extends User {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "user_id")
	private Long id;

    @Column(name = "username")
	private String username;

    @Column(name = "email")
	private String email;

    @Column(name = "pwd_hash")
	private String pwdHash;

    @OneToOne
    @JoinColumn(name = "stat_id", referencedColumnName = "stat_id")
    private Statistics stats;

    public RegisteredUser() {
        getSettings().setUserId(id);
    }

	public void manageTasks() {

	}

	public void manageFocusModes() {

	}

	public void viewStatistics() {

	}

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPwdHash(String pwdHash) {
        this.pwdHash = pwdHash;
    }

    public String getPwdHash() {
        return pwdHash;
    }
}
