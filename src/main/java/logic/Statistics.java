package logic;

import jakarta.persistence.*;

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

	@Column(name = "finished_tasks")
	private int finishedTasks;

	// FocusMode removed - not an entity
	// private FocusMode focusMode;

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

	public int getFinishedTasks() {
		return finishedTasks;
	}

	public void setFinishedTasks(int finishedTasks) {
		this.finishedTasks = finishedTasks;
	}
}


