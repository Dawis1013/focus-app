package logic;

import jakarta.persistence.*;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;

import java.util.*;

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

    @Transient
    private final List<FocusMode> focusModes;
    @Transient
    private ObjectProperty<FocusMode> currentFocusMode;



    public RegisteredUser() {
        getSettings().setUserId(id);

        FocusMode generalFocusMode = new FocusMode("Domov");
        this.focusModes = new ArrayList<>(List.of(generalFocusMode));
        this.currentFocusMode = new SimpleObjectProperty<>(generalFocusMode);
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

    public List<FocusMode> getFocusModes() {
        return focusModes;
    }

    public FocusMode getCurrentFocusMode() {
        return currentFocusMode.get();
    }

    public ObjectProperty<FocusMode> currentFocusModeProperty() {
        return currentFocusMode;
    }

    public void setCurrentFocusMode(FocusMode currentFocusMode) {
        if (focusModes.contains(currentFocusMode)) {
            this.currentFocusMode.set(currentFocusMode);
        }
    }
}
