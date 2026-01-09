package logic;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class FocusMode {

	private final StringProperty name;
	private final ObservableList<Task> tasks;
	private final IntegerProperty timeSpent;

	public FocusMode(String name) {
		this.name = new SimpleStringProperty(name);
		this.tasks = FXCollections.observableArrayList();
		this.timeSpent = new SimpleIntegerProperty(0);
	}

	public StringProperty nameProperty() {
		return name;
	}

	public void addTask(Task task) {
		tasks.add(task);

		// Listen for the 'completed' property changing
		task.completedProperty().addListener((obs, wasCompleted, isNowCompleted) -> {
			if (isNowCompleted) {
				System.out.println("Task " + task.getName() + " was finished!");
			}
		});
	}

	public void removeTask(Task task) {
		tasks.remove(task);
	}

	public String getName() {
		return name.get();
	}

	public void rename(String name) {
		this.name.set(name);
	}

	public ObservableList<Task> getTasks() {
		return tasks;
	}

	public void setTimeSpent(int seconds) {
		this.timeSpent.set(timeSpent.get() + seconds);
	}

	public int getTimeSpent() {
		return timeSpent.get();
	}
}
