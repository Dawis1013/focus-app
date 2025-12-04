package logic;

import jakarta.persistence.*;

import java.util.Map;
import java.util.Date;

@Entity
public class Statistics {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "stat_id")
    private Long id;

	private Map<Date, Integer> data;

	private int finishedTasks;

	private FocusMode focusMode;

	public void generateReport() {

	}

}
