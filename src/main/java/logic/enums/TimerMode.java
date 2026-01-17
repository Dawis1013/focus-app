package logic.enums;

public enum TimerMode {

	POMODORO(60 * 60),		// 60 minutes
	LONG_BREAK(5 * 60),	// 5 minutes
	SHORT_BREAK(15 * 60);	// 15 minutes

	private final int defaultSeconds;

	TimerMode(int defaultSeconds) {
		this.defaultSeconds = defaultSeconds;
	}

	public int getSeconds() {
		return defaultSeconds;
	}
}
