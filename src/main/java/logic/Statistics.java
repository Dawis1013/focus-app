package logic;

import jakarta.persistence.*;
import logic.datahandling.AccountSession;

import java.util.HashMap;
import java.util.Map;
import java.util.Date;

@Entity
@Table(name = "statistics")
public class Statistics {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "stat_id")
    private Long id;

	@ElementCollection
	@CollectionTable(name = "statistics_data", joinColumns = @JoinColumn(name = "stat_id"))
	@MapKeyColumn(name = "date")
	@Column(name = "data_value")  // Changed from "value" - reserved word in H2
	private Map<Date, Integer> data = new HashMap<>();

	//TODO not efficient might delete it
	@Column(name = "finished_tasks")
	private int finishedTasks;

	public void generateReport() {

	}

	// Getters and setters
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Map<Date, Integer> getData() {
		return data;
	}

	public void setData(Map<Date, Integer> data) {
		this.data = data;
	}

	public int getCompletedTasks() {
		return AccountSession.getCurrentUser(RegisteredUser.class)
				.map(user -> user.getFocusModes().stream()
						.mapToInt(this::getCompletedTasks)
						.sum())
				.orElse(0);
	}

	public int getCompletedTasks(FocusMode mode) {
		int completedTasks = 0;

		for (Task task: mode.getTasks()) {
            if (task.isCompleted()) {
                completedTasks++;
            }
        }

		return completedTasks;
	}

	public int getTimeSpent() {
		return AccountSession.getCurrentUser(RegisteredUser.class)
				.map(user -> user.getFocusModes().stream()
						.mapToInt(this::getTimeSpent)
						.sum())
				.orElse(0);
	}

	public int getTimeSpent(FocusMode mode) {
		return mode.getTimeSpent();
	}
}


