package logic;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.*;
import javafx.util.Duration;
import logic.datahandling.AccountSession;
import logic.enums.TimerMode;

public class Timer {
	private static Timer instance;

	private final IntegerProperty secondsRemaining;
	private final BooleanProperty isRunning;
	private final ObjectProperty<TimerMode> currentMode;

	private Timeline timeline;
	private int totalSecondsElapsed = 0;

	private Timer() {
		this.secondsRemaining = new SimpleIntegerProperty(TimerMode.POMODORO.getSeconds());
		this.isRunning = new SimpleBooleanProperty(false);
		this.currentMode = new SimpleObjectProperty<>(TimerMode.POMODORO);

		this.timeline = new Timeline(
				new KeyFrame(Duration.seconds(1), e -> tick())
		);
		this.timeline.setCycleCount(Timeline.INDEFINITE);
	}

	public static synchronized Timer getInstance() {
		if (instance == null) {
			instance = new Timer();
		}

		return instance;
	}

	private void tick() {
		if (secondsRemaining.get() > 0) {
			secondsRemaining.set(secondsRemaining.get() - 1);
			totalSecondsElapsed++;
		} else {
			pause();
		}
	}

	public void start() {
		if (secondsRemaining.get() > 0) {
			timeline.play();
			isRunning.set(true);
		}
	}

	public void pause() {
		timeline.stop();
		isRunning.set(false);
		saveTimeSpent();
	}

	public void stop() {
		pause();
		reset();
	}

	public void reset() {
		pause();

		secondsRemaining.set(currentMode.get().getSeconds());
		totalSecondsElapsed = 0;
	}

	public void setCustomTime(int minutes, int seconds) {
		pause();
		int total = (minutes * 60) + seconds;
		secondsRemaining.set(total);
	}

	public void setMode(TimerMode newMode) {
		pause();
		currentMode.set(newMode);
		secondsRemaining.set(newMode.getSeconds());
		totalSecondsElapsed = 0;
	}

	private void saveTimeSpent() {
		AccountSession.getCurrentUser(RegisteredUser.class).ifPresent(user -> {
            if (currentMode.get().equals(TimerMode.POMODORO)) {
                user.getCurrentFocusMode().setTimeSpent(totalSecondsElapsed);
                totalSecondsElapsed = 0;
            }
			if(currentMode.get().equals(TimerMode.LONG_BREAK)) {
				user.getCurrentFocusMode().setTimeSpent(totalSecondsElapsed);
				totalSecondsElapsed = 0;
			}
			if(currentMode.get().equals(TimerMode.SHORT_BREAK)) {
				user.getCurrentFocusMode().setTimeSpent(totalSecondsElapsed);
				totalSecondsElapsed = 0;
			}
        });
	}

	public IntegerProperty getSecondsRemainingProperty() {
		return secondsRemaining;
	}

	public BooleanProperty isRunningProperty() {
		return isRunning;
	}

	public boolean isRunning() {
		return isRunning.get();
	}

	public ObjectProperty<TimerMode> getCurrentModeProperty() {
		return currentMode;
	}
}
