package logic.enums;

public enum SoundTheme {

	FOREST(false),

	RAIN(false),

	LOFI(true);

    private final boolean isPremium;

    private SoundTheme(boolean isPremium) {
        this.isPremium = isPremium;
    }

    public boolean isPremium() {
        return isPremium;
    }
}
